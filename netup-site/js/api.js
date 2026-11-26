import { supabase } from './supabase.js';
import { API_URL } from './config.js';

// chama a nossa API em java já mandando o token de quem está logado
// se der erro, a API devolve uma mensagem e a gente repassa ela pra quem chamou
export async function chamarApi(caminho, opcoes = {}) {
    const { data } = await supabase.auth.getSession();
    const token = data.session?.access_token;

    const cabecalhos = { 'Content-Type': 'application/json' };
    if (token) {
        cabecalhos.Authorization = `Bearer ${token}`;
    }

    const resposta = await fetch(`${API_URL}${caminho}`, { ...opcoes, headers: cabecalhos });

    // 204 quer dizer que deu certo mas não tem nada pra mostrar (ex.: cliente sem contrato)
    if (resposta.status === 204) {
        return null;
    }

    const corpo = await resposta.json().catch(() => null);

    if (!resposta.ok) {
        throw new Error(corpo?.mensagem || 'Não foi possível falar com o servidor.');
    }
    return corpo;
}
