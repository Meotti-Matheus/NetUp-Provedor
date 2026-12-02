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



## Artigo

# NetUp: sistema *web* de gerenciamento para provedor de internet

<p align="right">
Leonardo Baron Spier<br>
Matheus Meotti<br>
Nathan Riffel<br>
Pedro Grope<br>
Franciele Carla Petry<br>
Otilia Donato Barbosa<br>
Roberson Junior Fernandes Alves
</p>

<sub>Discentes do Curso de Ciência da Computação, Unoesc – Campus de São Miguel do Oeste, Rua Oiapoc, 211, São Miguel do Oeste – SC: Leonardo Baron Spier (leonardo.spier@unoesc.edu.br), Matheus Meotti (matheusmeotti05@gmail.com), Nathan Riffel (nathanhenrique3155@gmail.com) e Pedro Grope (pedro.0711.estudante@gmail.com).</sub>

<sub>Docentes do Curso de Ciência da Computação, Unoesc – Campus de São Miguel do Oeste: Franciele Carla Petry, Otilia Donato Barbosa e Roberson Junior Fernandes Alves.</sub>

## RESUMO

Este artigo apresenta o NetUp, um sistema *web* para o gerenciamento de um provedor de internet fictício, desenvolvido como trabalho final integrado das disciplinas de Programação II, Engenharia de Software I e Banco de Dados II do curso de Ciência da Computação da Unoesc. O sistema organiza informações que dependem umas das outras, como clientes, planos, contratos, faturas e chamados técnicos. O cliente contrata planos, acompanha faturas e abre chamados pelo site, enquanto o técnico atende os chamados, registra pagamentos e consulta relatórios. A solução foi construída em três camadas: um site em HTML, CSS e JavaScript, uma API em Java com Spring Boot e um banco de dados PostgreSQL hospedado no Supabase. No banco, foram aplicadas restrições, índices, visões, gatilhos, procedimentos armazenados, segurança por linha, usuários e grupos e uma rotina de cópia de segurança com restauração testada. O código Java aplica encapsulamento, herança e polimorfismo, é documentado com JavaDoc e possui testes com JUnit. O resultado é um sistema funcional, publicado na internet, em que as regras de negócio são garantidas pela aplicação e pelo banco de dados.

**Palavras-chave:** Provedor de internet. Sistema *web*. Spring Boot. PostgreSQL. Banco de dados.

## 1 INTRODUÇÃO

Um provedor de internet precisa controlar dados que se ligam entre si: o cliente contrata um plano, o contrato gera faturas todo mês e os problemas de conexão viram chamados que precisam de um técnico responsável. Quando esse controle é feito à mão ou em planilhas, aparecem faturas sem contrato, chamados sem responsável e dados repetidos. Um banco de dados bem modelado evita boa parte desses problemas, porque elimina a redundância e mantém os dados consistentes (Microsoft, 2025).

O objetivo deste trabalho foi desenvolver o NetUp, um sistema *web* com duas áreas: a do cliente, que acompanha o próprio plano, as faturas e os chamados, e a do técnico, que atende os chamados, registra os pagamentos e consulta relatórios. O projeto integra as três disciplinas do semestre: a API em Java aplica os conceitos de Programação Orientada a Objetos (POO); o sistema foi modelado com diagramas UML e versionado com Git e GitHub; e o banco de dados foi normalizado e implementado no PostgreSQL com os recursos estudados em Banco de Dados II.

## 2 DESENVOLVIMENTO

Esta seção apresenta os conceitos usados no trabalho, a forma como ele foi desenvolvido, o modelo de negócio, a modelagem, o banco de dados e os resultados.

### 2.1 REFERENCIAL TEÓRICO

A normalização organiza as tabelas de um banco relacional para evitar dados repetidos e dependências inconsistentes. Na terceira forma normal (3FN), cada campo que não faz parte da chave depende somente da chave da sua tabela (Microsoft, 2025). Além das tabelas, o PostgreSQL oferece recursos para garantir regras no próprio banco, como restrições CHECK, índices, visões (*views*), gatilhos (*triggers*), procedimentos armazenados (*stored procedures*) e segurança por linha (*Row Level Security*, RLS), que filtra as linhas que cada usuário pode ler ou alterar (PostgreSQL Global Development Group, 2024; Supabase, 2026).

Na programação orientada a objetos, o sistema é dividido em classes que reúnem dados e comportamentos. O encapsulamento protege os atributos de uma classe, a herança permite que uma classe reaproveite outra e o polimorfismo faz com que objetos diferentes respondam de forma própria à mesma chamada de método (Oracle, [20--]). Para documentar o sistema, foi usada a UML (*Unified Modeling Language*), linguagem-padrão para modelar a estrutura e o comportamento de sistemas orientados a objetos (Object Management Group, 2017).

### 2.2 MATERIAIS E MÉTODOS

O desenvolvimento foi incremental: o trabalho foi dividido em fases curtas, e cada fase só terminava com a sua parte funcionando, testada e publicada. As fases estão no Quadro 1. A redação do artigo segue Rover e Mello (2024).

**Quadro 1: Fases do desenvolvimento**

