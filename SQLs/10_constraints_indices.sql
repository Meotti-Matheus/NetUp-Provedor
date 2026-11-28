-- 10_constraints_indices.sql
-- Regras (constraints) e índices das tabelas do NetUp.
--
-- Os CHECKs fazem o próprio banco recusar dado errado, tipo um CPF com letra ou
-- uma fatura paga sem data de pagamento. Assim não depende só do site ou do Java
-- validarem, se alguém inserir pelo DBeaver o banco barra do mesmo jeito.
-- Os índices deixam as buscas e os JOINs dos relatórios mais rápidos.
--
-- Dá pra rodar mais de uma vez sem erro, porque cada regra é apagada (se existir)
-- antes de ser criada de novo, e os índices usam IF NOT EXISTS.


-- 0. Ajuste antes das regras: data do chamado no fuso de Brasília
-- O trigger que abre chamado usava CURRENT_DATE, que no Supabase é UTC. Depois
-- das 21h o chamado ficava com a data de amanhã e, se o técnico fechasse no mesmo
-- dia, a regra ck_chamado_fechamento lá embaixo ia reclamar que fechou antes de
-- abrir. Então a função é recriada pegando a data de Brasília.
CREATE OR REPLACE FUNCTION public.preparar_chamado()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER SET search_path = ''
AS $$
BEGIN
  -- chamado inserido pelo DBeaver (administrador) ou por técnico: não mexe em nada
  IF auth.uid() IS NULL OR public.sou_tecnico() THEN
    RETURN NEW;
  END IF;

  -- cliente: quem decide os campos é o banco, não o site
  NEW.id_cliente := public.meu_cliente();
  NEW.status := 'Aberto';
  NEW.data_abertura := (now() AT TIME ZONE 'America/Sao_Paulo')::date;
  NEW.data_fechamento := NULL;

  -- escolhe o técnico com menos chamados em aberto
  SELECT t.id INTO NEW.id_tecnico
  FROM public.tecnico t
  LEFT JOIN public.chamado_tecnico c
    ON c.id_tecnico = t.id AND c.status <> 'Fechado'
  GROUP BY t.id
  ORDER BY COUNT(c.id), t.id
  LIMIT 1;

  RETURN NEW;
END;
$$;


-- 1. Regras (CHECK)

-- Cliente: CPF (11 números) ou CNPJ (14 números), só dígitos
ALTER TABLE cliente DROP CONSTRAINT IF EXISTS ck_cliente_cpf_cnpj;
ALTER TABLE cliente ADD CONSTRAINT ck_cliente_cpf_cnpj
  CHECK (cpf_cnpj ~ '^([0-9]{11}|[0-9]{14})$');

-- Provedor: CNPJ com 14 números
ALTER TABLE provedor DROP CONSTRAINT IF EXISTS ck_provedor_cnpj;
ALTER TABLE provedor ADD CONSTRAINT ck_provedor_cnpj
  CHECK (cnpj ~ '^[0-9]{14}$');

-- Endereços: UF com 2 letras maiúsculas e CEP no formato 00000-000
ALTER TABLE endereco_cliente DROP CONSTRAINT IF EXISTS ck_endereco_cliente_uf;
ALTER TABLE endereco_cliente ADD CONSTRAINT ck_endereco_cliente_uf
  CHECK (estado ~ '^[A-Z]{2}$');
ALTER TABLE endereco_cliente DROP CONSTRAINT IF EXISTS ck_endereco_cliente_cep;
ALTER TABLE endereco_cliente ADD CONSTRAINT ck_endereco_cliente_cep
  CHECK (cep ~ '^[0-9]{5}-[0-9]{3}$');

ALTER TABLE endereco_provedor DROP CONSTRAINT IF EXISTS ck_endereco_provedor_uf;
ALTER TABLE endereco_provedor ADD CONSTRAINT ck_endereco_provedor_uf
  CHECK (estado ~ '^[A-Z]{2}$');
ALTER TABLE endereco_provedor DROP CONSTRAINT IF EXISTS ck_endereco_provedor_cep;
ALTER TABLE endereco_provedor ADD CONSTRAINT ck_endereco_provedor_cep
  CHECK (cep ~ '^[0-9]{5}-[0-9]{3}$');

