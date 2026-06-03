-- RELATÓRIO 1

SELECT
    c.nome AS cliente,
    c.cpf_cnpj AS cpf,
    CONCAT(
        ec.rua, ', ',
        ec.numero, ' - ',
        ec.bairro, ', ',
        ec.cidade, '/', ec.estado
    ) AS endereco,
    p.nome AS plano,
    p.velocidade_download || ' Mbps' AS velocidade,
    f.data_vencimento
FROM cliente c
JOIN endereco_cliente ec
    ON c.id = ec.id_cliente
JOIN contrato ct
    ON c.id = ct.id_cliente
JOIN plano p
    ON ct.id_plano = p.id
JOIN fatura f
    ON ct.id = f.id_contrato
WHERE ct.status = 'Ativo'
AND f.data_vencimento BETWEEN CURRENT_DATE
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
    t.nome AS tecnico,
    ch.data_abertura
FROM chamado_tecnico ch
JOIN cliente c
    ON ch.id_cliente = c.id
JOIN endereco_cliente ec
    ON c.id = ec.id_cliente
JOIN tecnico t
    ON ch.id_tecnico = t.id
WHERE ch.status IN ('Aberto', 'Em andamento')
AND ch.data_abertura >= CURRENT_DATE - INTERVAL '30 days'
ORDER BY ch.data_abertura ASC;


