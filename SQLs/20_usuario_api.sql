-- =====================================================================
-- NetUp — Usuário do backend Java
-- O Java NUNCA conecta como "postgres". Ele usa este usuário, que sozinho
-- não lê nenhuma tabela: só pode "vestir" os papéis anon e authenticated,
-- e por isso respeita todas as regras de RLS.
-- =====================================================================

CREATE ROLE netup_api WITH LOGIN PASSWORD 'SENHA_FORTE_AQUI' NOINHERIT;
GRANT anon TO netup_api;
GRANT authenticated TO netup_api;