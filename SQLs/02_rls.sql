-- 02_rls.sql
-- Liga o RLS (segurança por linha) nas tabelas e cria as regras de quem pode ver o quê:
-- visitante vê os planos, cliente vê só os dados dele, técnico vê tudo.
--
-- Esse script JÁ FOI RODADO no Supabase em novembro de 2026, pelo DBeaver.
-- Ele está aqui só pra ficar registrado no repositório. Não precisa rodar de novo
-- (e algumas partes dariam erro, porque a tabela ou o trigger já existem).

-- 1. Funções de apoio: "quem está logado?"
CREATE OR REPLACE FUNCTION public.meu_cliente()
RETURNS INT
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$
  SELECT id_cliente FROM public.perfil WHERE id = auth.uid()
$$;

CREATE OR REPLACE FUNCTION public.sou_tecnico()
RETURNS BOOLEAN
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$
  SELECT EXISTS (SELECT 1 FROM public.perfil WHERE id = auth.uid() AND tipo = 'tecnico')
$$;

-- 2. Tranca todas as tabelas
ALTER TABLE cliente ENABLE ROW LEVEL SECURITY;
ALTER TABLE endereco_cliente ENABLE ROW LEVEL SECURITY;
ALTER TABLE provedor ENABLE ROW LEVEL SECURITY;
ALTER TABLE endereco_provedor ENABLE ROW LEVEL SECURITY;
ALTER TABLE plano ENABLE ROW LEVEL SECURITY;
ALTER TABLE contrato ENABLE ROW LEVEL SECURITY;
ALTER TABLE fatura ENABLE ROW LEVEL SECURITY;
ALTER TABLE tecnico ENABLE ROW LEVEL SECURITY;
ALTER TABLE chamado_tecnico ENABLE ROW LEVEL SECURITY;

-- 3. Dados públicos (qualquer visitante pode ver)
CREATE POLICY "todos veem os planos" ON plano
FOR SELECT TO anon, authenticated USING (true);

CREATE POLICY "todos veem os provedores" ON provedor
FOR SELECT TO anon, authenticated USING (true);

CREATE POLICY "todos veem enderecos dos provedores" ON endereco_provedor
FOR SELECT TO anon, authenticated USING (true);

-- 4. Dados de quem está logado
CREATE POLICY "logados veem os tecnicos" ON tecnico
FOR SELECT TO authenticated USING (true);

CREATE POLICY "cliente ve o proprio cadastro" ON cliente
FOR SELECT TO authenticated USING (id = meu_cliente() OR sou_tecnico());

CREATE POLICY "cliente ve os proprios enderecos" ON endereco_cliente
FOR SELECT TO authenticated USING (id_cliente = meu_cliente() OR sou_tecnico());

CREATE POLICY "cliente ve os proprios contratos" ON contrato
FOR SELECT TO authenticated USING (id_cliente = meu_cliente() OR sou_tecnico());

CREATE POLICY "cliente ve as proprias faturas" ON fatura
FOR SELECT TO authenticated USING (
  sou_tecnico() OR id_contrato IN (SELECT id FROM contrato WHERE id_cliente = meu_cliente())
);

CREATE POLICY "cliente ve os proprios chamados" ON chamado_tecnico
FOR SELECT TO authenticated USING (id_cliente = meu_cliente() OR sou_tecnico());