| Fase | Entrega |
|------|---------|
| 0 | Site, banco de dados no Supabase e publicação na Vercel |
| 1 | Login, cadastro e separação entre contas de cliente e de técnico |
| 2 | Área do cliente: plano, faturas e chamados |
| 3 | API em Java com Spring Boot |
| 4 | Área do técnico: lista de chamados e mudança de status |
| 5 | Contratação de plano e registro de pagamento com procedimentos armazenados |
| 6 | Relatórios com visões na área do técnico |
| 7 | Restrições, índices, usuários e grupos |
| 8 | Cópia de segurança, testes automatizados e documentação |

<sub>Fonte: os autores.</sub>

As tarefas de cada fase foram registradas em um quadro Kanban no GitHub Projects, disponível em https://github.com/users/Meotti-Matheus/projects/2. O quadro tem três colunas, "Todo" (a fazer), "In Progress" (em andamento) e "Done" (concluído), e mostra a situação de cada tarefa, como na Figura 1.

**Figura 1: Quadro Kanban de planejamento no GitHub Projects**

![Quadro Kanban de planejamento](docs/imagens/kanban.png)

<sub>Fonte: os autores.</sub>

O código foi versionado no GitHub, com um ou mais *commits* por fase. O trabalho feito em um *fork* foi levado ao repositório da equipe por um *pull request* com *merge commit*, mantendo o histórico. As tecnologias usadas estão no Quadro 2.

**Quadro 2: Tecnologias utilizadas**

| Tecnologia | Finalidade |
|------------|------------|
| PostgreSQL 17 e Supabase | Banco de dados e autenticação dos usuários |
| Java 21 e Spring Boot | API do sistema (Spring, 2026) |
| HTML, CSS e JavaScript | Site e áreas do cliente e do técnico |
| Vercel e Render | Hospedagem do site e da API |
| DBeaver | Execução dos *scripts* e consultas SQL |
| Visual Paradigm | Modelagem do banco e diagramas UML |
| JUnit 5 | Testes automatizados |
| Git e GitHub | Versionamento |

<sub>Fonte: os autores.</sub>

O sistema funciona em três camadas, como mostra o Diagrama 1. O site faz o login pelo Supabase, que devolve um *token* ao usuário. A API confere esse *token* em cada requisição e acessa o banco com um usuário próprio, o `netup_api`, que assume o papel do usuário logado em cada transação. Assim, as regras de segurança do banco valem também para a API, e nenhuma senha do banco fica exposta no navegador.

**Diagrama 1: Arquitetura do sistema**

```mermaid
flowchart LR
    N["Navegador<br/>HTML, CSS e JavaScript<br/>(Vercel)"] -- "HTTPS + token de login (JWT)" --> A["API Java<br/>Spring Boot<br/>(Render)"]
    N -- "cadastro e login" --> S["Supabase Auth"]
    A -- "JDBC, usuário netup_api" --> B[("PostgreSQL 17<br/>(Supabase)")]
    S --- B
```

<sub>Fonte: os autores.</sub>

A separação em camadas permitiu publicar o site, a API e o banco em serviços diferentes, sem custo.

### 2.3 MODELO DE NEGÓCIO

O NetUp representa um provedor de internet que vende planos mensais. O sistema tem três tipos de usuário: o visitante, que vê os planos na página inicial; o cliente, que cria uma conta, contrata um plano, acompanha as faturas e abre chamados; e o técnico, que atende os chamados, registra os pagamentos e consulta os relatórios. Os requisitos funcionais estão no Quadro 3.

**Quadro 3: Requisitos funcionais**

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

<sub>Fonte: os autores.</sub>

Pelo site, o cliente faz o próprio cadastro, contrata planos, acompanha as faturas e abre chamados, e o técnico controla os chamados, registra os pagamentos e emite os relatórios. Os cadastros de provedores, planos e técnicos e as alterações e remoções de registros são feitos pelo administrador direto no banco de dados. Os requisitos não funcionais estão no Quadro 4.

**Quadro 4: Requisitos não funcionais**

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

<sub>Fonte: os autores.</sub>

Além dos requisitos, o sistema segue as regras de negócio do Quadro 5, garantidas pela API e, sempre que possível, também pelo banco.

**Quadro 5: Regras de negócio**

| ID | Regra |
|----|-------|
| RN01 | Toda conta criada pelo site é de cliente; contas de técnico são criadas pelo administrador |
| RN02 | O CPF (11 dígitos) ou CNPJ (14 dígitos) do cliente é obrigatório e único |
| RN03 | Cada cliente pode ter apenas um contrato ativo por vez |
| RN04 | Ao contratar um plano, é gerada a primeira fatura, com vencimento em 30 dias e valor igual à mensalidade |
| RN05 | A fatura é "Pendente" ou "Paga"; a pendente com vencimento já passado aparece como "Atrasada" |
| RN06 | Fatura paga tem data de pagamento obrigatória, e fatura pendente não tem |
| RN07 | Ao abrir um chamado, o sistema define o cliente, a data e o status "Aberto" e escolhe o técnico com menos chamados em aberto |
| RN08 | Chamado "Aberto" pode ir para "Em Andamento" ou "Fechado"; "Em Andamento" só pode ir para "Fechado"; e "Fechado" só pode ser reaberto, voltando para "Aberto" |
| RN09 | Somente o técnico responsável pode alterar o status de um chamado |
| RN10 | Somente técnicos podem registrar o pagamento de faturas |
| RN11 | O cliente vê apenas os próprios dados; o técnico vê os dados de todos os clientes |

<sub>Fonte: os autores.</sub>

