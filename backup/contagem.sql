-- contagem.sql
-- Conta as linhas de cada tabela. O backup.ps1 roda no Supabase e o
-- restore_teste.ps1 roda no banco restaurado, aí dá pra comparar os dois.
SELECT 'cliente', count(*) FROM public.cliente
UNION ALL SELECT 'endereco_cliente', count(*) FROM public.endereco_cliente
UNION ALL SELECT 'provedor', count(*) FROM public.provedor
UNION ALL SELECT 'endereco_provedor', count(*) FROM public.endereco_provedor
UNION ALL SELECT 'plano', count(*) FROM public.plano
UNION ALL SELECT 'contrato', count(*) FROM public.contrato
UNION ALL SELECT 'fatura', count(*) FROM public.fatura
UNION ALL SELECT 'tecnico', count(*) FROM public.tecnico
UNION ALL SELECT 'chamado_tecnico', count(*) FROM public.chamado_tecnico
UNION ALL SELECT 'perfil', count(*) FROM public.perfil
ORDER BY 1;
