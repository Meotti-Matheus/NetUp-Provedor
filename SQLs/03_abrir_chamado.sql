-- 03_abrir_chamado.sql
-- Trigger antes_de_abrir_chamado, que completa o chamado aberto pelo cliente (status,
-- data e técnico com menos chamados), e a regra que deixa o cliente abrir chamado só pra ele.
-- A função aqui já está na versão com a data de Brasília, que foi atualizada pelo 10_constraints_indices.sql.
--
-- Esse script JÁ FOI RODADO no Supabase em novembro de 2026, pelo DBeaver.
-- Ele está aqui só pra ficar registrado no repositório. Não precisa rodar de novo
-- (e algumas partes dariam erro, porque a tabela ou o trigger já existem).

-- 1. Função: prepara o chamado aberto pelo cliente no site
CREATE OR REPLACE FUNCTION public.preparar_chamado()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER SET search_path = ''
AS $$
BEGIN
  -- Chamado inserido pelo DBeaver (administrador): não mexe em nada
  IF auth.uid() IS NULL OR public.sou_tecnico() THEN
    RETURN NEW;
  END IF;

  -- Cliente: o banco decide os campos, não o site
  NEW.id_cliente := public.meu_cliente();
  NEW.status := 'Aberto';
  NEW.data_abertura := (now() AT TIME ZONE 'America/Sao_Paulo')::date;
  NEW.data_fechamento := NULL;

  -- Escolhe o técnico com menos chamados em aberto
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

-- 2. Gatilho: roda a função ANTES de gravar cada chamado novo
CREATE TRIGGER antes_de_abrir_chamado
BEFORE INSERT ON chamado_tecnico
FOR EACH ROW EXECUTE FUNCTION public.preparar_chamado();

-- 3. Permissão: cliente logado pode abrir chamado só em nome dele
CREATE POLICY "cliente abre chamado para si" ON chamado_tecnico
FOR INSERT TO authenticated
WITH CHECK (id_cliente = meu_cliente());