Essas regras aparecem nos diagramas e na implementação descritos nas próximas subseções.

### 2.4 MODELAGEM DO SISTEMA

Os diagramas de casos de uso, de sequência, de atividades e de estado foram feitos no Visual Paradigm na fase de análise e representam o modelo conceitual do sistema. Durante a implementação, algumas regras foram simplificadas, e essas diferenças são explicadas junto de cada diagrama. O diagrama de classes foi feito a partir do código da API.

#### 2.4.1 Diagrama de casos de uso

O diagrama de casos de uso, na Figura 2, tem 29 casos de uso e três atores: o administrador, o técnico e o cliente.

**Figura 2: Diagrama de casos de uso**

![Diagrama de casos de uso](docs/imagens/casos-de-uso.jpg)

<sub>Fonte: os autores.</sub>

O administrador reúne os cadastros, consultas, atualizações e remoções de clientes, provedores, planos, endereços e técnicos, além do registro de contratos e faturas e da emissão de relatórios. O técnico registra os chamados e atualiza o status deles, e o cliente realiza e acompanha chamados, consulta faturas, contratos e planos, paga faturas e atualiza os seus dados. Na implementação, as funções do administrador são feitas direto no banco, o chamado é aberto pelo próprio cliente com o técnico escolhido automaticamente (RN07), o pagamento é registrado pelo técnico (RN10) e a atualização dos dados do cliente é feita no banco.

#### 2.4.2 Diagramas de sequência

As Figuras 3, 4 e 5 mostram a troca de mensagens entre o ator, a tela, o controle e o banco de dados em três processos.

**Figura 3: Diagrama de sequência – Cadastrar cliente, contrato e primeira fatura**

![Diagrama de sequência – Cadastrar cliente, contrato e primeira fatura](docs/imagens/seq-contratacao.jpg)

<sub>Fonte: os autores.</sub>

**Figura 4: Diagrama de sequência – Registrar e consultar chamado técnico**

![Diagrama de sequência – Registrar e consultar chamado técnico](docs/imagens/seq-chamado.jpg)

<sub>Fonte: os autores.</sub>

**Figura 5: Diagrama de sequência – Atender e encerrar chamado técnico**

![Diagrama de sequência – Atender e encerrar chamado técnico](docs/imagens/seq-atender.jpg)

<sub>Fonte: os autores.</sub>

Nas Figuras 3 e 4, um atendente cadastra o cliente, o contrato e a fatura em etapas separadas e abre o chamado escolhendo o técnico. No sistema implementado, o próprio cliente faz o cadastro e a contratação pelo site, o contrato e a primeira fatura são criados de uma vez pelo procedimento `sp_contratar_plano`, e o técnico do chamado é escolhido pelo banco. A Figura 5 corresponde ao que foi implementado: o técnico consulta os seus chamados, inicia o atendimento e encerra o chamado.

#### 2.4.3 Diagramas de atividades

As Figuras 6 e 7 mostram o fluxo da contratação de um plano e do atendimento de um chamado.

**Figura 6: Diagrama de atividades – Contratar plano**

![Diagrama de atividades – Contratar plano](Diagrama%20NetUp%20e%20PSQL/Diagrama%20de%20atividade%20-%20Contratar%20plano.jpg)

<sub>Fonte: os autores.</sub>

**Figura 7: Diagrama de atividades – Atender chamado**

![Diagrama de atividades – Atender chamado](Diagrama%20NetUp%20e%20PSQL/Diagrama%20de%20atividade%20-%20Atender%20chamado.jpg)

<sub>Fonte: os autores.</sub>

A Figura 6 prevê a verificação do pagamento e a solicitação da instalação antes de concluir a contratação. No sistema, a contratação termina quando o cliente informa o plano e o endereço: o contrato e a primeira fatura são criados, e o pagamento acontece depois (RN03 e RN04). A Figura 7 corresponde ao atendimento implementado.

#### 2.4.4 Diagramas de estado

As Figuras 8 e 9 mostram os estados do chamado técnico e da fatura.

**Figura 8: Diagrama de estados – Chamado técnico**

![Diagrama de estados – Chamado técnico](Diagrama%20NetUp%20e%20PSQL/Diagrama%20de%20estados%20-%20Chamados.jpg)

<sub>Fonte: os autores.</sub>

**Figura 9: Diagrama de estados – Fatura**

![Diagrama de estados – Fatura](Diagrama%20NetUp%20e%20PSQL/Diagrama%20de%20estados%20-%20Faturas.jpg)

<sub>Fonte: os autores.</sub>

Os diagramas incluem estados de cancelamento que não foram implementados. No sistema, o chamado pode estar "Aberto", "Em Andamento" ou "Fechado", e ao ser reaberto volta para "Aberto" (RN08). A fatura é gravada como "Pendente" ou "Paga", e "Atrasada" é calculado pela API comparando o vencimento com a data atual (RN05).

#### 2.4.5 Diagrama de classes

O Diagrama 2 mostra as classes do pacote `model` da API, com os atributos, métodos e relacionamentos.

**Diagrama 2: Diagrama de classes**

