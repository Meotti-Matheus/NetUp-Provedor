import { supabase } from './supabase.js';

const $ = (seletor) => document.querySelector(seletor);

// ---------- Funções de apoio ----------

// Evita que um texto vindo do banco vire código HTML na página
const esc = (texto) => String(texto ?? '').replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);

// '2026-11-15' -> '15/11/2026'
const data = (iso) => (iso ? iso.split('-').reverse().join('/') : '—');

// 99.9 -> 'R$ 99,90'
const dinheiro = (valor) => Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

// Data de hoje no formato do banco (AAAA-MM-DD)
const hoje = new Date().toLocaleDateString('sv-SE');

// Etiqueta colorida de situação
const etiqueta = (texto, tipo) => `<span class="etiqueta etiqueta-${tipo}">${esc(texto)}</span>`;

// ---------- Área do cliente ----------

async function carregarPlano() {
    const { data: contratos, error } = await supabase
        .from('contrato')
        .select('status, data_inicio, fidelidade, endereco_instalacao, plano(nome, velocidade_download, velocidade_upload, valor_mensal)')
        .order('data_inicio', { ascending: false });

    const caixa = $('#meu-plano');

    if (error) {
        caixa.innerHTML = '<p class="vazio">Não foi possível carregar seu plano.</p>';
        return;
    }

    // Mostra o contrato ativo; se não houver, o mais recente
    const contrato = contratos.find((c) => c.status === 'Ativo') || contratos[0];

    if (!contrato) {
        caixa.innerHTML = `
      <p class="vazio">Você ainda não tem um plano contratado.</p>
      <a href="index.html#planos" class="link">Ver planos</a>`;
        return;
    }

    const p = contrato.plano;
    caixa.innerHTML = `
    <p class="plano-nome">${esc(p.nome)}</p>
    <p class="plano-valor">${dinheiro(p.valor_mensal)}<small>/mês</small></p>
    <dl class="dados">
      <dt>Velocidade</dt><dd>${p.velocidade_download} Mbps download · ${p.velocidade_upload} Mbps upload</dd>
      <dt>Situação</dt><dd>${etiqueta(contrato.status, contrato.status === 'Ativo' ? 'ok' : 'neutra')}</dd>
      <dt>Cliente desde</dt><dd>${data(contrato.data_inicio)}</dd>
      <dt>Fidelidade</dt><dd>${esc(contrato.fidelidade || 'Sem fidelidade')}</dd>
      <dt>Endereço</dt><dd>${esc(contrato.endereco_instalacao)}</dd>
    </dl>`;
}

async function carregarFaturas() {
    const { data: faturas, error } = await supabase
        .from('fatura')
        .select('id, data_vencimento, data_pagamento, valor, status')
        .order('data_vencimento', { ascending: false });

    const caixa = $('#minhas-faturas');

    if (error) {
        caixa.innerHTML = '<p class="vazio">Não foi possível carregar suas faturas.</p>';
        return;
    }
    if (!faturas.length) {
        caixa.innerHTML = '<p class="vazio">Nenhuma fatura por enquanto.</p>';
        return;
    }

    const linhas = faturas.map((f) => {
        // "Atrasada" não fica no banco: é pendente com vencimento antes de hoje
        let situacao = etiqueta('Paga', 'ok');
        if (f.status === 'Pendente') {
            situacao = f.data_vencimento < hoje ? etiqueta('Atrasada', 'erro') : etiqueta('Pendente', 'aviso');
        }
        return `
      <tr>
        <td>#${f.id}</td>
        <td>${data(f.data_vencimento)}</td>
        <td class="numero">${dinheiro(f.valor)}</td>
        <td>${situacao}</td>
        <td>${data(f.data_pagamento)}</td>
      </tr>`;
    }).join('');

    caixa.innerHTML = `
    <div class="tabela-rolagem">
      <table class="tabela">
        <thead><tr><th>Fatura</th><th>Vencimento</th><th class="numero">Valor</th><th>Situação</th><th>Pago em</th></tr></thead>
        <tbody>${linhas}</tbody>
      </table>
    </div>`;
}

