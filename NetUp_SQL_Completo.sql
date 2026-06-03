CREATE TABLE cliente (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf_cnpj VARCHAR(18) NOT NULL UNIQUE,
    telefone VARCHAR(15) NOT NULL,
    email VARCHAR(100)
);

COMMENT ON TABLE cliente IS 'Armazena os dados cadastrais dos clientes.';
COMMENT ON COLUMN cliente.id IS 'id do cliente';
COMMENT ON COLUMN cliente.nome IS 'nome do cliente';
COMMENT ON COLUMN cliente.cpf_cnpj IS 'cpf ou cnpj do cliente';
COMMENT ON COLUMN cliente.telefone IS 'telefone do cliente';
COMMENT ON COLUMN cliente.email IS 'email do cliente';

CREATE TABLE provedor (
    id SERIAL PRIMARY KEY,
    cnpj VARCHAR(18) NOT NULL UNIQUE,
    razao_social VARCHAR(100) NOT NULL UNIQUE,
    telefone VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL
);

COMMENT ON TABLE provedor IS 'Armazena os dados cadastrais dos provedores.';
COMMENT ON COLUMN provedor.id IS 'id do provedor';
COMMENT ON COLUMN provedor.cnpj IS 'cnpj do provedor';
COMMENT ON COLUMN provedor.razao_social IS 'razao social do provedor';
COMMENT ON COLUMN provedor.telefone IS 'telefone do provedor';
COMMENT ON COLUMN provedor.email IS 'email do provedor';

CREATE TABLE endereco_cliente (
    id SERIAL PRIMARY KEY,
    cep VARCHAR(9) NOT NULL,
    rua VARCHAR(100) NOT NULL,
    numero VARCHAR(10) NOT NULL,
    bairro VARCHAR(50) NOT NULL,
    cidade VARCHAR(50) NOT NULL,
    estado CHAR(2) NOT NULL,
    referencia VARCHAR(100),
    id_cliente INTEGER NOT NULL
);

COMMENT ON TABLE endereco_cliente IS 'Armazena o endereço dos clientes.';
COMMENT ON COLUMN endereco_cliente.id IS 'id do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.cep IS 'cep do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.rua IS 'rua do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.numero IS 'numero do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.bairro IS 'bairro do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.cidade IS 'cidade do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.estado IS 'estado do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.referencia IS 'referencia do endereço do cliente';
COMMENT ON COLUMN endereco_cliente.id_cliente IS 'cliente responsavel pelo endereço';

CREATE TABLE endereco_provedor (
    id SERIAL PRIMARY KEY,
    cep VARCHAR(9) NOT NULL,
    rua VARCHAR(100) NOT NULL,
    numero VARCHAR(10) NOT NULL,
    bairro VARCHAR(50) NOT NULL,
    cidade VARCHAR(50) NOT NULL,
    estado CHAR(2) NOT NULL,
    referencia VARCHAR(100),
    id_provedor INTEGER NOT NULL
);

COMMENT ON TABLE endereco_provedor IS 'Armazena o endereço dos provedores.';
COMMENT ON COLUMN endereco_provedor.id IS 'id do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.cep IS 'cep do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.rua IS 'rua do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.numero IS 'numero do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.bairro IS 'bairro do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.cidade IS 'cidade do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.estado IS 'estado do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.referencia IS 'referencia do endereco do provedor';
COMMENT ON COLUMN endereco_provedor.id_provedor IS 'id do provedor da coluna';

CREATE TABLE plano (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    velocidade_download INT NOT NULL,
    velocidade_upload INT NOT NULL,
    valor_mensal NUMERIC(10,2) NOT NULL,
    id_provedor INTEGER NOT NULL
);

COMMENT ON TABLE plano IS 'Armazena os planos de internet oferecidos pelo provedor.';
COMMENT ON COLUMN plano.id IS 'id do plano';
COMMENT ON COLUMN plano.nome IS 'nome do plano';
COMMENT ON COLUMN plano.velocidade_download IS 'velocidade de download do plano';
COMMENT ON COLUMN plano.velocidade_upload IS 'velocidade de upload do plano';
COMMENT ON COLUMN plano.valor_mensal IS 'valor mensal do plano';
COMMENT ON COLUMN plano.id_provedor IS 'id do provedor responsavel pelo plano';

CREATE TABLE contrato (
    id SERIAL PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    fidelidade VARCHAR(10),
    data_inicio DATE NOT NULL,
    data_fim DATE,
    endereco_instalacao VARCHAR(200) NOT NULL,
    id_cliente INTEGER NOT NULL,
    id_plano INTEGER NOT NULL
);