```mermaid
classDiagram
    class Pessoa {
        <<abstract>>
        -Integer id
        -String nome
        -String telefone
        -String email
        +getTipo()* String
        +apresentar() String
    }
    class Cliente {
        -String cpfCnpj
        +getTipo() String
        +isPessoaJuridica() boolean
    }
    class Tecnico {
        +getTipo() String
    }
    class Provedor {
        -Integer id
        -String cnpj
        -String razaoSocial
    }
    class Plano {
        -Integer id
        -String nome
        -Integer velocidadeDownload
        -Integer velocidadeUpload
        -BigDecimal valorMensal
        +percentualDaVelocidade(int) int
    }
    class Contrato {
        -Integer id
        -StatusContrato status
        -String fidelidade
        -LocalDate dataInicio
        -LocalDate dataFim
        -String enderecoInstalacao
        +isAtivo() boolean
    }
    class Fatura {
        -Integer id
        -LocalDate dataVencimento
        -LocalDate dataPagamento
        -BigDecimal valor
        -StatusFatura status
        +situacaoEm(LocalDate) SituacaoFatura
    }
    class ChamadoTecnico {
        -Integer id
        -String tipoProblema
        -String descricao
        -StatusChamado status
        -LocalDate dataAbertura
        -LocalDate dataFechamento
        +mudarStatus(StatusChamado, LocalDate) void
    }
    class Perfil {
        -UUID id
        -String tipo
        -Integer idCliente
        -Integer idTecnico
        +isCliente() boolean
        +isTecnico() boolean
    }
    class ComRotulo {
        <<interface>>
        +getRotulo() String
    }
    class StatusChamado {
        <<enumeration>>
        ABERTO
        EM_ANDAMENTO
        FECHADO
        +podeMudarPara(StatusChamado) boolean
        +proximosPossiveis() List
    }
    class StatusFatura {
        <<enumeration>>
        PENDENTE
        PAGA
    }
    class StatusContrato {
        <<enumeration>>
        ATIVO
        SUSPENSO
        CANCELADO
    }
    Pessoa <|-- Cliente
    Pessoa <|-- Tecnico
    ComRotulo <|.. StatusChamado
    ComRotulo <|.. StatusFatura
    ComRotulo <|.. StatusContrato
    Provedor "1" -- "*" Plano
    Cliente "1" -- "*" Contrato
    Plano "1" -- "*" Contrato
    Contrato "1" -- "*" Fatura
    Cliente "1" -- "*" ChamadoTecnico
    Tecnico "1" -- "*" ChamadoTecnico
    ChamadoTecnico --> StatusChamado
    Fatura --> StatusFatura
    Contrato --> StatusContrato
```

<sub>Fonte: os autores.</sub>

A classe abstrata `Pessoa` reúne os dados comuns de clientes e técnicos, e os tipos enumerados de status implementam a interface `ComRotulo`, que liga cada valor ao texto gravado no banco.

### 2.5 BANCO DE DADOS

#### 2.5.1 Modelo relacional e dicionário de dados

O modelo relacional, na Figura 10, foi normalizado até a terceira forma normal (Microsoft, 2025). Os endereços ficaram em tabelas próprias, porque um cliente ou provedor pode ter mais de um, e as faturas se ligam ao contrato, e não direto ao cliente, para não repetir dados.

**Figura 10: Modelo lógico relacional**

![Modelo lógico relacional](NetUp%20Projeto.jpeg)

<sub>Fonte: os autores.</sub>

Além das nove tabelas da figura, foi criada a tabela `perfil`, que liga a conta de login do Supabase ao cliente ou ao técnico. O dicionário de dados de todas as tabelas está nos Quadros 6 a 13.

**Quadro 6: Tabela cliente**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | SERIAL | PK | Identificador do cliente |
| nome | VARCHAR(100) | NOT NULL | Nome do cliente |
| cpf_cnpj | VARCHAR(18) | NOT NULL, UNIQUE, CHECK (11 ou 14 dígitos) | CPF ou CNPJ, somente números |
| telefone | VARCHAR(15) | NOT NULL | Telefone |
| email | VARCHAR(100) | | E-mail |

<sub>Fonte: os autores.</sub>

**Quadro 7: Tabelas endereco_cliente e endereco_provedor**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | SERIAL | PK | Identificador do endereço |
| cep | VARCHAR(9) | NOT NULL, CHECK (00000-000) | CEP |
| rua | VARCHAR(100) | NOT NULL | Rua |
| numero | VARCHAR(10) | NOT NULL | Número |
| bairro | VARCHAR(50) | NOT NULL | Bairro |
| cidade | VARCHAR(50) | NOT NULL | Cidade |
| estado | CHAR(2) | NOT NULL, CHECK (duas letras maiúsculas) | UF |
| referencia | VARCHAR(100) | | Ponto de referência |
| id_cliente ou id_provedor | INTEGER | NOT NULL, FK | Dono do endereço |

<sub>Fonte: os autores.</sub>

**Quadro 8: Tabela provedor**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | SERIAL | PK | Identificador do provedor |
| cnpj | VARCHAR(18) | NOT NULL, UNIQUE, CHECK (14 dígitos) | CNPJ |
| razao_social | VARCHAR(100) | NOT NULL, UNIQUE | Razão social |
| telefone | VARCHAR(15) | NOT NULL | Telefone |
| email | VARCHAR(100) | NOT NULL | E-mail |

<sub>Fonte: os autores.</sub>

