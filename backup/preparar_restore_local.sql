-- preparar_restore_local.sql
-- Prepara um PostgreSQL comum (o instalado no PC) pra receber o backup do Supabase.
--
-- O backup tem só o schema public, que é onde ficam as nossas tabelas. Só que
-- algumas coisas do public apontam pra coisas que existem só no Supabase:
--   - as policies citam os papéis anon e authenticated (e os nossos grupos)
--   - as funções meu_cliente(), sou_tecnico() etc usam auth.uid()
--   - a tabela perfil tem chave estrangeira pra auth.users
-- Então aqui a gente cria versões simples dessas coisas, só pra o restore
-- conseguir montar tudo igualzinho. O auth.uid() daqui sempre devolve null,
-- porque no PC ninguém está logado pelo site.
--
-- Roda dentro do banco netup_restore, antes do pg_restore. Pode rodar mais de uma vez.

DO $$
DECLARE
  papel TEXT;
BEGIN
  FOREACH papel IN ARRAY ARRAY['anon', 'authenticated', 'grupo_gerencia', 'grupo_suporte', 'grupo_financeiro'] LOOP
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = papel) THEN
      EXECUTE format('CREATE ROLE %I NOLOGIN', papel);
    END IF;
  END LOOP;
END $$;

-- banco novo já vem com um schema public vazio, e o backup quer criar o dele.
-- Como é um banco só de teste, apaga o vazio pra não dar conflito.
DROP SCHEMA IF EXISTS public CASCADE;

CREATE SCHEMA IF NOT EXISTS auth;

-- só a coluna id, que é a única que a tabela perfil usa
CREATE TABLE IF NOT EXISTS auth.users (
  id UUID PRIMARY KEY
);

CREATE OR REPLACE FUNCTION auth.uid()
RETURNS UUID
LANGUAGE sql STABLE
AS $$ SELECT NULL::UUID $$;
