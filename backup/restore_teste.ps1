# restore_teste.ps1
# Testa se o backup realmente funciona, restaurando ele num banco do próprio PC.
#
# Backup que nunca foi testado não é backup, por isso esse script existe. Ele
# pega o backup mais recente da pasta arquivos, cria do zero um banco chamado
# netup_restore no PostgreSQL instalado no PC e restaura tudo lá dentro. No fim
# compara a quantidade de linhas de cada tabela com a do momento do backup.
# O Supabase não é tocado em nenhum momento.
#
# O restore é feito em três partes (seções) do pg_restore:
#   pre-data   cria as tabelas, funções e views (ainda sem chaves e regras)
#   data       coloca os dados
#   post-data  cria chaves, regras, índices, triggers e policies
# Entre data e post-data a gente copia os ids da tabela perfil pro auth.users de
# mentira, senão a chave estrangeira do perfil não teria pra onde apontar.
#
# Como rodar (dentro da pasta do projeto):
#   powershell -ExecutionPolicy Bypass -File .\backup\restore_teste.ps1

$ErrorActionPreference = 'Stop'

$pastaBin = 'C:\Program Files\PostgreSQL\17\bin'
$pastaArquivos = Join-Path $PSScriptRoot 'arquivos'

$backup = Get-ChildItem $pastaArquivos -Filter 'netup_*.backup' -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $backup) { throw 'Nenhum backup encontrado. Rode o backup.ps1 antes.' }
$contagemOrigem = $backup.FullName -replace '\.backup$', '.contagem.txt'
$contagemDestino = Join-Path $pastaArquivos 'ultimo_restore.contagem.txt'
Write-Host "Restaurando: $($backup.Name)"

$senha = Read-Host 'Senha do postgres LOCAL (a que voce criou na instalacao)' -AsSecureString
$env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($senha))
Remove-Item Env:PGSSLMODE -ErrorAction SilentlyContinue

# roda um programa do PostgreSQL e para tudo se ele der erro
function Rodar($programa, $argumentos) {
    & "$pastaBin\$programa" @argumentos
    if ($LASTEXITCODE -ne 0) { throw "$programa deu erro, veja a mensagem acima." }
}

$local = @('-h', 'localhost', '-p', '5432', '-U', 'postgres')
$restore = $local + @('-d', 'netup_restore', '--no-owner', '--no-privileges', '--exit-on-error')

try {
    Write-Host '1/6 Criando o banco netup_restore do zero...'
    Rodar 'psql.exe' ($local + @('-d', 'postgres', '-q',
        '-c', 'DROP DATABASE IF EXISTS netup_restore', '-c', 'CREATE DATABASE netup_restore'))

    Write-Host '2/6 Preparando o que o Supabase tem e o PC nao tem...'
    Rodar 'psql.exe' ($local + @('-d', 'netup_restore', '-q', '-v', 'ON_ERROR_STOP=1',
        '-f', (Join-Path $PSScriptRoot 'preparar_restore_local.sql')))

    Write-Host '3/6 Criando tabelas, funcoes e views...'
    Rodar 'pg_restore.exe' ($restore + @('--section=pre-data', $backup.FullName))

    Write-Host '4/6 Colocando os dados...'
    Rodar 'pg_restore.exe' ($restore + @('--section=data', $backup.FullName))
    Rodar 'psql.exe' ($local + @('-d', 'netup_restore', '-q',
        '-c', 'INSERT INTO auth.users (id) SELECT id FROM public.perfil ON CONFLICT DO NOTHING'))

    Write-Host '5/6 Criando chaves, regras, indices, triggers e policies...'
    Rodar 'pg_restore.exe' ($restore + @('--section=post-data', $backup.FullName))

    Write-Host '6/6 Conferindo as linhas de cada tabela...'
    Rodar 'psql.exe' ($local + @('-d', 'netup_restore', '-At', '-F', ';',
        '-f', (Join-Path $PSScriptRoot 'contagem.sql'), '-o', $contagemDestino))

    # compara linha por linha com a contagem feita no momento do backup
    $origem = Get-Content $contagemOrigem
    $destino = Get-Content $contagemDestino
    $diferencas = Compare-Object $origem $destino

    Write-Host ''
    Write-Host 'tabela;no backup;restaurado'
    for ($i = 0; $i -lt $origem.Count; $i++) {
        $tabela, $antes = $origem[$i] -split ';'
        $depois = ($destino[$i] -split ';')[1]
        Write-Host "$tabela;$antes;$depois"
    }
    Write-Host ''
    if ($diferencas) {
        Write-Host 'ATENCAO: alguma tabela voltou com quantidade diferente.' -ForegroundColor Red
    } else {
        Write-Host 'Restore OK: todas as tabelas voltaram com a mesma quantidade de linhas.' -ForegroundColor Green
    }
}
finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}