**Quadro 9: Tabela plano**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | SERIAL | PK | Identificador do plano |
| nome | VARCHAR(100) | NOT NULL | Nome do plano |
| velocidade_download | INT | NOT NULL, CHECK (maior que zero) | *Download* em Mbps |
| velocidade_upload | INT | NOT NULL, CHECK (maior que zero) | *Upload* em Mbps |
| valor_mensal | NUMERIC(10,2) | NOT NULL, CHECK (maior que zero) | Mensalidade |
| id_provedor | INTEGER | NOT NULL, FK | Provedor do plano |

<sub>Fonte: os autores.</sub>

**Quadro 10: Tabela contrato**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | SERIAL | PK | Identificador do contrato |
| status | VARCHAR(20) | NOT NULL, CHECK (Ativo, Suspenso ou Cancelado) | Situação do contrato |
| fidelidade | VARCHAR(10) | | Período de fidelidade |
| data_inicio | DATE | NOT NULL | Início do contrato |
| data_fim | DATE | CHECK (não anterior ao início) | Fim do contrato |
| endereco_instalacao | VARCHAR(200) | NOT NULL | Endereço de instalação |
| id_cliente | INTEGER | NOT NULL, FK | Cliente |
| id_plano | INTEGER | NOT NULL, FK | Plano contratado |

<sub>Fonte: os autores.</sub>

**Quadro 11: Tabela fatura**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | SERIAL | PK | Identificador da fatura |
| data_vencimento | DATE | NOT NULL | Vencimento |
| data_pagamento | DATE | Obrigatória quando paga | Data do pagamento |
| valor | NUMERIC(10,2) | NOT NULL, CHECK (maior que zero) | Valor |
| status | VARCHAR(20) | NOT NULL, CHECK (Pendente ou Paga) | Situação da fatura |
| id_contrato | INTEGER | NOT NULL, FK | Contrato da fatura |

<sub>Fonte: os autores.</sub>

**Quadro 12: Tabelas tecnico e chamado_tecnico**

| Tabela | Coluna | Tipo | Restrições | Descrição |
|--------|--------|------|------------|-----------|
| tecnico | id | SERIAL | PK | Identificador do técnico |
| tecnico | nome | VARCHAR(100) | NOT NULL | Nome |
| tecnico | telefone | VARCHAR(15) | | Telefone |
| tecnico | email | VARCHAR(100) | | E-mail |
| chamado_tecnico | id | SERIAL | PK | Número do chamado |
| chamado_tecnico | tipo_problema | VARCHAR(100) | NOT NULL | Tipo do problema |
| chamado_tecnico | descricao | TEXT | | Descrição do problema |
| chamado_tecnico | status | VARCHAR(20) | NOT NULL, CHECK (Aberto, Em Andamento ou Fechado) | Situação do chamado |
| chamado_tecnico | data_abertura | DATE | NOT NULL | Data de abertura |
| chamado_tecnico | data_fechamento | DATE | Obrigatória quando fechado | Data de fechamento |
| chamado_tecnico | id_cliente | INTEGER | NOT NULL, FK | Cliente |
| chamado_tecnico | id_tecnico | INTEGER | NOT NULL, FK | Técnico responsável |

<sub>Fonte: os autores.</sub>

**Quadro 13: Tabela perfil**

| Coluna | Tipo | Restrições | Descrição |
|--------|------|------------|-----------|
| id | UUID | PK, FK para auth.users | Conta de login |
| tipo | VARCHAR(10) | NOT NULL, CHECK (cliente ou tecnico) | Tipo da conta |
| id_cliente | INT | UNIQUE, FK | Cliente da conta |
| id_tecnico | INT | UNIQUE, FK | Técnico da conta |

<sub>Fonte: os autores.</sub>

O dicionário também está no arquivo `NetUp Dicionário de Dados.pdf` do repositório, e cada tabela e coluna tem um comentário registrado no próprio banco.

#### 2.5.2 Scripts de criação

Os *scripts* estão no repositório e devem ser executados na ordem do Quadro 14. Cada arquivo tem comentários explicando os comandos.

**Quadro 14: Ordem de execução dos scripts**

| Ordem | Arquivo | Conteúdo |
|-------|---------|----------|
| 1 | `Diagrama NetUp e PSQL/NetUp_SQL_Completo.sql` | Tabelas e chaves estrangeiras |
| 2 | `SQLs/sql_dadosTeste.sql` | Dados de teste |
| 3 | `SQLs/01_perfil_cadastro.sql` | Tabela `perfil` e gatilho do cadastro |
| 4 | `SQLs/02_rls.sql` | Segurança por linha |
| 5 | `SQLs/03_abrir_chamado.sql` | Gatilho de abertura de chamado |
| 6 | `SQLs/10_constraints_indices.sql` | Restrições CHECK e índices |
| 7 | `SQLs/20_usuario_api.sql` | Usuário da API |
| 8 | `SQLs/30_area_tecnico.sql` | Alteração de chamados pelo técnico |
| 9 | `SQLs/40_procedures.sql` | Procedimentos armazenados |
| 10 | `SQLs/50_views.sql` | Visões dos relatórios |
| 11 | `SQLs/60_usuarios_grupos.sql` | Usuários, grupos e privilégios |

<sub>Fonte: os autores.</sub>

O Código 1 mostra, como exemplo, a criação da tabela `contrato`. As demais tabelas seguem o mesmo padrão.

**Código 1: Criação da tabela contrato**

