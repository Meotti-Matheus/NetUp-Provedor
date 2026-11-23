import { supabase } from './supabase.js';
import { chamarApi } from './api.js';

const $ = (seletor) => document.querySelector(seletor);

// funções pequenas que usamos em várias partes da página

// protege a página caso venha algum texto com HTML do banco
const esc = (texto) => String(texto ?? '').replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);

// a API manda a data como 2026-11-15, aqui vira 15/11/2026
const data = (iso) => (iso ? iso.split('-').reverse().join('/') : '—');

// transforma o número em dinheiro, tipo 99.9 vira R$ 99,90
const dinheiro = (valor) => Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

// monta aquela etiqueta colorida de situação (paga, pendente...)
const etiqueta = (texto, tipo) => `<span class="etiqueta etiqueta-${tipo}">${esc(texto)}</span>`;

// qual cor de etiqueta usar pra cada situação
const COR_FATURA = { 'Paga': 'ok', 'Pendente': 'aviso', 'Atrasada': 'erro' };
const COR_CHAMADO = { 'Aberto': 'aviso', 'Em Andamento': 'info', 'Fechado': 'ok' };

// parte da área do cliente, agora tudo vem da API em java

async function carregarPlano() {
    const caixa = $('#meu-plano');

    try {
        const contrato = await chamarApi('/api/cliente/contrato');

        if (!contrato) {
            caixa.innerHTML = `
                <p class="vazio">Você ainda não tem um plano contratado.</p>
                <a href="index.html#planos" class="link">Ver planos</a>`;
            return;
        }

        caixa.innerHTML = `
            <p class="plano-nome">${esc(contrato.plano)}</p>
            <p class="plano-valor">${dinheiro(contrato.valorMensal)}<small>/mês</small></p>
            <dl class="dados">
                <dt>Velocidade</dt><dd>${contrato.velocidadeDownload} Mbps download · ${contrato.velocidadeUpload} Mbps upload</dd>
                <dt>Situação</dt><dd>${etiqueta(contrato.status, contrato.status === 'Ativo' ? 'ok' : 'neutra')}</dd>
                <dt>Cliente desde</dt><dd>${data(contrato.dataInicio)}</dd>
                <dt>Fidelidade</dt><dd>${esc(contrato.fidelidade || 'Sem fidelidade')}</dd>
                <dt>Endereço</dt><dd>${esc(contrato.enderecoInstalacao)}</dd>
            </dl>`;
    } catch (erro) {
        caixa.innerHTML = `<p class="vazio">${esc(erro.message)}</p>`;
    }
}

async function carregarFaturas() {
    const caixa = $('#minhas-faturas');

    try {
        const faturas = await chamarApi('/api/cliente/faturas');

        if (!faturas.length) {
            caixa.innerHTML = '<p class="vazio">Nenhuma fatura por enquanto.</p>';
            return;
        }

        // a situação (paga, pendente ou atrasada) já vem calculada pelo java
        const linhas = faturas.map((f) => `
            <tr>
                <td>#${f.id}</td>
                <td>${data(f.dataVencimento)}</td>
                <td class="numero">${dinheiro(f.valor)}</td>
                <td>${etiqueta(f.situacao, COR_FATURA[f.situacao] || 'neutra')}</td>
                <td>${data(f.dataPagamento)}</td>
            </tr>`).join('');

        caixa.innerHTML = `
            <div class="tabela-rolagem">
                <table class="tabela">
                    <thead><tr><th>Fatura</th><th>Vencimento</th><th class="numero">Valor</th><th>Situação</th><th>Pago em</th></tr></thead>
                    <tbody>${linhas}</tbody>
                </table>
            </div>`;
    } catch (erro) {
        caixa.innerHTML = `<p class="vazio">${esc(erro.message)}</p>`;
    }
}

