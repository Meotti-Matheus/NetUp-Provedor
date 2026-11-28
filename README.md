# Sistema de Gerenciamento de Provedor de Internet — NetUp

**Trabalho Final A1 — Banco de Dados I | Ciência da Computação | UNOESC São Miguel do Oeste — 2026/01**
**Professor:** Roberson Junior Fernandes Alves

## Resumo

O **NetUp** é um sistema fictício de gerenciamento para provedores de internet desenvolvido como trabalho final da disciplina de Banco de Dados I. O projeto modela e implementa um banco de dados relacional capaz de gerenciar clientes, provedores, planos de internet, contratos, faturamento e suporte técnico.

O sistema permite controlar o cadastro de clientes e provedores, a contratação de planos de internet, a emissão e acompanhamento de faturas, além do gerenciamento de chamados técnicos e atendimentos realizados pelos técnicos responsáveis.

O modelo de dados foi projetado seguindo os princípios da modelagem relacional e da normalização, garantindo integridade referencial, redução de redundâncias e consistência dos dados armazenados.

## Requisitos Funcionais

| ID | Descrição |
|----|-----------|
| RF01 | O sistema deve permitir cadastrar clientes |
| RF02 | O sistema deve permitir atualizar dados dos clientes |
| RF03 | O sistema deve permitir remover clientes |
| RF04 | O sistema deve permitir consultar clientes cadastrados |
| RF05 | O sistema deve permitir cadastrar endereços de clientes |
| RF06 | O sistema deve permitir cadastrar provedores |
| RF07 | O sistema deve permitir atualizar dados dos provedores |
| RF08 | O sistema deve permitir consultar provedores cadastrados |
| RF09 | O sistema deve permitir cadastrar endereços de provedores |
| RF10 | O sistema deve permitir cadastrar planos de internet |
| RF11 | O sistema deve permitir atualizar informações dos planos |
| RF12 | O sistema deve permitir consultar planos disponíveis |
| RF13 | O sistema deve permitir registrar contratos de clientes |
| RF14 | O sistema deve permitir controlar o status dos contratos |
| RF15 | O sistema deve permitir registrar faturas dos contratos |
| RF16 | O sistema deve permitir controlar o pagamento das faturas |
| RF17 | O sistema deve permitir cadastrar técnicos |
| RF18 | O sistema deve permitir registrar chamados técnicos |
| RF19 | O sistema deve permitir acompanhar o andamento dos chamados |
| RF20 | O sistema deve permitir emitir relatórios gerenciais |


## Requisitos Não Funcionais

| ID | Descrição |
|----|-----------|
| RNF01 | O banco de dados deve ser implementado em PostgreSQL |
| RNF02 | Todas as tabelas devem possuir chave primária |
| RNF03 | Os relacionamentos devem utilizar chaves estrangeiras |
| RNF04 | Os campos obrigatórios devem utilizar restrição NOT NULL |
| RNF05 | O CPF/CNPJ dos clientes deve ser único |
| RNF06 | O CNPJ dos provedores deve ser único |
| RNF07 | Os valores monetários devem utilizar o tipo NUMERIC(10,2) |
| RNF08 | O banco deve garantir integridade referencial |
| RNF09 | O sistema deve permitir consultas com tempo de resposta adequado |
| RNF10 | O banco de dados deve seguir os princípios de normalização |


## Diagrama Entidade-Relacionamento

