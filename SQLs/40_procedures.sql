-- 40_procedures.sql
-- As duas stored procedures do NetUp: contratar plano e registrar pagamento.
--
-- Procedure é um bloco de código que fica guardado dentro do banco e a gente
-- chama com CALL. A vantagem é que a regra fica num lugar só: não importa se quem
-- chama é a API em Java ou alguém no DBeaver, as validações são as mesmas.
--
-- As duas são SECURITY DEFINER, ou seja, rodam com a permissão de quem criou e
-- não de quem chamou. Precisa disso porque o cliente não tem permissão de
-- INSERT em contrato e fatura (nem o técnico de UPDATE em fatura). Pra não virar
-- uma porta aberta, cada uma confere lá dentro quem está logado antes de fazer
-- qualquer coisa.


-- 1. Contratar plano
-- O cliente logado escolhe o plano e informa o endereço. A procedure cria o
-- contrato e já gera a primeira fatura, vencendo em 30 dias. Como é tudo dentro
-- de uma procedure, ou acontece as duas coisas ou não acontece nenhuma.
-- O p_id_contrato é INOUT, é por ele que o número do contrato novo volta.
-- A data de hoje é pega no fuso de Brasília, porque o servidor do Supabase usa
-- UTC e depois das 21h o CURRENT_DATE dele já seria o dia seguinte.
CREATE OR REPLACE PROCEDURE public.sp_contratar_plano(
  p_id_plano INT,
  p_endereco VARCHAR,
  p_fidelidade VARCHAR,
  INOUT p_id_contrato INT DEFAULT NULL
)
LANGUAGE plpgsql
SECURITY DEFINER SET search_path = ''
AS $$
DECLARE
  v_cliente INT := public.meu_cliente();
  v_hoje DATE := (now() AT TIME ZONE 'America/Sao_Paulo')::date;
  v_valor NUMERIC(10,2);
BEGIN
  IF v_cliente IS NULL THEN
    RAISE EXCEPTION 'Só contas de cliente podem contratar um plano.';
  END IF;

  SELECT valor_mensal INTO v_valor FROM public.plano WHERE id = p_id_plano;
  IF NOT FOUND THEN
    RAISE EXCEPTION 'Esse plano não existe.';
  END IF;

  IF p_endereco IS NULL OR length(trim(p_endereco)) < 5 THEN
    RAISE EXCEPTION 'Informe o endereço de instalação.';
  END IF;

  IF p_fidelidade IS NOT NULL AND p_fidelidade NOT IN ('12 meses', '24 meses') THEN
    RAISE EXCEPTION 'Fidelidade inválida.';
  END IF;

  -- um cliente só pode ter um contrato ativo por vez
  IF EXISTS (SELECT 1 FROM public.contrato WHERE id_cliente = v_cliente AND status = 'Ativo') THEN
    RAISE EXCEPTION 'Você já tem um plano ativo.';
  END IF;

  INSERT INTO public.contrato (status, fidelidade, data_inicio, endereco_instalacao, id_cliente, id_plano)
  VALUES ('Ativo', p_fidelidade, v_hoje, trim(p_endereco), v_cliente, p_id_plano)
  RETURNING id INTO p_id_contrato;

  -- primeira fatura do contrato
  INSERT INTO public.fatura (data_vencimento, valor, status, id_contrato)
  VALUES (v_hoje + 30, v_valor, 'Pendente', p_id_contrato);
END;
$$;


-- 2. Registrar pagamento
-- Só técnico pode usar. Marca a fatura como paga na data informada.
-- Se não mandar data, usa a de hoje (também no fuso de Brasília).
CREATE OR REPLACE PROCEDURE public.sp_registrar_pagamento(
  p_id_fatura INT,
  p_data_pagamento DATE DEFAULT NULL
)
LANGUAGE plpgsql
SECURITY DEFINER SET search_path = ''
AS $$
DECLARE
  v_hoje DATE := (now() AT TIME ZONE 'America/Sao_Paulo')::date;
  v_data DATE := COALESCE(p_data_pagamento, v_hoje);
  v_status VARCHAR;
BEGIN
  IF NOT public.sou_tecnico() THEN
    RAISE EXCEPTION 'Só técnicos podem registrar pagamentos.';
  END IF;

  -- o FOR UPDATE trava a linha, assim dois técnicos não pagam a mesma fatura ao mesmo tempo
  SELECT status INTO v_status FROM public.fatura WHERE id = p_id_fatura FOR UPDATE;
  IF NOT FOUND THEN
    RAISE EXCEPTION 'Fatura não encontrada.';
  END IF;

  IF v_status = 'Paga' THEN
    RAISE EXCEPTION 'Essa fatura já está paga.';
  END IF;

  IF v_data > v_hoje THEN
    RAISE EXCEPTION 'A data do pagamento não pode ser no futuro.';
  END IF;

  UPDATE public.fatura
  SET status = 'Paga', data_pagamento = v_data
  WHERE id = p_id_fatura;
END;
$$;


-- 3. Quem pode chamar
-- Por padrão qualquer um poderia executar. Tiramos de todo mundo e liberamos só
-- pra quem está logado (o visitante anon não chama nenhuma das duas).
REVOKE ALL ON PROCEDURE public.sp_contratar_plano(INT, VARCHAR, VARCHAR, INT) FROM PUBLIC, anon;
REVOKE ALL ON PROCEDURE public.sp_registrar_pagamento(INT, DATE) FROM PUBLIC, anon;
GRANT EXECUTE ON PROCEDURE public.sp_contratar_plano(INT, VARCHAR, VARCHAR, INT) TO authenticated;
GRANT EXECUTE ON PROCEDURE public.sp_registrar_pagamento(INT, DATE) TO authenticated;
