// endereço do nosso backend em Java
// quando a gente testa no pc (live server) ele usa a API rodando local,
// e no site publicado usa a API hospedada que fica no render
const rodandoNoPC = ['localhost', '127.0.0.1'].includes(window.location.hostname);

export const API_URL = rodandoNoPC
  ? 'http://localhost:8080'
  : 'https://netup-api.onrender.com';
