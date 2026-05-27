-- Script do primeiro relatorio do trabalho

SELECT 
    c.nome AS cliente,
    c.cpf_cnpj AS cpf,
    
    ec.rua || ', ' || ec.numero || ' - ' || ec.bairro 
    AS endereco,

    p.nome AS plano,
    p.velocidade,

    ct.data_vencimento

FROM cliente c

INNER JOIN contrato ct
    ON c.id = ct.id_cliente_fkey00

INNER JOIN plano p
    ON ct.id_plano_fkey03 = p.id

INNER JOIN endereco_cliente ec
    ON c.id = ec.id_cliente_fkey01

WHERE ct.status = 'Ativo'

AND ct.data_vencimento 
BETWEEN CURRENT_DATE 
AND CURRENT_DATE + INTERVAL '10 days'

ORDER BY ct.data_vencimento ASC;