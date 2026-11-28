-- RELATÓRIO 1

SELECT
    c.nome AS cliente,
    c.cpf_cnpj,
    CONCAT(
        ec.rua, ', ',
        ec.numero, ' - ',
        ec.bairro, ', ',
        ec.cidade, '/', ec.estado
    ) AS endereco,
    p.nome AS plano,
    p.velocidade_download || ' Mbps' AS velocidade_conexao,
    f.data_vencimento
FROM cliente c
INNER JOIN endereco_cliente ec
    ON ec.id_cliente = c.id
INNER JOIN contrato ct
    ON ct.id_cliente = c.id
INNER JOIN plano p
    ON p.id = ct.id_plano
INNER JOIN fatura f
    ON f.id_contrato = ct.id
WHERE ct.status = 'Ativo'
    AND f.data_vencimento
        BETWEEN CURRENT_DATE
        AND CURRENT_DATE + INTERVAL '10 days'
ORDER BY f.data_vencimento ASC;


-- RELATÓRIO 2

SELECT
    ch.id AS numero_chamado,
    c.nome AS cliente,
    CONCAT(
        ec.rua, ', ',
        ec.numero, ' - ',
        ec.bairro, ', ',
        ec.cidade, '/', ec.estado
    ) AS endereco,
    ch.tipo_problema,
    t.nome AS tecnico_responsavel,
    ch.data_abertura
FROM chamado_tecnico ch
INNER JOIN cliente c
    ON c.id = ch.id_cliente
INNER JOIN endereco_cliente ec
    ON ec.id_cliente = c.id
INNER JOIN tecnico t
    ON t.id = ch.id_tecnico
WHERE ch.status IN ('Aberto', 'Em Andamento')
    AND ch.data_abertura >= CURRENT_DATE - INTERVAL '30 days'
ORDER BY ch.data_abertura ASC;


 -- RELATÓRIO 3

SELECT
    c.nome AS cliente,
    c.cpf_cnpj,
    ct.endereco_instalacao,
    p.nome AS plano,
    p.velocidade_download,
    p.velocidade_upload,
    p.valor_mensal
FROM cliente c
INNER JOIN contrato ct
    ON ct.id_cliente = c.id
INNER JOIN plano p
    ON p.id = ct.id_plano
ORDER BY
    p.nome ASC,
    c.nome ASC;

 -- RELATÓRIO 4

SELECT
    p.nome AS plano,
    COUNT(ct.id) AS total_clientes_ativos,
    SUM(p.valor_mensal) AS faturamento_mensal_total,
    AVG(p.velocidade_download) AS velocidade_media_download
FROM plano p
INNER JOIN contrato ct
    ON ct.id_plano = p.id
WHERE ct.status = 'Ativo'
GROUP BY
    p.id,
    p.nome
HAVING COUNT(ct.id) >= 5
ORDER BY faturamento_mensal_total DESC;
