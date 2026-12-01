'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useAuth } from './AuthProvider';
import { Loading } from './UI';

export default function ProtectedRoute({ children }) {
  const { usuario, carregando } = useAuth();
  const navegacao = useRouter();

  useEffect(() => {
    if (!carregando && !usuario) navegacao.replace('/login');
  }, [carregando, usuario, navegacao]);

  if (carregando || !usuario) return <Loading />;

  return children;
}
