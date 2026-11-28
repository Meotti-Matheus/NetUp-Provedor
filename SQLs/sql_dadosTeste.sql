-- Cliente

INSERT INTO cliente (nome, cpf_cnpj, telefone, email) VALUES
('João Silva', '12345678901', '(49)99999-1111', 'joao@email.com'),
('Maria Souza', '23456789012', '(49)99999-2222', 'maria@email.com'),
('Pedro Santos', '34567890123', '(49)99999-3333', 'pedro@email.com'),
('Ana Oliveira', '45678901234', '(49)99999-4444', 'ana@email.com'),
('Carlos Pereira', '56789012345', '(49)99999-5555', 'carlos@email.com'),
('Fernanda Costa', '67890123456', '(49)99999-6666', 'fernanda@email.com'),
('Ricardo Alves', '78901234567', '(49)99999-7777', 'ricardo@email.com'),
('Patricia Lima', '89012345678', '(49)99999-8888', 'patricia@email.com'),
('Marcos Rocha', '90123456789', '(49)99999-9999', 'marcos@email.com'),
('Juliana Martins', '01234567890', '(49)99999-0000', 'juliana@email.com');

-- Provedor

INSERT INTO provedor (cnpj, razao_social, telefone, email) VALUES
('11111111000111', 'NetSul Telecom', '(49)3333-1111', 'contato@netsul.com'),
('22222222000122', 'Oeste Fibra', '(49)3333-2222', 'contato@oestefibra.com'),
('33333333000133', 'Mega Internet', '(49)3333-3333', 'contato@megainternet.com'),
('44444444000144', 'SpeedNet', '(49)3333-4444', 'contato@speednet.com'),
('55555555000155', 'FibraMax', '(49)3333-5555', 'contato@fibramax.com');

-- Endereço Cliente

INSERT INTO endereco_cliente
(cep, rua, numero, bairro, cidade, estado, referencia, id_cliente)
VALUES
('89874-000', 'Rua A', '100', 'Centro', 'Maravilha', 'SC', 'Próximo à praça', 1),
('89874-000', 'Rua B', '200', 'Floresta', 'Maravilha', 'SC', 'Mercado ao lado', 2),
('89874-000', 'Rua C', '300', 'Jardim', 'Maravilha', 'SC', 'Escola próxima', 3),
('89874-000', 'Rua D', '400', 'Universitário', 'Maravilha', 'SC', 'Igreja em frente', 4),
('89874-000', 'Rua E', '500', 'Industrial', 'Maravilha', 'SC', 'Galpão azul', 5),
('89874-000', 'Rua F', '600', 'Centro', 'Maravilha', 'SC', 'Próximo ao mercado', 6),
('89874-000', 'Rua G', '700', 'Centro', 'Maravilha', 'SC', 'Casa azul', 7),
('89874-000', 'Rua H', '800', 'Centro', 'Maravilha', 'SC', 'Ao lado da escola', 8),
('89874-000', 'Rua I', '900', 'Centro', 'Maravilha', 'SC', 'Próximo ao posto', 9),
('89874-000', 'Rua J', '1000', 'Centro', 'Maravilha', 'SC', 'Fundos da praça', 10);

-- Endereço Provedor

INSERT INTO endereco_provedor
(cep, rua, numero, bairro, cidade, estado, referencia, id_provedor)
VALUES
('89874-000', 'Av. Principal', '10', 'Centro', 'Maravilha', 'SC', 'Matriz', 1),
('89874-000', 'Av. Brasil', '20', 'Centro', 'Maravilha', 'SC', 'Filial 1', 2),
('89874-000', 'Av. Sul', '30', 'Centro', 'Maravilha', 'SC', 'Filial 2', 3),
('89874-000', 'Av. Norte', '40', 'Centro', 'Maravilha', 'SC', 'Filial 3', 4),
('89874-000', 'Av. Leste', '50', 'Centro', 'Maravilha', 'SC', 'Filial 4', 5);

-- PLANO

