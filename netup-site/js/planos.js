import { supabase } from './supabase.js';

const lista = document.querySelector('#lista-planos');

// Evita que um texto vindo do banco vire código HTML na página
const esc = (texto) => String(texto).replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);

// Busca os planos no banco, do mais barato para o mais caro
const { data: planos, error } = await supabase
    .from('plano')
    .select('nome, velocidade_download, velocidade_upload, valor_mensal')
    .order('valor_mensal');

if (error || !planos.length) {
    lista.innerHTML = '<p class="carregando">Não foi possível carregar os planos agora. Tente recarregar a página.</p>';
} else {
    // O plano mais rápido vira o 100% da barra
    const maisRapido = Math.max(...planos.map((p) => p.velocidade_download));

    lista.innerHTML = planos.map((p) => {
        const preco = Number(p.valor_mensal).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
        const largura = (p.velocidade_download / maisRapido) * 100;
        return `
      <article class="plano">
        <h3>${esc(p.nome)}</h3>
        <div class="plano-velocidade">
          <div class="barra"><div class="barra-cheia" style="width: ${largura}%"></div></div>
          <span>${p.velocidade_download} Mbps download · ${p.velocidade_upload} Mbps upload</span>
        </div>
        <p class="plano-preco">${preco}<small>/mês</small></p>
        <a href="login.html" class="botao botao-contorno">Assinar</a>
      </article>`;
    }).join('');
}