async function carregarChamados() {
    const { data: chamados, error } = await supabase
        .from('chamado_tecnico')
        .select('id, tipo_problema, descricao, status, data_abertura, data_fechamento, tecnico(nome)')
        .order('id', { ascending: false });

    const caixa = $('#meus-chamados');

    if (error) {
        caixa.innerHTML = '<p class="vazio">Não foi possível carregar seus chamados.</p>';
        return;
    }
    if (!chamados.length) {
        caixa.innerHTML = '<p class="vazio">Nenhum chamado aberto. Se algo não estiver funcionando, use o botão "Abrir chamado".</p>';
        return;
    }

    const TIPO = { 'Aberto': 'aviso', 'Em Andamento': 'info', 'Fechado': 'ok' };

    caixa.innerHTML = `<ul class="lista-chamados">${chamados.map((c) => `
    <li>
      <div class="chamado-linha">
        <strong>#${c.id} · ${esc(c.tipo_problema)}</strong>
        ${etiqueta(c.status, TIPO[c.status] || 'neutra')}
      </div>
      <p>${esc(c.descricao)}</p>
      <small>Aberto em ${data(c.data_abertura)} · Técnico: ${esc(c.tecnico?.nome)}${c.data_fechamento ? ` · Fechado em ${data(c.data_fechamento)}` : ''}</small>
    </li>`).join('')}</ul>`;
}

// Formulário "Abrir chamado"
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

        // Só manda o problema. Cliente, técnico, status e data o BANCO decide (trigger)
        const { error } = await supabase.from('chamado_tecnico').insert({
            tipo_problema: dados.get('tipo_problema'),
            descricao: dados.get('descricao'),
        });

        botao.disabled = false;
        botao.textContent = 'Enviar chamado';

        if (error) {
            mensagem.textContent = 'Não foi possível abrir o chamado. Tente de novo.';
            return;
        }
        form.reset();
        mostrar(false);
        carregarChamados();
    });
}

async function carregarCliente(perfil) {
    const { data: cliente } = await supabase.from('cliente').select('nome').eq('id', perfil.id_cliente).single();
    $('#tipo-conta').textContent = 'Área do cliente';
    $('#saudacao').textContent = `Olá, ${cliente.nome}!`;
    $('#painel-cliente').classList.remove('escondido');

    prepararFormularioChamado();
    carregarPlano();
    carregarChamados();
    carregarFaturas();
}

// ---------- Área do técnico (próximo passo) ----------

async function carregarTecnico(perfil) {
    const { data: tecnico } = await supabase.from('tecnico').select('nome').eq('id', perfil.id_tecnico).single();
    $('#tipo-conta').textContent = 'Área do técnico';
    $('#saudacao').textContent = `Olá, ${tecnico.nome}!`;
    $('#painel-tecnico').classList.remove('escondido');
}

// ---------- Início ----------

async function iniciar() {
    // Busca o perfil de quem está logado (o RLS só deixa ver o próprio)
    const { data: perfil, error } = await supabase
        .from('perfil')
        .select('tipo, id_cliente, id_tecnico')
        .single();

    if (error) {
        $('#saudacao').textContent = 'Conta sem perfil. Fale com o suporte.';
        return;
    }

    if (perfil.tipo === 'cliente') {
        carregarCliente(perfil);
    } else {
        carregarTecnico(perfil);
    }
}

// Tem alguém logado? Se não, volta para o login
const { data: sessao } = await supabase.auth.getSession();
if (sessao.session) {
    iniciar();
} else {
    window.location.href = 'login.html';
}

// Botão sair
$('#sair').addEventListener('click', async () => {
    await supabase.auth.signOut();
    window.location.href = 'index.html';
});