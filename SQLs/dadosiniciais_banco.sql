-- =========================
-- DADOS TABELA CLIENTE
-- =========================

INSERT INTO cliente (nome, cpf_cnpj, telefone, email) VALUES
('João da Silva', '123.456.789-00', '(49)99999-1111', 'joao@gmail.com'),
('Maria Oliveira', '987.654.321-00', '(49)99999-2222', 'maria@gmail.com'),
('Carlos Souza', '111.222.333-44', '(49)99999-3333', 'carlos@gmail.com'),
('Ana Pereira', '555.666.777-88', '(49)99999-4444', 'ana@gmail.com'),
('Lucas Mendes', '999.888.777-66', '(49)99999-5555', 'lucas@gmail.com');



-- =========================
-- DADOS TABELA PROVEDOR
-- =========================

INSERT INTO provedor (cnpj, telefone, razao_social, email) VALUES
('12.345.678/0001-01', '(49)3333-1111', 'FibraNet Telecom', 'contato@fibranet.com'),
('98.765.432/0001-02', '(49)3333-2222', 'UltraWeb Internet', 'suporte@ultraweb.com'),
('11.222.333/0001-03', '(49)3333-3333', 'Conecta Fibra', 'atendimento@conecta.com'),
('44.555.666/0001-04', '(49)3333-4444', 'MaxLink Telecom', 'contato@maxlink.com'),
('77.888.999/0001-05', '(49)3333-5555', 'SpeedNet', 'suporte@speednet.com');



-- =========================
-- DADOS TABELA PLANO
-- =========================

INSERT INTO plano (velocidade, valor, id_provedor) VALUES
('100MB', '79.90', 1),
('200MB', '99.90', 2),
('300MB', '129.90', 3),
('500MB', '149.90', 4),
('1GB', '199.90', 5);



-- =========================
-- DADOS TABELA CONTRATO
-- =========================

INSERT INTO contrato (status, fidelidade, provedorid, id_cliente_fkey00, id_plano_fkey03) VALUES
('Ativo', '12 meses', 1, 1, 1),
('Ativo', '6 meses', 2, 2, 2),
('Inativo', '12 meses', 3, 3, 3),
('Ativo', '24 meses', 4, 4, 4),
('Suspenso', '6 meses', 5, 5, 5);



-- =========================
-- DADOS TABELA ENDERECO_CLIENTE
-- =========================

INSERT INTO endereco_cliente 
(cep, rua, numero, bairro, referencia, id_cliente_fkey01) VALUES
('89874-000', 'Rua das Flores', '120', 'Centro', 'Próximo ao mercado', 1),
('89874-001', 'Rua A', '45', 'Jardim', 'Casa azul', 2),
('89874-002', 'Av. Brasil', '300', 'Industrial', 'Ao lado da farmácia', 3),
('89874-003', 'Rua XV', '89', 'São Luiz', 'Apartamento 2', 4),
('89874-004', 'Rua do Comércio', '1500', 'Centro', 'Em frente ao banco', 5);



-- =========================
-- DADOS TABELA ENDERECO_PROVEDOR
-- =========================

INSERT INTO endereco_provedor
(cep, rua, numero, bairro, referencia, id_endereco_provedor_fkey02) VALUES
('89870-000', 'Av. Central', '1000', 'Centro', 'Prédio principal', 1),
('89870-001', 'Rua das Empresas', '250', 'Industrial', 'Galpão 2', 2),
('89870-002', 'Av. das Nações', '890', 'Centro', 'Sala 10', 3),
('89870-003', 'Rua Tecnologia', '450', 'Universitário', 'Próximo à faculdade', 4),
('89870-004', 'Rua da Internet', '777', 'Comercial', 'Loja térrea', 5);


select * from contrato;
select * from endereco_cliente;
select * from cliente;
select * from endereco_provedor;
select * from plano;
select * from provedor;