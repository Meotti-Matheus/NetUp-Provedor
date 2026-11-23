-- 30_area_tecnico.sql
-- Regras do banco pra área do técnico.
--
-- Até aqui o técnico só conseguia VER os chamados (policy de SELECT com o
-- sou_tecnico()). Agora ele precisa mudar o status, então liberamos o UPDATE,
-- mas só nos chamados que estão no nome dele. Se um técnico tentar mexer no
-- chamado de outro, o banco simplesmente não acha a linha e não altera nada.

-- Função de apoio, igual a meu_cliente(), só que devolve o id do técnico logado.
-- Se quem está logado for cliente, devolve null e nenhuma linha passa na regra.
CREATE OR REPLACE FUNCTION public.meu_tecnico()
RETURNS INT
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$
  SELECT id_tecnico FROM public.perfil WHERE id = auth.uid()
$$;

-- USING diz quais linhas ele pode escolher pra alterar (as dele).
-- WITH CHECK confere a linha depois da alteração, assim ele também não consegue
-- passar o chamado pro nome de outro técnico.
DROP POLICY IF EXISTS "tecnico atualiza os proprios chamados" ON chamado_tecnico;
CREATE POLICY "tecnico atualiza os proprios chamados" ON chamado_tecnico
FOR UPDATE TO authenticated
USING (id_tecnico = public.meu_tecnico())
WITH CHECK (id_tecnico = public.meu_tecnico());
