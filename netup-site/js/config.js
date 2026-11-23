// endereço do nosso backend em Java
// quando a gente testa no pc (live server) ele usa a API rodando local,
// e no site publicado usa a API hospedada (esse endereço a gente troca depois do deploy)
const rodandoNoPC = ['localhost', '127.0.0.1'].includes(window.location.hostname);

export const API_URL = rodandoNoPC
  ? 'http://localhost:8080'
  : 'https://ENDERECO-DA-API-AQUI';
