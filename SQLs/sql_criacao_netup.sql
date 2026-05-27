CREATE TABLE cliente (
	id SERIAL NOT NULL,
	nome varchar(100) NOT NULL,
	cpf_cnpj varchar(18) NOT NULL UNIQUE, 
	telefone varchar(15) NOT NULL,
	email varchar(100),
	PRIMARY KEY (id));

CREATE TABLE contrato (
	id SERIAL NOT NULL,
	status varchar(20) NOT NULL,
	fidelidade varchar(10),
	provedorid int4 NOT NULL,
	id_cliente_fkey00 int4 NOT NULL,
	id_plano_fkey03 int4 NOT NULL,
	PRIMARY KEY (id));

CREATE TABLE endereco_cliente (
	id SERIAL NOT NULL,
	cep varchar(9) NOT NULL,
	rua varchar(50) NOT NULL,
	numero varchar(8) NOT NULL,
	bairro varchar(30) NOT NULL,
	referencia varchar(30),
	id_cliente_fkey01 int4 NOT NULL, 
	PRIMARY KEY (id));

CREATE TABLE endereco_provedor (
	id SERIAL NOT NULL,
	cep varchar(9) NOT NULL,
	rua varchar(50) NOT NULL,
	numero varchar(8) NOT NULL,
	bairro varchar(30) NOT NULL,
	referencia varchar(30),
	id_endereco_provedor_fkey02 int4 NOT NULL, 
	PRIMARY KEY (id));

CREATE TABLE plano (
	id SERIAL NOT NULL,
	velocidade varchar(20) NOT NULL,
	valor varchar(10) NOT NULL,
	id_provedor int4 NOT NULL,
	PRIMARY KEY (id));

CREATE TABLE provedor (
	id SERIAL NOT NULL,
	cnpj varchar(18) NOT NULL UNIQUE, 
	telefone varchar(15) NOT NULL, 
	razao_social varchar(50) NOT NULL UNIQUE, 
	email varchar(100) NOT NULL,
	PRIMARY KEY (id));

ALTER TABLE contrato ADD CONSTRAINT contrata FOREIGN KEY (id_cliente_fkey00) REFERENCES cliente (id);
ALTER TABLE contrato ADD CONSTRAINT define FOREIGN KEY (id_plano_fkey03) REFERENCES plano (id);
ALTER TABLE plano ADD CONSTRAINT pertence FOREIGN KEY (id_provedor) REFERENCES provedor (id);
ALTER TABLE endereco_provedor ADD CONSTRAINT possui FOREIGN KEY (id_endereco_provedor_fkey02) REFERENCES provedor (id);
ALTER TABLE endereco_cliente ADD CONSTRAINT tem FOREIGN KEY (id_cliente_fkey01) REFERENCES cliente (id);
