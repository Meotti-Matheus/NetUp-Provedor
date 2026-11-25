import { API_URL } from './config.js';

const lista = document.querySelector('#lista-planos');

// protege a página caso venha algum texto com HTML do banco
const esc = (texto) => String(texto).replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);

const dinheiro = (valor) => Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

async function carregarPlanos() {
  try {
    // agora quem vai no banco é o nosso backend em Java, aqui só pedimos pra ele
    const resposta = await fetch(`${API_URL}/api/planos`);
    if (!resposta.ok) throw new Error(`HTTP ${resposta.status}`);
    const planos = await resposta.json();

    if (!planos.length) {
      lista.innerHTML = '<p class="carregando">Nenhum plano disponível no momento.</p>';
      return;
    }

    lista.innerHTML = planos.map((p) => `
      <article class="plano">
        <h3>${esc(p.nome)}</h3>
        <div class="plano-velocidade">
          <div class="barra"><div class="barra-cheia" style="width: ${p.percentualBarra}%"></div></div>
          <span>${p.velocidadeDownload} Mbps download · ${p.velocidadeUpload} Mbps upload</span>
        </div>
        <p class="plano-preco">${dinheiro(p.valorMensal)}<small>/mês</small></p>
        <a href="area.html?plano=${p.id}" class="botao botao-contorno">Assinar</a>
      </article>`).join('');
  } catch (erro) {
    lista.innerHTML = '<p class="carregando">Não foi possível carregar os planos agora. Tente recarregar a página.</p>';
  }
}

carregarPlanos();
