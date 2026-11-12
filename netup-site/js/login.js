import { supabase } from './supabase.js';

const formEntrar = document.querySelector('#form-entrar');
const formCadastrar = document.querySelector('#form-cadastrar');
const mensagem = document.querySelector('#mensagem');

// Se já estiver logado, vai direto para a área do usuário
const { data } = await supabase.auth.getSession();
if (data.session) {
    window.location.href = 'area.html';
}

// Troca entre as abas "Entrar" e "Criar conta"
document.querySelectorAll('.aba').forEach((botao) => {
    botao.addEventListener('click', () => {
        document.querySelectorAll('.aba').forEach((b) => b.classList.remove('ativa'));
        botao.classList.add('ativa');
        formEntrar.classList.toggle('escondido', botao.dataset.aba !== 'entrar');
        formCadastrar.classList.toggle('escondido', botao.dataset.aba !== 'cadastrar');
        mostrarMensagem('');
    });
});

function mostrarMensagem(texto) {
    mensagem.textContent = texto;
}

// Enquanto espera o banco responder, trava o botão e troca o texto
function carregando(form, ativo, textoOriginal) {
    const botao = form.querySelector('button');
    botao.disabled = ativo;
    botao.textContent = ativo ? 'Aguarde...' : textoOriginal;
}

// Traduz os erros do Supabase para português
function traduzirErro(erro) {
    const msg = erro.message;
    if (msg.includes('Invalid login credentials')) return 'E-mail ou senha incorretos.';
    if (msg.includes('already registered')) return 'Esse e-mail já tem cadastro.';
    if (msg.includes('Password should be')) return 'A senha precisa ter pelo menos 6 caracteres.';
    if (msg.includes('Database error')) return 'Não foi possível cadastrar. Confira o CPF/CNPJ (11 ou 14 números) ou se ele já está cadastrado.';
    return msg;
}

// ENTRAR
formEntrar.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const dados = new FormData(formEntrar);
    carregando(formEntrar, true);

    const { error } = await supabase.auth.signInWithPassword({
        email: dados.get('email'),
        password: dados.get('senha'),
    });

    if (error) {
        mostrarMensagem(traduzirErro(error));
        carregando(formEntrar, false, 'Entrar');
        return;
    }
    window.location.href = 'area.html';
});

// CRIAR CONTA
formCadastrar.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const dados = new FormData(formCadastrar);
    carregando(formCadastrar, true);

    const { error } = await supabase.auth.signUp({
        email: dados.get('email'),
        password: dados.get('senha'),
        options: {
            data: {
                nome: dados.get('nome'),
                cpf_cnpj: dados.get('cpf_cnpj'),
                telefone: dados.get('telefone'),
            },
        },
    });

    if (error) {
        mostrarMensagem(traduzirErro(error));
        carregando(formCadastrar, false, 'Criar conta');
        return;
    }
    window.location.href = 'area.html';
});