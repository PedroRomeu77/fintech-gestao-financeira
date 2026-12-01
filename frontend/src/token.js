let tokenAtual = null;
const chaveToken = 'fintech-token';

export function obterToken() {
  if (!tokenAtual && typeof window !== 'undefined') {
    tokenAtual = window.sessionStorage.getItem(chaveToken);
  }
  return tokenAtual;
}

export function guardarToken(token) {
  tokenAtual = token;
  if (typeof window !== 'undefined') window.sessionStorage.setItem(chaveToken, token);
}

export function removerToken() {
  tokenAtual = null;
  if (typeof window !== 'undefined') window.sessionStorage.removeItem(chaveToken);
}
