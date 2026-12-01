'use client';

import { useState } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useAuth } from './AuthProvider';
import Icon from './Icon';

const links = [
  ['/', 'Visão geral', 'home'],
  ['/receitas', 'Receitas', 'up'],
  ['/despesas', 'Despesas', 'down'],
  ['/categorias', 'Categorias', 'tag'],
  ['/bancos', 'Bancos', 'wallet'],
  ['/dividas', 'Dívidas externas', 'down'],
  ['/investimentos', 'Investimentos', 'up'],
  ['/conta', 'Minha conta', 'user'],
];

export default function Layout({ children }) {
  const caminhoAtual = usePathname();
  const { usuario, sair } = useAuth();
  const [erro, setErro] = useState('');
  const [saindo, setSaindo] = useState(false);

  async function encerrarAcesso() {
    setErro('');
    setSaindo(true);

    try {
      await sair();
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setSaindo(false);
    }
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link href="/" className="brand">
          <span className="brand-mark">
            <Icon name="wallet" size={23} />
          </span>
          fintech<span className="brand-dot">.</span>
        </Link>
        <div className="workspace-label">FINANÇAS PESSOAIS</div>
        <nav aria-label="Navegação principal">
          {links.map(([destino, label, icon]) => (
            <Link
              key={destino}
              href={destino}
              className={caminhoAtual === destino ? 'active' : ''}
              aria-current={caminhoAtual === destino ? 'page' : undefined}
            >
              <Icon name={icon} />
              {label}
            </Link>
          ))}
        </nav>
        <div className="sidebar-note">
          <span>Um passo de cada vez.</span>
          <p>
            Organize o presente.
            <br />
            Planeje o seu futuro.
          </p>
          <div className="note-line" />
        </div>
        <div className="sidebar-user">
          <span className="avatar">{usuario.nome.charAt(0).toUpperCase()}</span>
          <div>
            <strong>{usuario.nome}</strong>
            <small>Conta pessoal</small>
          </div>
          <button
            type="button"
            title="Sair da conta"
            aria-label="Sair da conta"
            className="icon-button"
            onClick={encerrarAcesso}
            disabled={saindo}
          >
            <Icon name="exit" />
          </button>
        </div>
        {erro && <small role="alert">{erro}</small>}
      </aside>
      <main>
        <header className="topbar">
          <span>Seu dinheiro, com clareza.</span>
          <div className="topbar-actions">
            <span className="status-dot">Conta conectada</span>
            <button
              type="button"
              className="secondary topbar-exit"
              aria-label="Sair da conta"
              onClick={encerrarAcesso}
              disabled={saindo}
            >
              <Icon name="exit" size={18} />
              {saindo ? 'Saindo…' : 'Sair'}
            </button>
          </div>
        </header>
        <div className="page">{children}</div>
        <footer>
          FINTECH EM GRUPO <span>Mais controle. Mais possibilidades.</span>
        </footer>
      </main>
    </div>
  );
}