```sql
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

ALTER TABLE contrato
ADD CONSTRAINT fk_contrato_cliente
FOREIGN KEY (id_cliente) REFERENCES cliente(id);
```

<sub>Fonte: os autores.</sub>

#### 2.5.3 Restrições, índices e segurança

Foram criadas 15 restrições CHECK, para que o banco recuse dados inválidos mesmo quando inseridos fora do site. O Código 2 mostra duas delas: o CPF ou CNPJ só com números e a fatura paga sempre com data de pagamento.

**Código 2: Exemplos de restrições CHECK**

```sql
ALTER TABLE cliente ADD CONSTRAINT ck_cliente_cpf_cnpj
  CHECK (cpf_cnpj ~ '^([0-9]{11}|[0-9]{14})$');

ALTER TABLE fatura ADD CONSTRAINT ck_fatura_pagamento
  CHECK ((status = 'Paga') = (data_pagamento IS NOT NULL));
```

<sub>Fonte: os autores.</sub>

Também foram criados 11 índices: oito nas chaves estrangeiras, que o PostgreSQL não indexa sozinho, e três nas colunas filtradas pelos relatórios. A segurança por linha foi ativada em todas as tabelas, e as políticas fazem com que o cliente veja apenas os próprios contratos, faturas e chamados, enquanto o técnico vê tudo (RN11).

#### 2.5.4 Gatilhos e procedimentos armazenados

Foram criados dois gatilhos. O `ao_criar_usuario` é executado quando alguém cria uma conta no site: ele valida o CPF ou CNPJ e cria o cliente e o perfil, sempre como cliente (RN01 e RN02). O `antes_de_abrir_chamado` completa o chamado antes de gravar, definindo o cliente, a data, o status "Aberto" e o técnico com menos chamados em aberto (RN07). Assim, o site só envia o problema e a descrição.

Também foram criados dois procedimentos armazenados. O `sp_contratar_plano` recusa o cliente que já tem contrato ativo, cria o contrato e gera a primeira fatura (RN03 e RN04). O `sp_registrar_pagamento` aceita apenas técnicos, bloqueia a fatura para evitar dois pagamentos ao mesmo tempo e recusa fatura já paga ou data futura (RN10). Quando um procedimento recusa a operação, a mensagem do banco, como "Você já tem um plano ativo.", aparece na tela do usuário.

#### 2.5.5 Relatórios com junções e visões

Os quatro relatórios do modelo de negócio foram criados como visões, que juntam as tabelas com JOIN e são consultadas na área do técnico. O relatório 1, no Código 3, lista as faturas pendentes de contratos ativos que vencem nos próximos 10 dias.

**Código 3: Relatório 1 – Faturas que vencem nos próximos 10 dias**

```sql
CREATE OR REPLACE VIEW public.vw_vencimentos_proximos
WITH (security_invoker = true) AS
SELECT f.id AS fatura, c.nome AS cliente, c.cpf_cnpj,
       ct.endereco_instalacao AS endereco, p.nome AS plano,
       p.velocidade_download || ' Mbps' AS velocidade_conexao,
       f.valor, f.data_vencimento
FROM public.cliente c
INNER JOIN public.contrato ct ON ct.id_cliente = c.id
INNER JOIN public.plano p ON p.id = ct.id_plano
INNER JOIN public.fatura f ON f.id_contrato = ct.id
WHERE ct.status = 'Ativo'
  AND f.status = 'Pendente'
  AND f.data_vencimento BETWEEN (now() AT TIME ZONE 'America/Sao_Paulo')::date
                            AND (now() AT TIME ZONE 'America/Sao_Paulo')::date + 10
ORDER BY f.data_vencimento ASC;
```

<sub>Fonte: os autores.</sub>

O relatório 2, no Código 4, lista os chamados abertos ou em andamento dos últimos 30 dias.

**Código 4: Relatório 2 – Chamados pendentes dos últimos 30 dias**

```sql
CREATE OR REPLACE VIEW public.vw_chamados_pendentes
WITH (security_invoker = true) AS
SELECT ch.id AS numero_chamado, c.nome AS cliente,
       ct.endereco_instalacao AS endereco, ch.tipo_problema, ch.status,
       t.nome AS tecnico_responsavel, ch.data_abertura
FROM public.chamado_tecnico ch
INNER JOIN public.cliente c ON c.id = ch.id_cliente
INNER JOIN public.tecnico t ON t.id = ch.id_tecnico
LEFT JOIN public.contrato ct ON ct.id_cliente = c.id AND ct.status = 'Ativo'
WHERE ch.status IN ('Aberto', 'Em Andamento')
  AND ch.data_abertura >= (now() AT TIME ZONE 'America/Sao_Paulo')::date - 30
ORDER BY ch.data_abertura ASC;
```

<sub>Fonte: os autores.</sub>

O relatório 3, no Código 5, lista os clientes e os planos contratados.

**Código 5: Relatório 3 – Clientes e planos contratados**

```sql
CREATE OR REPLACE VIEW public.vw_clientes_planos
WITH (security_invoker = true) AS
SELECT c.nome AS cliente, c.cpf_cnpj, ct.endereco_instalacao, ct.status,
       p.nome AS plano, p.velocidade_download, p.velocidade_upload, p.valor_mensal
FROM public.cliente c
INNER JOIN public.contrato ct ON ct.id_cliente = c.id
INNER JOIN public.plano p ON p.id = ct.id_plano
ORDER BY p.nome ASC, c.nome ASC;
```

