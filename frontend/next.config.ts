import type { NextConfig } from 'next';

const configuracaoNext: NextConfig = {
  reactStrictMode: true,
  poweredByHeader: false,

  // Assets legíveis para estudo, seguindo a preferência do projeto.
  webpack(configuracao, { dev: desenvolvimento }) {
    if (!desenvolvimento) configuracao.optimization.minimize = false;
    return configuracao;
  },
};

export default configuracaoNext;