async function carregarChamados() {
    const caixa = $('#meus-chamados');

    try {
        const chamados = await chamarApi('/api/cliente/chamados');

        if (!chamados.length) {
            caixa.innerHTML = '<p class="vazio">Nenhum chamado aberto. Se algo não estiver funcionando, use o botão "Abrir chamado".</p>';
            return;
        }

        caixa.innerHTML = `<ul class="lista-chamados">${chamados.map((c) => `
            <li>
                <div class="chamado-linha">
                    <strong>#${c.id} · ${esc(c.tipoProblema)}</strong>
                    ${etiqueta(c.status, COR_CHAMADO[c.status] || 'neutra')}
                </div>
                <p>${esc(c.descricao)}</p>
                <small>Aberto em ${data(c.dataAbertura)} · Técnico: ${esc(c.tecnico)}${c.dataFechamento ? ` · Fechado em ${data(c.dataFechamento)}` : ''}</small>
            </li>`).join('')}</ul>`;
    } catch (erro) {
        caixa.innerHTML = `<p class="vazio">${esc(erro.message)}</p>`;
    }
}

// formulário de abrir chamado
function prepararFormularioChamado() {
    const form = $('#form-chamado');
    const mensagem = $('#mensagem-chamado');

    const mostrar = (visivel) => {
        form.classList.toggle('escondido', !visivel);
        $('#botao-novo-chamado').classList.toggle('escondido', visivel);
        mensagem.textContent = '';
        if (visivel) form.querySelector('select').focus();
    };

    $('#botao-novo-chamado').addEventListener('click', () => mostrar(true));
    $('#cancelar-chamado').addEventListener('click', () => { form.reset(); mostrar(false); });

    form.addEventListener('submit', async (evento) => {
        evento.preventDefault();
        const dados = new FormData(form);
        const botao = form.querySelector('button[type=submit]');
        botao.disabled = true;
        botao.textContent = 'Enviando...';

        try {
            // mandamos só o problema, o resto (cliente, técnico, status e data) quem decide é o servidor e o banco
            await chamarApi('/api/cliente/chamados', {
                method: 'POST',
                body: JSON.stringify({
                    tipoProblema: dados.get('tipo_problema'),
                    descricao: dados.get('descricao'),
                }),
            });
            form.reset();
            mostrar(false);
            carregarChamados();
        } catch (erro) {
            mensagem.textContent = erro.message;
        } finally {
            botao.disabled = false;
            botao.textContent = 'Enviar chamado';
        }
    });
}

function mostrarCliente(usuario) {
    $('#tipo-conta').textContent = 'Área do cliente';
    $('#saudacao').textContent = `Olá, ${usuario.nome}!`;
    $('#painel-cliente').classList.remove('escondido');

    prepararFormularioChamado();
    carregarPlano();
    carregarChamados();
    carregarFaturas();
}

// parte do técnico, ainda vamos fazer o painel dele
function mostrarTecnico(usuario) {
    $('#tipo-conta').textContent = 'Área do técnico';
    $('#saudacao').textContent = `Olá, ${usuario.nome}!`;
    $('#painel-tecnico').classList.remove('escondido');
}

// começo de tudo quando a página abre
async function iniciar() {
    try {
        // a API olha o token e diz se a conta é de cliente ou de técnico
        const usuario = await chamarApi('/api/me');

        if (usuario.tipo === 'cliente') {
            mostrarCliente(usuario);
        } else if (usuario.tipo === 'tecnico') {
            mostrarTecnico(usuario);
        } else {
            // se a API respondeu algo que a gente não conhece, melhor não mostrar nada
            throw new Error('Não foi possível identificar o tipo da sua conta.');
        }
    } catch (erro) {
        $('#tipo-conta').textContent = '';
        $('#saudacao').textContent = erro.message;
    }
}

// se não tiver ninguém logado volta pro login
const { data: sessao } = await supabase.auth.getSession();
if (sessao.session) {
    iniciar();
} else {
    window.location.href = 'login.html';
}

// botão de sair
$('#sair').addEventListener('click', async () => {
    await supabase.auth.signOut();
    window.location.href = 'index.html';
});
