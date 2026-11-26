# backup.ps1
# Faz o backup do banco do NetUp que está no Supabase.
#
# Usa o pg_dump, que é a ferramenta oficial de backup do PostgreSQL. Ele copia o
# schema public inteiro: as tabelas com os dados, as funções, os triggers, as
# procedures, as views, as regras (CHECK), os índices e as policies do RLS.
# As contas de login não entram, porque ficam no Supabase Auth (schema auth).
#
# O arquivo sai no formato custom (-Fc), que é compactado e é o formato que o
# pg_restore usa. Junto ele salva um .contagem.txt com quantas linhas cada tabela
# tinha, pro restore_teste.ps1 conferir depois se voltou tudo.
#
# Como rodar (dentro da pasta do projeto):
#   powershell -ExecutionPolicy Bypass -File .\backup\backup.ps1
#
# A senha é pedida na hora e não fica salva em lugar nenhum.

$ErrorActionPreference = 'Stop'

$pastaBin = 'C:\Program Files\PostgreSQL\17\bin'
$pastaArquivos = Join-Path $PSScriptRoot 'arquivos'
New-Item -ItemType Directory -Force -Path $pastaArquivos | Out-Null

# mesmo servidor que o DBeaver usa (session pooler do Supabase)
$servidor = 'aws-1-us-east-2.pooler.supabase.com'
$usuario = 'postgres.xdefliezxgzebwdandro'

# o nome do arquivo leva a data e a hora, assim um backup nunca apaga o outro
$data = Get-Date -Format 'yyyy-MM-dd_HHmm'
$arquivo = Join-Path $pastaArquivos "netup_$data.backup"
$contagem = Join-Path $pastaArquivos "netup_$data.contagem.txt"

$senha = Read-Host 'Senha do banco do Supabase (usuario postgres)' -AsSecureString
$env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($senha))
$env:PGSSLMODE = 'require'

try {
    Write-Host 'Fazendo o backup, pode levar alguns segundos...'
    & "$pastaBin\pg_dump.exe" -h $servidor -p 5432 -U $usuario -d postgres `
        -Fc -n public --no-owner --no-privileges -f $arquivo
    if ($LASTEXITCODE -ne 0) { throw 'O pg_dump deu erro, veja a mensagem acima.' }

    & "$pastaBin\psql.exe" -h $servidor -p 5432 -U $usuario -d postgres `
        -At -F ';' -f (Join-Path $PSScriptRoot 'contagem.sql') -o $contagem
    if ($LASTEXITCODE -ne 0) { throw 'A contagem das tabelas deu erro.' }

    $tamanho = [math]::Round((Get-Item $arquivo).Length / 1KB, 1)
    Write-Host ''
    Write-Host "Backup pronto: $arquivo ($tamanho KB)" -ForegroundColor Green
    Write-Host 'Linhas de cada tabela no momento do backup:'
    Get-Content $contagem | ForEach-Object { Write-Host "  $_" }
}
finally {
    # tira a senha da memória do PowerShell
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}
