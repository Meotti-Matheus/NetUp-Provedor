# Sistema de Gerenciamento de Provedor de Internet — NetUp

**Ciência da Computação | UNOESC São Miguel do Oeste**  
**Disciplinas:** Programação II, Engenharia de Software I e Banco de Dados II

## Site do projeto

O site do NetUp pode ser acessado pelo link abaixo:

[https://netup-netup-site.vercel.app/](https://netup-netup-site.vercel.app/)

## Resumo

O **NetUp** é um projeto de banco de dados desenvolvido para representar o funcionamento de um provedor de internet. O sistema reúne informações de clientes, provedores, planos, contratos, faturas e chamados técnicos.

A proposta é organizar esses dados em tabelas relacionadas, permitindo cadastrar clientes e seus endereços, registrar os planos oferecidos, acompanhar os contratos e consultar informações sobre pagamentos e atendimentos técnicos.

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

O diagrama apresenta as tabelas do projeto e como elas se relacionam. Abaixo estão representadas as entidades e seus principais campos, seguindo o modelo elaborado no Visual Paradigm.

```mermaid
erDiagram
    CLIENTE {
        int id PK
        varchar nome
        varchar cpf_cnpj UK
        varchar telefone
        varchar email
    }
    ENDERECO_CLIENTE {
        int id PK
        varchar cep
        varchar rua
        varchar numero
        varchar bairro
        varchar cidade
        char estado
        varchar referencia
        int id_cliente FK
    }
    PROVEDOR {
        int id PK
        varchar cnpj UK
        varchar razao_social UK
        varchar telefone
        varchar email
    }
    ENDERECO_PROVEDOR {
        int id PK
        varchar cep
        varchar rua
        varchar numero
        varchar bairro
        varchar cidade
        char estado
        varchar referencia
        int id_provedor FK
    }
    PLANO {
        int id PK
        varchar nome
        int velocidade_download
        int velocidade_upload
        numeric valor_mensal
        int id_provedor FK
    }
    CONTRATO {
        int id PK
        varchar status
        varchar fidelidade
        date data_inicio
        date data_fim
        varchar endereco_instalacao
        int id_cliente FK
        int id_plano FK
    }
    FATURA {
        int id PK
        date data_vencimento
        date data_pagamento
        numeric valor
        varchar status
        int id_contrato FK
    }
    TECNICO {
        int id PK
        varchar nome
        varchar telefone
        varchar email
    }
    CHAMADO_TECNICO {
        int id PK
        varchar tipo_problema
        text descricao
        varchar status
        date data_abertura
        date data_fechamento
        int id_cliente FK
        int id_tecnico FK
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
| PostgreSQL e Supabase | Banco de dados e autenticação |
| Java 21 e Spring Boot | API do sistema |
| HTML, CSS e JavaScript | Site e áreas de clientes e técnicos |
| DBeaver e SQL | Consultas, estrutura e regras do banco |
| Visual Paradigm | Modelagem e diagramas |
| GitHub | Versionamento do projeto |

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
2. Abra o DBeaver e conecte-se ao banco criado.
3. Execute o script principal:

```text
Diagrama NetUp e PSQL/NetUp_SQL_Completo.sql
```

4. Para executar as consultas e relatórios, utilize os arquivos:

```text
SQLs/sql_relatorios.sql
Roteiro trabalho/Relatorio1.sql
```

## Descrição dos relatórios/consultas previstos pelo modelo de negócio

**Relatório 1 (ORDER BY / WHERE):** Listar os clientes com plano ativo cuja fatura vence nos próximos 10 dias, apresentando o nome do cliente, CPF, endereço, plano contratado, velocidade de conexão e data de vencimento. Ordenar pela data de vencimento crescente.

**Relatório 2 (JOIN):** Listar os chamados técnicos abertos nos últimos 30 dias com status 'Aberto' ou 'Em Andamento', exibindo o número do chamado, nome do cliente, endereço, tipo de problema, técnico responsável e data de abertura. Ordenar pela data de abertura crescente.

**Relatório 3 (JOIN):** Listar os clientes e seus respectivos planos contratados, mostrando nome, CPF, endereço de instalação, nome do plano, velocidades de download e upload e valor mensal. Ordenar pelo nome do plano e, em seguida, pelo nome do cliente.

**Relatório 4 (Sumarização):** Mostrar, para cada plano, o total de clientes ativos, o faturamento mensal e a velocidade média de download. Exibir apenas os planos com pelo menos 5 clientes ativos e ordenar pelo faturamento total em ordem decrescente.

## Desenvolvedores

| Nome | Matrícula |
|------|-----------|
| Nathan Riffel | 417177 |
| Pedro Grope | 445992 |
| Matheus Meotti | 434789 |
| Leonardo Baron Spier | 446632 |