-- Plano: velocidades e valor maiores que zero
ALTER TABLE plano DROP CONSTRAINT IF EXISTS ck_plano_velocidades;
ALTER TABLE plano ADD CONSTRAINT ck_plano_velocidades
  CHECK (velocidade_download > 0 AND velocidade_upload > 0);
ALTER TABLE plano DROP CONSTRAINT IF EXISTS ck_plano_valor;
ALTER TABLE plano ADD CONSTRAINT ck_plano_valor
  CHECK (valor_mensal > 0);

-- Contrato: status permitidos e data final depois da inicial
ALTER TABLE contrato DROP CONSTRAINT IF EXISTS ck_contrato_status;
ALTER TABLE contrato ADD CONSTRAINT ck_contrato_status
  CHECK (status IN ('Ativo', 'Suspenso', 'Cancelado'));
ALTER TABLE contrato DROP CONSTRAINT IF EXISTS ck_contrato_datas;
ALTER TABLE contrato ADD CONSTRAINT ck_contrato_datas
  CHECK (data_fim IS NULL OR data_fim >= data_inicio);

-- Fatura: status permitidos, valor positivo e coerência com o pagamento
ALTER TABLE fatura DROP CONSTRAINT IF EXISTS ck_fatura_status;
ALTER TABLE fatura ADD CONSTRAINT ck_fatura_status
  CHECK (status IN ('Pendente', 'Paga'));
ALTER TABLE fatura DROP CONSTRAINT IF EXISTS ck_fatura_valor;
ALTER TABLE fatura ADD CONSTRAINT ck_fatura_valor
  CHECK (valor > 0);
ALTER TABLE fatura DROP CONSTRAINT IF EXISTS ck_fatura_pagamento;
ALTER TABLE fatura ADD CONSTRAINT ck_fatura_pagamento
  CHECK ((status = 'Paga') = (data_pagamento IS NOT NULL));

-- Chamado: status permitidos e coerência com a data de fechamento
ALTER TABLE chamado_tecnico DROP CONSTRAINT IF EXISTS ck_chamado_status;
ALTER TABLE chamado_tecnico ADD CONSTRAINT ck_chamado_status
  CHECK (status IN ('Aberto', 'Em Andamento', 'Fechado'));
ALTER TABLE chamado_tecnico DROP CONSTRAINT IF EXISTS ck_chamado_fechamento;
ALTER TABLE chamado_tecnico ADD CONSTRAINT ck_chamado_fechamento
  CHECK (
    (status = 'Fechado' AND data_fechamento IS NOT NULL AND data_fechamento >= data_abertura)
    OR (status <> 'Fechado' AND data_fechamento IS NULL)
  );

-- 2. Índices
-- O PostgreSQL não cria índice sozinho nas chaves estrangeiras, só na chave
-- primária. Como quase todo JOIN usa essas colunas, vale criar.

CREATE INDEX IF NOT EXISTS idx_endereco_cliente_cliente ON endereco_cliente (id_cliente);
CREATE INDEX IF NOT EXISTS idx_endereco_provedor_provedor ON endereco_provedor (id_provedor);
CREATE INDEX IF NOT EXISTS idx_plano_provedor ON plano (id_provedor);
CREATE INDEX IF NOT EXISTS idx_contrato_cliente ON contrato (id_cliente);
CREATE INDEX IF NOT EXISTS idx_contrato_plano ON contrato (id_plano);
CREATE INDEX IF NOT EXISTS idx_fatura_contrato ON fatura (id_contrato);
CREATE INDEX IF NOT EXISTS idx_chamado_cliente ON chamado_tecnico (id_cliente);
CREATE INDEX IF NOT EXISTS idx_chamado_tecnico ON chamado_tecnico (id_tecnico);

-- colunas que as views de relatório usam no WHERE
CREATE INDEX IF NOT EXISTS idx_fatura_vencimento ON fatura (data_vencimento);           -- relatório 1
CREATE INDEX IF NOT EXISTS idx_chamado_status_abertura ON chamado_tecnico (status, data_abertura); -- relatório 2
CREATE INDEX IF NOT EXISTS idx_contrato_status ON contrato (status);                    -- relatórios 1 e 4
