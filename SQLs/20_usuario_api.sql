-- usuário que o backend em java usa pra conectar no banco
-- o java nunca entra como postgres. esse usuário sozinho não consegue ler tabela nenhuma,
-- ele só pode "vestir" os papéis anon e authenticated, e por isso continua respeitando o RLS
CREATE ROLE netup_api WITH LOGIN PASSWORD 'SENHA_FORTE_AQUI' NOINHERIT;
GRANT anon TO netup_api;
GRANT authenticated TO netup_api;