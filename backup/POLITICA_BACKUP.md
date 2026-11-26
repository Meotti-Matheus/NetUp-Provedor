# Política de backup e restore do NetUp

## O que entra no backup
O backup copia o schema `public` do banco no Supabase, que é onde está tudo o que o grupo criou:
- as 9 tabelas do sistema e a tabela `perfil`, com todos os dados;
- funções, triggers e as procedures `sp_contratar_plano` e `sp_registrar_pagamento`;
- as 4 views de relatório, as 15 regras (CHECK) e os 11 índices;
- as policies do RLS.

As contas de login (e-mail e senha) **não entram**, porque ficam no Supabase Auth, num schema separado que o próprio Supabase gerencia.

## Como é feito
- Ferramenta: `pg_dump` 17 (mesma versão do servidor, que é PostgreSQL 17).
- Formato: custom (`-Fc`), compactado, restaurado com `pg_restore`.
- Script: `backup/backup.ps1`. Ele gera `netup_AAAA-MM-DD_HHMM.backup` e, junto, um `.contagem.txt` com a quantidade de linhas de cada tabela naquele momento.
- A senha é pedida na hora e não fica salva em arquivo nenhum.

## Quando fazer
- Uma vez por semana durante o desenvolvimento.
- Sempre **antes** de rodar um script SQL novo no banco (constraints, procedures, alteração de tabela). Se der problema, dá pra voltar.
- Antes da apresentação final.

## Quanto tempo guardar
- Os 4 backups mais recentes ficam guardados. O mais antigo pode ser apagado quando entra um novo.
- O backup da véspera da apresentação fica guardado até o fim do semestre.

## Onde guardar
- No PC de quem fez, na pasta `backup/arquivos` (ignorada pelo Git).
- Uma cópia numa pasta de nuvem do grupo (Google Drive, por exemplo).
- **Nunca no GitHub**: o backup tem dados de clientes (nome, CPF, endereço), e o repositório é público.

## Teste de restore
Backup que nunca foi testado pode não funcionar na hora que precisa. Por isso todo backup novo é testado com `backup/restore_teste.ps1`:
1. cria do zero um banco `netup_restore` no PostgreSQL instalado no PC;
2. prepara o que existe só no Supabase (papéis `anon` e `authenticated`, os grupos, e uma versão simples do schema `auth`);
3. restaura em três etapas (`pre-data`, `data` e `post-data`);
4. compara a quantidade de linhas de cada tabela com a do momento do backup.

O Supabase não é alterado durante o teste.

## Como restaurar de verdade (se o banco do Supabase quebrar)
1. Fazer um backup do estado atual, mesmo quebrado, para não perder nada.
2. No DBeaver, apagar e recriar o schema: `DROP SCHEMA public CASCADE; CREATE SCHEMA public;`
3. Rodar o `pg_restore` apontando para o Supabase:
   `pg_restore -h aws-1-us-east-2.pooler.supabase.com -p 5432 -U postgres.xdefliezxgzebwdandro -d postgres --no-owner --no-privileges netup_AAAA-MM-DD_HHMM.backup`
4. Rodar de novo os GRANTs do Supabase para os papéis `anon` e `authenticated` e conferir o site.

Esse procedimento é só para emergência e não foi executado no banco de produção.
