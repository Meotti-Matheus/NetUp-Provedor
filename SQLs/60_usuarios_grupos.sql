-- 60_usuarios_grupos.sql
-- Usuários, grupos e privilégios do banco.
--
-- No PostgreSQL usuário e grupo são a mesma coisa, um ROLE. A diferença é que o
-- grupo é criado com NOLOGIN (ninguém entra com ele) e serve só pra juntar
-- permissões. Aí cada pessoa ganha um usuário com LOGIN e entra no grupo, e as
-- permissões vêm do grupo. Se amanhã entrar outro financeiro, é só colocar ele
-- no grupo, sem repetir GRANT nenhum.
--
-- Os grupos pensados pro NetUp (fora o site, que já usa o netup_api):
--   grupo_gerencia    só leitura de tudo, inclusive os relatórios
--   grupo_suporte     vê clientes e chamados e pode mudar o status do chamado
--   grupo_financeiro  vê contratos e faturas e pode marcar fatura como paga
--
-- Detalhe importante: as tabelas estão com RLS ligado. Com RLS, só o GRANT não
-- basta, o usuário também precisa de uma policy que libere as linhas. Por isso
-- cada grupo tem as suas policies aqui embaixo.
--
-- Os usuários são criados SEM senha, então ninguém consegue entrar com eles
-- ainda. Senha não vai pro GitHub. Pra testar, defina a senha direto no DBeaver:
--   ALTER ROLE ana_gerente WITH PASSWORD 'uma senha forte';
--
-- Dá pra rodar mais de uma vez sem erro.


-- 1. Grupos (NOLOGIN)
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'grupo_gerencia') THEN
    CREATE ROLE grupo_gerencia NOLOGIN;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'grupo_suporte') THEN
    CREATE ROLE grupo_suporte NOLOGIN;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'grupo_financeiro') THEN
    CREATE ROLE grupo_financeiro NOLOGIN;
  END IF;
END $$;


-- 2. Usuários (LOGIN), cada um dentro do seu grupo
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'ana_gerente') THEN
    CREATE ROLE ana_gerente LOGIN;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'bruno_suporte') THEN
    CREATE ROLE bruno_suporte LOGIN;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'carla_financeiro') THEN
    CREATE ROLE carla_financeiro LOGIN;
  END IF;
END $$;

GRANT grupo_gerencia TO ana_gerente;
GRANT grupo_suporte TO bruno_suporte;
GRANT grupo_financeiro TO carla_financeiro;


-- 3. Privilégios (GRANT)
-- USAGE no schema é o "pode entrar na pasta", sem isso não enxerga tabela nenhuma.
GRANT USAGE ON SCHEMA public TO grupo_gerencia, grupo_suporte, grupo_financeiro;

-- gerência: só SELECT, em tudo
GRANT SELECT ON cliente, endereco_cliente, provedor, endereco_provedor, plano,
                contrato, fatura, tecnico, chamado_tecnico TO grupo_gerencia;
GRANT SELECT ON vw_vencimentos_proximos, vw_chamados_pendentes,
                vw_clientes_planos, vw_desempenho_planos TO grupo_gerencia;

-- suporte: lê o que precisa pra atender e só pode alterar duas colunas do chamado
GRANT SELECT ON cliente, endereco_cliente, contrato, plano, tecnico, chamado_tecnico TO grupo_suporte;
GRANT SELECT ON vw_chamados_pendentes TO grupo_suporte;
GRANT UPDATE (status, data_fechamento) ON chamado_tecnico TO grupo_suporte;

-- financeiro: lê contratos e faturas e só pode alterar o pagamento da fatura
GRANT SELECT ON cliente, contrato, plano, fatura TO grupo_financeiro;
GRANT SELECT ON vw_vencimentos_proximos, vw_desempenho_planos TO grupo_financeiro;
GRANT UPDATE (status, data_pagamento) ON fatura TO grupo_financeiro;


-- 4. Policies do RLS pra cada grupo
-- USING (true) quer dizer "todas as linhas". Quem limita o que cada grupo faz é o
-- GRANT lá em cima, a policy só libera as linhas pra esse GRANT funcionar.

-- gerência lê tudo
DROP POLICY IF EXISTS "gerencia le" ON cliente;
CREATE POLICY "gerencia le" ON cliente FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON endereco_cliente;
CREATE POLICY "gerencia le" ON endereco_cliente FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON provedor;
CREATE POLICY "gerencia le" ON provedor FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON endereco_provedor;
CREATE POLICY "gerencia le" ON endereco_provedor FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON plano;
CREATE POLICY "gerencia le" ON plano FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON contrato;
CREATE POLICY "gerencia le" ON contrato FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON fatura;
CREATE POLICY "gerencia le" ON fatura FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON tecnico;
CREATE POLICY "gerencia le" ON tecnico FOR SELECT TO grupo_gerencia USING (true);
DROP POLICY IF EXISTS "gerencia le" ON chamado_tecnico;
CREATE POLICY "gerencia le" ON chamado_tecnico FOR SELECT TO grupo_gerencia USING (true);

-- suporte
DROP POLICY IF EXISTS "suporte le" ON cliente;
CREATE POLICY "suporte le" ON cliente FOR SELECT TO grupo_suporte USING (true);
DROP POLICY IF EXISTS "suporte le" ON endereco_cliente;
CREATE POLICY "suporte le" ON endereco_cliente FOR SELECT TO grupo_suporte USING (true);
DROP POLICY IF EXISTS "suporte le" ON contrato;
CREATE POLICY "suporte le" ON contrato FOR SELECT TO grupo_suporte USING (true);
DROP POLICY IF EXISTS "suporte le" ON plano;
CREATE POLICY "suporte le" ON plano FOR SELECT TO grupo_suporte USING (true);
DROP POLICY IF EXISTS "suporte le" ON tecnico;
CREATE POLICY "suporte le" ON tecnico FOR SELECT TO grupo_suporte USING (true);
DROP POLICY IF EXISTS "suporte le" ON chamado_tecnico;
CREATE POLICY "suporte le" ON chamado_tecnico FOR SELECT TO grupo_suporte USING (true);
DROP POLICY IF EXISTS "suporte altera chamado" ON chamado_tecnico;
CREATE POLICY "suporte altera chamado" ON chamado_tecnico FOR UPDATE TO grupo_suporte USING (true) WITH CHECK (true);

-- financeiro
DROP POLICY IF EXISTS "financeiro le" ON cliente;
CREATE POLICY "financeiro le" ON cliente FOR SELECT TO grupo_financeiro USING (true);
DROP POLICY IF EXISTS "financeiro le" ON contrato;
CREATE POLICY "financeiro le" ON contrato FOR SELECT TO grupo_financeiro USING (true);
DROP POLICY IF EXISTS "financeiro le" ON plano;
CREATE POLICY "financeiro le" ON plano FOR SELECT TO grupo_financeiro USING (true);
DROP POLICY IF EXISTS "financeiro le" ON fatura;
CREATE POLICY "financeiro le" ON fatura FOR SELECT TO grupo_financeiro USING (true);
DROP POLICY IF EXISTS "financeiro altera fatura" ON fatura;
CREATE POLICY "financeiro altera fatura" ON fatura FOR UPDATE TO grupo_financeiro USING (true) WITH CHECK (true);
