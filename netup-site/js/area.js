import { supabase } from './supabase.js';

const tipoConta = document.querySelector('#tipo-conta');
const saudacao = document.querySelector('#saudacao');

async function carregarArea() {
    // Busca o perfil de quem está logado (o RLS só deixa ver o próprio)
    const { data: perfil, error } = await supabase
        .from('perfil')
        .select('tipo, id_cliente, id_tecnico')
        .single();

    if (error) {
        saudacao.textContent = 'Conta sem perfil. Fale com o suporte.';
        return;
    }

    if (perfil.tipo === 'cliente') {
        const { data: cliente } = await supabase.from('cliente').select('nome').eq('id', perfil.id_cliente).single();
        tipoConta.textContent = 'Área do cliente';
        saudacao.textContent = `Olá, ${cliente.nome}!`;
    } else {
        const { data: tecnico } = await supabase.from('tecnico').select('nome').eq('id', perfil.id_tecnico).single();
        tipoConta.textContent = 'Área do técnico';
        saudacao.textContent = `Olá, ${tecnico.nome}!`;
    }
}

// Tem alguém logado? Se não, volta para o login
const { data } = await supabase.auth.getSession();
if (data.session) {
    carregarArea();
} else {
    window.location.href = 'login.html';
}

// Botão sair
document.querySelector('#sair').addEventListener('click', async () => {
    await supabase.auth.signOut();
    window.location.href = 'index.html';
});