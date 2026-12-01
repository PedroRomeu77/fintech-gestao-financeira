
import { obterToken, removerToken } from './token.js';

export async function api(caminho, opcoes = {}) {
  const token = caminho === '/auth/login' ? null : obterToken();
  let resposta;
  try {
    resposta = await fetch(`/api${caminho}`, {
      ...opcoes,
      credentials: 'omit',
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...opcoes.headers,
      },
      body: opcoes.body === undefined ? undefined : JSON.stringify(opcoes.body),
    });
  } catch {
    throw new Error(
      'Não foi possível conectar ao servidor. Verifique se o back-end está iniciado.',
    );
  }
  const tipoDeResposta = resposta.headers.get('Content-Type') || '';
  if (!tipoDeResposta.includes('application/json')) {
    throw new Error(
      'O servidor não retornou JSON. Confira se o back-end atualizado está em execução.',
    );
  }
  let dados;
  try {
    dados = await resposta.json();
  } catch {
    throw new Error('O servidor retornou um JSON inválido. Tente novamente.');
  }
  if (!resposta.ok) {
    if (resposta.status === 401 && caminho !== '/auth/login') {
      removerToken();
      if (typeof window !== 'undefined') window.dispatchEvent(new Event('autenticacao-invalida'));
    }
    const erroRequisicao = new Error(
      dados.erros?.join(' • ') || dados.mensagem || 'Não foi possível concluir a operação.',
    );
    erroRequisicao.status = resposta.status;
    throw erroRequisicao;
  }

  return dados;
}

export const moeda = (value) =>
  Number(value || 0).toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  });

export const dataBR = (value) =>
  value
    ? new Intl.DateTimeFormat('pt-BR', {
        timeZone: 'UTC',
      }).format(new Date(`${value}T12:00:00Z`))
    : '—';

export const hoje = () => {
  const dataAtual = new Date();

  return `${dataAtual.getFullYear()}-${String(dataAtual.getMonth() + 1).padStart(2, '0')}-${String(dataAtual.getDate()).padStart(2, '0')}`;
};
