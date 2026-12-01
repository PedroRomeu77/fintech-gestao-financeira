'use client';

import { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../../api';
import { obterToken, guardarToken, removerToken } from '../../token';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [cadastroConcluido, setCadastroConcluido] = useState(null);
  useEffect(() => {
    if (obterToken())
      api('/auth/sessao')
        .then(setUsuario)
        .catch(() => setUsuario(null))
        .finally(() => setCarregando(false));
    else setCarregando(false);
    const limparAutenticacao = () => setUsuario(null);
    window.addEventListener('autenticacao-invalida', limparAutenticacao);

    return () => window.removeEventListener('autenticacao-invalida', limparAutenticacao);
  }, []);

  async function entrar(dados) {
    const autenticacao = await api('/auth/login', { method: 'POST', body: dados });
    guardarToken(autenticacao.token);
    setUsuario(autenticacao.usuario);
    setCadastroConcluido(null);
  }

  async function sair() {
    try {
      await api('/auth/logout', { method: 'POST' });
    } finally {
      removerToken();
      setUsuario(null);
    }
  }

  return (
    <AuthContext.Provider
      value={{
        usuario,
        setUsuario,
        carregando,
        entrar,
        sair,
        cadastroConcluido,
        setCadastroConcluido,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
