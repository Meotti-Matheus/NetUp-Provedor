import { supabase } from './supabase.js';

const formEntrar = document.querySelector('#form-entrar');
const formCadastrar = document.querySelector('#form-cadastrar');
const mensagem = document.querySelector('#mensagem');

// se a pessoa já entrou antes, nem mostra o login, manda direto pra área dela
const { data } = await supabase.auth.getSession();
if (data.session) {
    window.location.href = 'area.html';
}

// troca entre a aba de entrar e a de criar conta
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

// enquanto o banco não responde, deixamos o botão travado pra ninguém clicar duas vezes
function carregando(form, ativo, textoOriginal) {
    const botao = form.querySelector('button');
    botao.disabled = ativo;
    botao.textContent = ativo ? 'Aguarde...' : textoOriginal;
}

// o supabase devolve os erros em inglês, então traduzimos os mais comuns
function traduzirErro(erro) {
    const msg = erro.message;
    if (msg.includes('Invalid login credentials')) return 'E-mail ou senha incorretos.';
    if (msg.includes('already registered')) return 'Esse e-mail já tem cadastro.';
    if (msg.includes('Password should be')) return 'A senha precisa ter pelo menos 6 caracteres.';
    if (msg.includes('Database error')) return 'Não foi possível cadastrar. Confira o CPF/CNPJ (11 ou 14 números) ou se ele já está cadastrado.';
    return msg;
}

// login de quem já tem conta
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

// cadastro novo: o nome, cpf e telefone vão junto e o trigger do banco cria o cliente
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