COMMENT ON TABLE contrato IS 'Registra os contratos feitos entre clientes e planos de internet.';
COMMENT ON COLUMN contrato.id IS 'id do contrato';
COMMENT ON COLUMN contrato.status IS 'status do contrato';
COMMENT ON COLUMN contrato.fidelidade IS 'Período de fidelidade vinculado ao contrato';
COMMENT ON COLUMN contrato.data_inicio IS 'data de inicio do contrato';
COMMENT ON COLUMN contrato.data_fim IS 'data final do contrato';
COMMENT ON COLUMN contrato.endereco_instalacao IS 'endereço de instalação do plano do contrato';
COMMENT ON COLUMN contrato.id_cliente IS 'id do cliente responsavel pelo contrato';
COMMENT ON COLUMN contrato.id_plano IS 'id do plano contido no contrato';

CREATE TABLE fatura (
    id SERIAL PRIMARY KEY,
    data_vencimento DATE NOT NULL,
    data_pagamento DATE,
    valor NUMERIC(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    id_contrato INTEGER NOT NULL
);

COMMENT ON TABLE fatura IS 'Armazena as faturas geradas para os contratos.';
COMMENT ON COLUMN fatura.id IS 'id da fatura';
COMMENT ON COLUMN fatura.data_vencimento IS 'data de vencimento da fatura';
COMMENT ON COLUMN fatura.data_pagamento IS 'data de pagamento da fatura';
COMMENT ON COLUMN fatura.valor IS 'valor da fatura';
COMMENT ON COLUMN fatura.status IS 'status da fatura';
COMMENT ON COLUMN fatura.id_contrato IS 'id do contrato que a fatura pertence';

CREATE TABLE tecnico (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(15),
    email VARCHAR(100)
);

COMMENT ON TABLE tecnico IS 'Armazena os dados dos técnicos responsáveis pelos chamados.';
COMMENT ON COLUMN tecnico.id IS 'id do tecnico';
COMMENT ON COLUMN tecnico.nome IS 'nome do tecnico';
COMMENT ON COLUMN tecnico.telefone IS 'telefone do tecnico';
COMMENT ON COLUMN tecnico.email IS 'email do tecnico';

CREATE TABLE chamado_tecnico (
    id SERIAL PRIMARY KEY,
    tipo_problema VARCHAR(100) NOT NULL,
    descricao TEXT,
    status VARCHAR(20) NOT NULL,
    data_abertura DATE NOT NULL,
    data_fechamento DATE,
    id_cliente INTEGER NOT NULL,
    id_tecnico INTEGER NOT NULL
);

COMMENT ON TABLE chamado_tecnico IS 'Registra os chamados técnicos abertos pelos clientes.';
COMMENT ON COLUMN chamado_tecnico.id IS 'id do chamado tecnico';
COMMENT ON COLUMN chamado_tecnico.tipo_problema IS 'tipo de problema do chamado do tecnico';
COMMENT ON COLUMN chamado_tecnico.descricao IS 'descrição do chamado tecnico';
COMMENT ON COLUMN chamado_tecnico.status IS 'status do chamado tecnico';
COMMENT ON COLUMN chamado_tecnico.data_abertura IS 'data de abertura do chamado tecnico';
COMMENT ON COLUMN chamado_tecnico.data_fechamento IS 'data de fechamento do chamado tecnico';
COMMENT ON COLUMN chamado_tecnico.id_cliente IS 'id do cliente solicitante do chamado';
COMMENT ON COLUMN chamado_tecnico.id_tecnico IS 'id do tecnico responsavel pelo chamado';

ALTER TABLE endereco_cliente
ADD CONSTRAINT fk_endereco_cliente
FOREIGN KEY (id_cliente)
REFERENCES cliente(id);

ALTER TABLE endereco_provedor
ADD CONSTRAINT fk_endereco_provedor
FOREIGN KEY (id_provedor)
REFERENCES provedor(id);

ALTER TABLE plano
ADD CONSTRAINT fk_plano_provedor
FOREIGN KEY (id_provedor)
REFERENCES provedor(id);

ALTER TABLE contrato
ADD CONSTRAINT fk_contrato_cliente
FOREIGN KEY (id_cliente)
REFERENCES cliente(id);

ALTER TABLE contrato
ADD CONSTRAINT fk_contrato_plano
FOREIGN KEY (id_plano)
REFERENCES plano(id);

ALTER TABLE fatura
ADD CONSTRAINT fk_fatura_contrato
FOREIGN KEY (id_contrato)
REFERENCES contrato(id);

ALTER TABLE chamado_tecnico
ADD CONSTRAINT fk_chamado_cliente
FOREIGN KEY (id_cliente)
REFERENCES cliente(id);

ALTER TABLE chamado_tecnico
ADD CONSTRAINT fk_chamado_tecnico
FOREIGN KEY (id_tecnico)
REFERENCES tecnico(id);
