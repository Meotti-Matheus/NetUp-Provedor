-- 01_perfil_cadastro.sql
-- Tabela perfil (liga a conta do Supabase Auth a um cliente ou técnico) e o trigger
-- ao_criar_usuario, que cria o cliente sozinho quando alguém se cadastra no site.
--
-- Esse script JÁ FOI RODADO no Supabase em novembro de 2026, pelo DBeaver.
-- Ele está aqui só pra ficar registrado no repositório. Não precisa rodar de novo
-- (e algumas partes dariam erro, porque a tabela ou o trigger já existem).

-- 1. Tabela perfil
CREATE TABLE perfil (
  id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('cliente', 'tecnico')),
  id_cliente INT UNIQUE REFERENCES cliente(id),
  id_tecnico INT UNIQUE REFERENCES tecnico(id),
  CHECK (
    (tipo = 'cliente' AND id_cliente IS NOT NULL AND id_tecnico IS NULL) OR
    (tipo = 'tecnico' AND id_tecnico IS NOT NULL AND id_cliente IS NULL)
  )
);

-- 2. Função que cria o cliente quando alguém se cadastra
CREATE OR REPLACE FUNCTION public.criar_cliente_no_cadastro()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER SET search_path = ''
AS $$
DECLARE
  dados JSONB := NEW.raw_user_meta_data;
  documento TEXT := regexp_replace(COALESCE(dados ->> 'cpf_cnpj', ''), '\D', '', 'g');
  novo_id INT;
BEGIN
  IF dados ->> 'nome' IS NULL THEN
    RETURN NEW;
  END IF;

  IF length(documento) NOT IN (11, 14) THEN
    RAISE EXCEPTION 'CPF ou CNPJ inválido';
  END IF;

  INSERT INTO public.cliente (nome, cpf_cnpj, telefone, email)
  VALUES (dados ->> 'nome', documento, dados ->> 'telefone', NEW.email)
  RETURNING id INTO novo_id;

  INSERT INTO public.perfil (id, tipo, id_cliente)
  VALUES (NEW.id, 'cliente', novo_id);

  RETURN NEW;
END;
$$;

-- 3. Gatilho: roda a função depois de cada novo usuário
CREATE TRIGGER ao_criar_usuario
AFTER INSERT ON auth.users
FOR EACH ROW EXECUTE FUNCTION public.criar_cliente_no_cadastro();

-- 4. Segurança da tabela perfil
ALTER TABLE perfil ENABLE ROW LEVEL SECURITY;

CREATE POLICY "usuario ve o proprio perfil"
ON perfil FOR SELECT
TO authenticated
USING (id = auth.uid());