INSERT INTO plano
(nome, velocidade_download, velocidade_upload, valor_mensal, id_provedor)
VALUES
('Fibra 300 Mega', 300, 150, 99.90, 1),
('Fibra 500 Mega', 500, 250, 129.90, 2),
('Fibra 600 Mega', 600, 300, 149.90, 3),
('Fibra 800 Mega', 800, 400, 179.90, 4),
('Fibra 1 Giga', 1000, 500, 219.90, 5);

-- Contrato

INSERT INTO contrato
(status, fidelidade, data_inicio, data_fim, endereco_instalacao, id_cliente, id_plano)
VALUES
('Ativo', '12 meses', '2025-01-10', NULL, 'Rua A, 100', 1, 1),
('Ativo', '12 meses', '2025-02-15', NULL, 'Rua B, 200', 2, 2),
('Ativo', '24 meses', '2025-03-20', NULL, 'Rua C, 300', 3, 3),
('Ativo', '12 meses', '2025-04-05', NULL, 'Rua D, 400', 4, 4),
('Ativo', '24 meses', '2025-05-12', NULL, 'Rua E, 500', 5, 5),
('Ativo', '12 meses', '2025-06-01', NULL, 'Rua F, 600', 6, 1),
('Ativo', '12 meses', '2025-06-02', NULL, 'Rua G, 700', 7, 1),
('Ativo', '12 meses', '2025-06-03', NULL, 'Rua H, 800', 8, 1),
('Ativo', '12 meses', '2025-06-04', NULL, 'Rua I, 900', 9, 1),
('Ativo', '12 meses', '2025-06-05', NULL, 'Rua J, 1000', 10, 1);

--FATURA

INSERT INTO fatura
(data_vencimento, data_pagamento, valor, status, id_contrato)
VALUES
(CURRENT_DATE + 2, NULL, 99.90, 'Pendente', 1),
(CURRENT_DATE + 4, NULL, 129.90, 'Pendente', 2),
(CURRENT_DATE + 6, NULL, 149.90, 'Pendente', 3),
(CURRENT_DATE + 8, NULL, 179.90, 'Pendente', 4),
(CURRENT_DATE + 12, NULL, 219.90, 'Pendente', 5),
(CURRENT_DATE + 3, NULL, 99.90, 'Pendente', 6),
(CURRENT_DATE + 4, NULL, 99.90, 'Pendente', 7),
(CURRENT_DATE + 5, NULL, 99.90, 'Pendente', 8),
(CURRENT_DATE + 6, NULL, 99.90, 'Pendente', 9),
(CURRENT_DATE + 7, NULL, 99.90, 'Pendente', 10);

-- Técnico

INSERT INTO tecnico
(nome, telefone, email)
VALUES
('Lucas Almeida', '(49)98888-1111', 'lucas@empresa.com'),
('Bruno Costa', '(49)98888-2222', 'bruno@empresa.com'),
('Rafael Lima', '(49)98888-3333', 'rafael@empresa.com'),
('Juliano Rocha', '(49)98888-4444', 'juliano@empresa.com'),
('André Martins', '(49)98888-5555', 'andre@empresa.com');

-- Chamado Técnico

INSERT INTO chamado_tecnico
(tipo_problema, descricao, status, data_abertura, data_fechamento, id_cliente, id_tecnico)
VALUES
('Sem conexão', 'Internet indisponível', 'Aberto', CURRENT_DATE - 5, NULL, 1, 1),

('Lentidão', 'Velocidade abaixo do contratado',
'Em Andamento', CURRENT_DATE - 10, NULL, 2, 2),

('Queda frequente', 'Oscilação constante',
'Aberto', CURRENT_DATE - 15, NULL, 3, 3),

('Troca de roteador', 'Equipamento defeituoso',
'Fechado', CURRENT_DATE - 25, CURRENT_DATE - 20, 4, 4),

('Sem sinal', 'Fibra rompida',
'Em Andamento', CURRENT_DATE - 2, NULL, 5, 5);