<sub>Fonte: os autores.</sub>

O relatório 4, no Código 6, mostra para cada plano o total de clientes ativos, o faturamento mensal e a velocidade média de *download*. A consulta final exibe só os planos com pelo menos cinco clientes ativos.

**Código 6: Relatório 4 – Desempenho dos planos**

```sql
CREATE OR REPLACE VIEW public.vw_desempenho_planos
WITH (security_invoker = true) AS
SELECT p.nome AS plano,
       COUNT(ct.id) AS total_clientes_ativos,
       SUM(p.valor_mensal) AS faturamento_mensal_total,
       ROUND(AVG(p.velocidade_download)) AS velocidade_media_download
FROM public.plano p
INNER JOIN public.contrato ct ON ct.id_plano = p.id
WHERE ct.status = 'Ativo'
GROUP BY p.id, p.nome
ORDER BY faturamento_mensal_total DESC;

SELECT * FROM vw_desempenho_planos WHERE total_clientes_ativos >= 5;
```

<sub>Fonte: os autores.</sub>

Como os relatórios ficam salvos no banco, o site e o DBeaver usam exatamente a mesma consulta.

#### 2.5.6 Políticas de acesso e cópia de segurança

Os usuários e grupos do banco estão no Quadro 15. Os grupos não têm login e reúnem os privilégios, e cada usuário herda os privilégios do seu grupo.

**Quadro 15: Usuários, grupos e privilégios**

| Grupo | Usuário | Privilégios |
|-------|---------|-------------|
| grupo_gerencia | ana_gerente | Leitura de todas as tabelas e das quatro visões |
| grupo_suporte | bruno_suporte | Leitura de clientes, contratos, planos, técnicos e chamados; alteração só do status e da data de fechamento dos chamados |
| grupo_financeiro | carla_financeiro | Leitura de clientes, contratos, planos e faturas; alteração só do status e da data de pagamento das faturas |
| anon e authenticated | netup_api | Usuário da API, que só acessa os dados no papel do usuário logado |

<sub>Fonte: os autores.</sub>

A cópia de segurança (*backup*) é feita com o `pg_dump` pelo *script* `backup/backup.ps1`, toda semana, antes de rodar qualquer *script* novo e antes da apresentação. São guardadas as quatro cópias mais recentes, no computador de um integrante e em uma pasta de nuvem da equipe, nunca no GitHub, porque contêm dados pessoais. A restauração foi testada com o *script* `backup/restore_teste.ps1`, que restaura a cópia em um PostgreSQL local e compara a quantidade de linhas de cada tabela. No teste, as dez tabelas voltaram com a mesma quantidade de linhas.

### 2.6 RESULTADOS

#### 2.6.1 Implementação da API

A API está organizada nos pacotes `controller`, `service`, `repository`, `model`, `dto`, `excecao`, `seguranca` e `config`. Os conceitos de orientação a objetos aparecem assim:

- encapsulamento: os atributos das entidades são privados. A classe `ChamadoTecnico` não tem `setStatus`, e o status só muda pelo método `mudarStatus`, que valida a transição;
- herança: `Cliente` e `Tecnico` herdam da classe abstrata `Pessoa`, e as exceções do sistema herdam de `NetUpException`;
- polimorfismo: cada valor de `StatusChamado` tem a sua própria versão do método `podeMudarPara`, como mostra o Código 7, e cada exceção devolve o seu próprio código de resposta.

**Código 7: Polimorfismo no tipo enumerado StatusChamado**

```java
public enum StatusChamado implements ComRotulo {
    ABERTO("Aberto") {
        @Override
        public boolean podeMudarPara(StatusChamado novo) {
            return novo == EM_ANDAMENTO || novo == FECHADO;
        }
    },
    EM_ANDAMENTO("Em Andamento") {
        @Override
        public boolean podeMudarPara(StatusChamado novo) {
            return novo == FECHADO;
        }
    },
    FECHADO("Fechado") {
        @Override
        public boolean podeMudarPara(StatusChamado novo) {
            return novo == ABERTO;
        }
    };
    // ...
}
```

<sub>Fonte: os autores.</sub>

Todas as classes e métodos públicos têm JavaDoc, e o código segue as convenções de nomes do Java. Foram criados 33 testes com JUnit 5, que verificam as transições de status, a situação das faturas, a herança entre as classes, o tratamento de erros e as validações dos dados. Na execução, todos passaram.

#### 2.6.2 Telas do sistema

O sistema está publicado em https://netup-netup-site.vercel.app/ e funciona no computador e no celular. A página inicial está na Figura 11, e os planos e as etapas de contratação, na Figura 12.

**Figura 11: Página inicial**

![Página inicial](docs/imagens/inicio.png)

<sub>Fonte: os autores.</sub>

**Figura 12: Planos disponíveis e etapas de contratação**

![Planos disponíveis e etapas de contratação](docs/imagens/planos.png)

<sub>Fonte: os autores.</sub>

O acesso é feito com e-mail e senha (Figura 13), e a criação de conta pede nome, CPF ou CNPJ, telefone, e-mail e senha (Figura 14).

**Figura 13: Tela de login**

![Tela de login](docs/imagens/login.png)

<sub>Fonte: os autores.</sub>

**Figura 14: Tela de criação de conta**

