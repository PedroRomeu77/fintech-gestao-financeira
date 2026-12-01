'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useAuth } from './AuthProvider';
import { api } from '../../api';
import { Field, Notice, Loading } from './UI';
import Icon from './Icon';

export default function Login({ cadastro = false }) {
  const { usuario, carregando, entrar, cadastroConcluido, setCadastroConcluido } = useAuth();
  const navegacao = useRouter();
  const [formulario, setFormulario] = useState({
    nome: '',
    cpf: '',
    email: cadastroConcluido?.email || '',
    senha: '',
    confirmarSenha: '',
  });
  const [erro, setErro] = useState('');
  const [salvando, setSalvando] = useState(false);

  useEffect(() => {
    if (!carregando && usuario) navegacao.replace('/');
  }, [carregando, usuario, navegacao]);

  // O conteúdo autenticado só é exibido depois da validação da sessão no Java.
  if (carregando || usuario) return <Loading />;

  function mudar(evento) {
    const { name, value } = evento.target;
    setFormulario({
      ...formulario,
      [name]: name === 'cpf' ? value.replace(/\D/g, '').slice(0, 11) : value,
    });
  }

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    if (cadastro && formulario.senha !== formulario.confirmarSenha) {
      setErro('As senhas não conferem. Digite a mesma senha nos dois campos.');

      return;
    }
    setSalvando(true);
    const email = formulario.email.trim().toLowerCase();
    try {
      if (cadastro) {
        await api('/usuarios', {
          method: 'POST',
          body: {
            nome: formulario.nome.trim(),
            cpf: formulario.cpf,
            email,
            senha: formulario.senha,
          },
        });
        // Cadastro e autenticação são etapas distintas; a senha nunca entra na navegação.
        setCadastroConcluido({ email });
        navegacao.replace('/login');
      } else {
        await entrar({
          email,
          senha: formulario.senha,
        });
        navegacao.replace('/');
      }
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <div className="login-page">
      <section className="login-story">
        <Link className="brand" href="/login">
          <span className="brand-mark">
            <Icon name="wallet" />
          </span>
          fintech.
        </Link>
        <div>
          <span className="eyebrow">MENOS COMPLICAÇÃO, MAIS CONTROLE</span>
          <h1>
            Seu próximo passo
            <br />
            começa com
            <br />
            <em>clareza.</em>
          </h1>
          <p>
            Receitas, despesas e planos.
            <br />
            Tudo no seu lugar, para você seguir em frente.
          </p>
          <div className="story-cards">
            <div>
              <Icon name="up" />
              <span>Organize suas entradas</span>
            </div>
            <div>
              <Icon name="down" />
              <span>Entenda suas despesas</span>
            </div>
            <div>
              <Icon name="check" />
              <span>Cuide do seu futuro</span>
            </div>
          </div>
        </div>
        <small>PROJETO FINTECH EM GRUPO · FIAP</small>
      </section>
      <section className="login-form">
        <div className="login-box">
          <span className="eyebrow">BEM-VINDO À SUA FINTECH</span>
          <h2>{cadastro ? 'Crie sua conta.' : 'Bom ter você aqui.'}</h2>
          <p>
            {cadastro
              ? 'Preencha seus dados. Depois, entre com seu e-mail e senha.'
              : 'Entre para acompanhar o que importa.'}
          </p>
          {!cadastro && cadastroConcluido && (
            <Notice>Conta criada com sucesso. Entre com seu e-mail e senha.</Notice>
          )}
          <Notice error>{erro}</Notice>
          <form onSubmit={enviar} aria-label={cadastro ? 'Cadastro de conta' : 'Login'}>
            <fieldset className="auth-fields" disabled={salvando}>
              {cadastro && (
                <>
                  <Field
                    label="Nome completo"
                    name="nome"
                    autoComplete="name"
                    value={formulario.nome}
                    onChange={mudar}
                    required
                    maxLength={100}
                  />
                  <Field
                    label="CPF"
                    name="cpf"
                    inputMode="numeric"
                    placeholder="11 dígitos, sem pontuação"
                    pattern="[0-9]{11}"
                    maxLength={14}
                    value={formulario.cpf}
                    onChange={mudar}
                    required
                  />
                </>
              )}
              <Field
                label="E-mail"
                type="email"
                name="email"
                autoComplete="username"
                placeholder="voce@exemplo.com"
                value={formulario.email}
                onChange={mudar}
                required
                maxLength={35}
              />
              <Field
                label="Senha"
                type="password"
                name="senha"
                autoComplete={cadastro ? 'new-password' : 'current-password'}
                placeholder={cadastro ? 'Pelo menos 8 caracteres' : 'Sua senha'}
                minLength={cadastro ? 8 : undefined}
                maxLength={100}
                value={formulario.senha}
                onChange={mudar}
                required
              />
              {cadastro && (
                <Field
                  label="Confirme a senha"
                  type="password"
                  name="confirmarSenha"
                  autoComplete="new-password"
                  placeholder="Repita sua senha"
                  minLength={8}
                  maxLength={100}
                  value={formulario.confirmarSenha}
                  onChange={mudar}
                  required
                />
              )}
              <button className="primary full" disabled={salvando}>
                {salvando
                  ? cadastro
                    ? 'Criando conta…'
                    : 'Entrando…'
                  : cadastro
                    ? 'Criar minha conta'
                    : 'Entrar na minha conta'}
                <Icon name="arrow" />
              </button>
            </fieldset>
          </form>
          <p className="login-switch">
            {cadastro ? 'Já tem uma conta?' : 'Ainda não tem conta?'}{' '}
            <Link href={cadastro ? '/login' : '/cadastro'}>
              {cadastro ? 'Entre aqui' : 'Cadastre-se'}
            </Link>
          </p>
        </div>
      </section>
    </div>
  );
}
