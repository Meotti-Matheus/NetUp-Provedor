# Sistema de Gerenciamento de Provedor de Internet — NetUp

**Trabalho Final A1 — Banco de Dados I | Ciência da Computação | UNOESC São Miguel do Oeste — 2026/02**  
**Professor:** Roberson Junior Fernandes Alves

## Resumo

O **NetUp** é um sistema de gerenciamento para provedores de internet, desenvolvido como trabalho final da disciplina de Banco de Dados I. O projeto reúne um site, uma API em Java e um banco de dados PostgreSQL. Nele, visitantes consultam planos, clientes acompanham contratos, faturas e chamados, e técnicos atualizam chamados, registram pagamentos e consultam relatórios.

O banco organiza os dados de clientes, provedores, planos, contratos, faturas e chamados técnicos. O acesso às informações segue o perfil de cada usuário.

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
├── Diagrama NetUp e PSQL/       # Script principal, modelos e diagramas
├── SQLs/                        # Políticas, procedures, views e consultas
├── netup-api/                   # API Java e testes automatizados
├── netup-site/                  # Site, login e áreas de cliente e técnico
├── backup/                      # Scripts e orientações para backup/restauração
├── NetUp.vpp                    # Arquivo do Visual Paradigm
├── NetUp Dicionário de Dados.pdf
├── NetUp Projeto.jpeg
└── README.md                    # Documentação do projeto
```

## Aplicação

O site fica em `netup-site/`, a API em `netup-api/` e os arquivos do banco em `Diagrama NetUp e PSQL/` e `SQLs/`. O banco PostgreSQL usa o Supabase para autenticação e controle de acesso por perfil. Os scripts SQL registram a estrutura, as regras e as consultas usadas pelo sistema.

## Relatórios

Os relatórios da aplicação estão definidos como views em `SQLs/50_views.sql`. O arquivo `SQLs/sql_relatorios.sql` também mantém as consultas originais do trabalho.

1. Faturas pendentes de contratos ativos que vencem nos próximos 10 dias.
2. Chamados abertos ou em andamento registrados nos últimos 30 dias.
3. Contratos dos clientes com plano, endereço de instalação, velocidades e valor mensal.
4. Contratos ativos, faturamento mensal e velocidade média de download por plano. A view atual não aplica o filtro mínimo de cinco clientes presente na consulta original.

## Desenvolvedores

| Nome | Matrícula |
|------|-----------|
| Nathan Riffel | 417177 |
| Pedro Engelmann Grope | 445992 |
| Matheus Meotti | 434789 |
| Leonardo Baron Spier | 446632 |