![Tela de criação de conta](docs/imagens/criar-conta.png)

<sub>Fonte: os autores.</sub>

Na área do cliente aparecem o plano, os chamados e as faturas (Figura 15). Quem ainda não tem plano vê o formulário de contratação (Figura 16).

**Figura 15: Área do cliente**

![Área do cliente](docs/imagens/area-cliente.png)

<sub>Fonte: os autores.</sub>

**Figura 16: Formulário de contratação de plano**

![Formulário de contratação de plano](docs/imagens/contratar.png)

<sub>Fonte: os autores.</sub>

Na área do técnico, os chamados podem ser filtrados por status, e os chamados do técnico logado mostram os botões das ações permitidas (Figura 17). A mesma área lista as faturas em aberto, com o botão de registrar pagamento, e os quatro relatórios (Figura 18).

**Figura 17: Área do técnico – chamados**

![Área do técnico – chamados](docs/imagens/tecnico-chamados.png)

<sub>Fonte: os autores.</sub>

**Figura 18: Área do técnico – faturas em aberto e relatórios**

![Área do técnico – faturas em aberto e relatórios](docs/imagens/tecnico-faturas-relatorios.png)

<sub>Fonte: os autores.</sub>

As telas cobrem as duas áreas do sistema e os requisitos atendidos pelo site.

### 2.7 DISCUSSÃO DOS RESULTADOS

O principal resultado foi garantir as regras de negócio em mais de uma camada. A API valida as transições de status e os dados de entrada, e o banco, com restrições, gatilhos, procedimentos e segurança por linha, garante as mesmas regras mesmo quando os dados são alterados fora do site, como pelo DBeaver.

O trabalho em fases curtas ajudou a encontrar erros cedo. Um exemplo foi o fuso horário: o servidor do banco usa o horário UTC, então depois das 21 horas a data dele já era a do dia seguinte. A correção foi calcular as datas no fuso de São Paulo. Entre as limitações, os serviços gratuitos desligam a API após 15 minutos sem uso e pausam o banco após cerca de sete dias, o que deixa o primeiro acesso mais lento.

## 3 CONCLUSÃO

O objetivo de desenvolver um sistema *web* para gerenciar um provedor de internet foi atingido. O NetUp está publicado e permite que clientes contratem planos, acompanhem faturas e abram chamados, e que técnicos atendam os chamados, registrem pagamentos e consultem relatórios.

O trabalho reuniu as três disciplinas do semestre: a API aplicou os conceitos de orientação a objetos, com persistência, JavaDoc e testes; o sistema foi modelado com diagramas UML e versionado no GitHub; e o banco foi normalizado e implementado com restrições, índices, visões, gatilhos, procedimentos, políticas de acesso e cópia de segurança. Como trabalhos futuros, ficam uma área administrativa para cadastrar provedores, planos e técnicos, a geração automática das faturas mensais e a integração com meios de pagamento.

### NetUp: web management system for an internet service provider

## ABSTRACT

This article presents NetUp, a web system for managing a fictitious internet service provider, developed as the final integrated project of the Programming II, Software Engineering I and Database II courses of the Computer Science program at Unoesc. The system organizes interdependent information, such as customers, plans, contracts, invoices and technical support tickets. Customers subscribe to plans, follow their invoices and open tickets on the website, while technicians handle tickets, register payments and view reports. The solution was built in three layers: a website in HTML, CSS and JavaScript, an API in Java with Spring Boot and a PostgreSQL database hosted on Supabase. The database applies constraints, indexes, views, triggers, stored procedures, row level security, users and groups, and a backup routine with a tested restore. The Java code applies encapsulation, inheritance and polymorphism, is documented with JavaDoc and has tests with JUnit. The result is a functional system, published on the internet, in which the business rules are guaranteed by both the application and the database.

**Keywords:** Internet service provider. Web system. Spring Boot. PostgreSQL. Database.

## REFERÊNCIAS

MICROSOFT. **Descrição das noções básicas de normalização do banco de dados**. [S. l.], 2025. Disponível em: https://learn.microsoft.com/pt-br/office/troubleshoot/access/database-normalization-description. Acesso em: 1 dez. 2026.

OBJECT MANAGEMENT GROUP. **Unified Modeling Language**: version 2.5.1. [S. l.], 2017. Disponível em: https://www.omg.org/spec/UML/2.5.1. Acesso em: 1 dez. 2026.

ORACLE. **The Java Tutorials**: learning the Java language. [S. l.], [20--]. Disponível em: https://docs.oracle.com/javase/tutorial/java/. Acesso em: 1 dez. 2026.

POSTGRESQL GLOBAL DEVELOPMENT GROUP. **PostgreSQL 17 documentation**. [S. l.], 2024. Disponível em: https://www.postgresql.org/docs/17/. Acesso em: 1 dez. 2026.

ROVER, Ardinete; MELLO, Regina Oneda. **Normas da ABNT**: orientações para a produção científica. 2. ed. Joaçaba: Editora Unoesc, 2024.

SPRING. **Spring Boot reference documentation**. [S. l.], 2026. Disponível em: https://docs.spring.io/spring-boot/. Acesso em: 1 dez. 2026.

SUPABASE. **Row Level Security**. [S. l.], 2026. Disponível em: https://supabase.com/docs/guides/database/postgres/row-level-security. Acesso em: 1 dez. 2026.