```mermaid
erDiagram

    CLIENTE {
        serial id PK
        varchar nome
        varchar cpf_cnpj UK
        varchar telefone
        varchar email
    }

    ENDERECO_CLIENTE {
        serial id PK
        varchar cep
        varchar rua
        varchar numero
        varchar bairro
        varchar cidade
        varchar estado
        varchar referencia
        int cliente_id FK
    }

    PROVEDOR {
        serial id PK
        varchar razao_social
        varchar cnpj UK
        varchar telefone
        varchar email
    }

    ENDERECO_PROVEDOR {
        serial id PK
        varchar cep
        varchar rua
        varchar numero
        varchar bairro
        varchar cidade
        varchar estado
        varchar referencia
        int provedor_id FK
    }

    PLANO {
        serial id PK
        varchar nome
        int velocidade_download
        int velocidade_upload
        numeric valor_mensal
        int provedor_id FK
    }

    CONTRATO {
        serial id PK
        date data_inicio
        date data_fim
        varchar status
        int fidelidade
        varchar endereco_instalacao
        int cliente_id FK
        int plano_id FK
    }

    FATURA {
        serial id PK
        date data_vencimento
        date data_pagamento
        numeric valor
        varchar status
        int contrato_id FK
    }

    TECNICO {
        serial id PK
        varchar nome
        varchar telefone
        varchar email
    }

    CHAMADO_TECNICO {
        serial id PK
        varchar tipo_problema
        text descricao
        varchar status
        date data_abertura
        date data_fechamento
        int cliente_id FK
        int tecnico_id FK
    }

    CLIENTE ||--o{ ENDERECO_CLIENTE : possui
    PROVEDOR ||--o{ ENDERECO_PROVEDOR : possui
    PROVEDOR ||--o{ PLANO : oferece
    CLIENTE ||--o{ CONTRATO : realiza
    PLANO ||--o{ CONTRATO : contratado
    CONTRATO ||--o{ FATURA : gera
    CLIENTE ||--o{ CHAMADO_TECNICO : abre
    TECNICO ||--o{ CHAMADO_TECNICO : atende
```
## Tecnologias Utilizadas

| Tecnologia | Finalidade |
|------------|------------|
| PostgreSQL | Sistema Gerenciador de Banco de Dados |
| DBeaver | Desenvolvimento, consultas e testes SQL |
| Visual Paradigm | Modelagem do banco de dados e criação do DER |
| SQL | Criação das tabelas, relacionamentos e consultas |
| GitHub | Hospedagem e versionamento do projeto |

## Estrutura do Repositório

```text
NetUp/
├── Diagrama NetUp e PSQL/
│   ├── NetUp_Completo.vpp          # Projeto do Visual Paradigm
│   └── NetUp_SQL_Completo.sql      # Script principal do banco de dados
│
├── SQLs/
│   └── sql_relatorios.sql          # Consultas e relatórios do sistema
│
├── Roteiro trabalho/
│   └── Relatorio1.sql              # Relatório desenvolvido para o projeto
│
└── README.md                       # Documentação do projeto
```
## Como Executar

1. Crie um banco de dados PostgreSQL chamado `netup`.

2. Execute o script principal:

```text
Diagrama NetUp e PSQL/NetUp_SQL_Completo.sql
```

3. Execute os relatórios:


```text
SQLs/sql_relatorios.sql
```

4. Para visualizar o relatório desenvolvido para o trabalho:

```text
Roteiro trabalho/Relatorio1.sql
```

Após a execução dos scripts, o banco estará pronto para utilização.

## Descrição dos relatórios/consultas previstos pelo modelo de negócio

Relatório 1 (ORDER BY / WHERE): Listar todos os clientes com plano ativo cuja fatura vence nos próximos 10 dias, apresentando o nome do cliente, o CPF, o endereço, o nome do plano contratado, a velocidade de conexão e a data de vencimento. Ordenar pela data de vencimento crescente.

Relatório 2 (JOIN): Listar os chamados técnicos abertos nos últimos 30 dias com status 'Aberto' ou 'Em Andamento', exibindo o número do chamado, o nome do cliente, o endereço, o tipo de problema relatado, o nome do técnico responsável e a data de abertura. Ordenar pela data de abertura crescente.

Relatório 3 (JOIN): Listar os clientes com seus respectivos planos de internet contratados, exibindo o nome do cliente, o CPF, o endereço de instalação, o nome do plano, a velocidade de download, a velocidade de upload e o valor mensal. Ordenar pelo nome do plano e, em seguida, pelo nome do cliente.

Relatório 4 (Sumarização): Para cada plano de internet, apresentar o total de clientes ativos, o faturamento mensal total e a velocidade média de download contratada. Exibir apenas planos com ao menos 5 clientes ativos. Ordenar pelo faturamento total de forma decrescente.


## Desenvolvedores

<table>
  <tr>
    <th>Nome</th>
    <th>Matrícula</th>
  </tr>
  <tr>
    <td>Ademir Kaue da Rosa</td>
    <td>445475</td>
  </tr>
  <tr>
    <td>Pedro Grope</td>
    <td>445992</td>
  </tr>
  <tr>
    <td>Matheus Meotti</td>
    <td>434789</td>
  </tr>
  <tr>
    <td>Leonardo Baron Spier</td>
    <td>446632</td>
  </tr>
</table>
