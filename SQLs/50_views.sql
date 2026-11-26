-- 50_views.sql
-- Os 4 relatórios do grupo (sql_relatorios.sql) transformados em VIEWS.
--
-- View é uma consulta salva no banco com um nome. Depois de criada, dá pra usar
-- ela como se fosse uma tabela: SELECT * FROM vw_vencimentos_proximos. A vantagem
-- é que o SELECT grande com os JOINs fica escrito num lugar só, e tanto o site
-- (pela API em Java) quanto o DBeaver usam a mesma consulta.
--
-- Todas têm security_invoker = true. Sem isso a view rodaria com a permissão de
-- quem criou ela e passaria por cima do RLS, aí qualquer logado veria tudo. Com
-- isso ela respeita as regras de quem está consultando: o técnico vê tudo e um
-- cliente veria só as linhas dele.
--
-- Ajustes em relação ao arquivo original:
-- - o endereço vem do contrato (endereco_instalacao) em vez da tabela
--   endereco_cliente, porque cliente com mais de um endereço aparecia repetido e
--   cliente que se cadastrou pelo site (sem endereco_cliente) não aparecia
-- - a data de hoje é a de Brasília, porque o servidor usa UTC
-- - o relatório 4 ficou sem o HAVING >= 5, a view mostra todos os planos e quem
--   quiser o filtro faz SELECT * FROM vw_desempenho_planos WHERE total_clientes_ativos >= 5


-- Relatório 1: faturas de contratos ativos que vencem nos próximos 10 dias
CREATE OR REPLACE VIEW public.vw_vencimentos_proximos
WITH (security_invoker = true) AS
SELECT
    f.id AS fatura,
    c.nome AS cliente,
    c.cpf_cnpj,
    ct.endereco_instalacao AS endereco,
    p.nome AS plano,
    p.velocidade_download || ' Mbps' AS velocidade_conexao,
    f.valor,
    f.data_vencimento
FROM public.cliente c
INNER JOIN public.contrato ct ON ct.id_cliente = c.id
INNER JOIN public.plano p ON p.id = ct.id_plano
INNER JOIN public.fatura f ON f.id_contrato = ct.id
WHERE ct.status = 'Ativo'
  AND f.status = 'Pendente'
  AND f.data_vencimento BETWEEN (now() AT TIME ZONE 'America/Sao_Paulo')::date
                            AND (now() AT TIME ZONE 'America/Sao_Paulo')::date + 10
ORDER BY f.data_vencimento ASC;


-- Relatório 2: chamados ainda não resolvidos abertos nos últimos 30 dias
-- O LEFT JOIN no contrato ativo é pra pegar o endereço sem sumir com o chamado
-- de quem não tem contrato.
CREATE OR REPLACE VIEW public.vw_chamados_pendentes
WITH (security_invoker = true) AS
SELECT
    ch.id AS numero_chamado,
    c.nome AS cliente,
    ct.endereco_instalacao AS endereco,
    ch.tipo_problema,
    ch.status,
    t.nome AS tecnico_responsavel,
    ch.data_abertura
FROM public.chamado_tecnico ch
INNER JOIN public.cliente c ON c.id = ch.id_cliente
INNER JOIN public.tecnico t ON t.id = ch.id_tecnico
LEFT JOIN public.contrato ct ON ct.id_cliente = c.id AND ct.status = 'Ativo'
WHERE ch.status IN ('Aberto', 'Em Andamento')
  AND ch.data_abertura >= (now() AT TIME ZONE 'America/Sao_Paulo')::date - 30
ORDER BY ch.data_abertura ASC;


-- Relatório 3: todos os contratos com o cliente e o plano
-- Ganhou a coluna status, pra diferenciar contrato ativo de cancelado.
CREATE OR REPLACE VIEW public.vw_clientes_planos
WITH (security_invoker = true) AS
SELECT
    c.nome AS cliente,
    c.cpf_cnpj,
    ct.endereco_instalacao,
    ct.status,
    p.nome AS plano,
    p.velocidade_download,
    p.velocidade_upload,
    p.valor_mensal
FROM public.cliente c
INNER JOIN public.contrato ct ON ct.id_cliente = c.id
INNER JOIN public.plano p ON p.id = ct.id_plano
ORDER BY p.nome ASC, c.nome ASC;


-- Relatório 4: quantos clientes ativos e quanto fatura por mês cada plano
CREATE OR REPLACE VIEW public.vw_desempenho_planos
WITH (security_invoker = true) AS
SELECT
    p.nome AS plano,
    COUNT(ct.id) AS total_clientes_ativos,
    SUM(p.valor_mensal) AS faturamento_mensal_total,
    ROUND(AVG(p.velocidade_download)) AS velocidade_media_download
FROM public.plano p
INNER JOIN public.contrato ct ON ct.id_plano = p.id
WHERE ct.status = 'Ativo'
GROUP BY p.id, p.nome
ORDER BY faturamento_mensal_total DESC;


-- Quem pode consultar: só quem está logado. O visitante (anon) não vê relatório.
REVOKE ALL ON public.vw_vencimentos_proximos, public.vw_chamados_pendentes,
              public.vw_clientes_planos, public.vw_desempenho_planos FROM PUBLIC, anon;
GRANT SELECT ON public.vw_vencimentos_proximos, public.vw_chamados_pendentes,
                public.vw_clientes_planos, public.vw_desempenho_planos TO authenticated;
