'use client';

import { useState } from 'react';
import { api } from '../../api';
import { removerToken } from '../../token';
import { useAuth } from './AuthProvider';
import { PageHeader, Field, Notice, DeleteDialog } from './UI';

export default function Conta() {
  const { usuario, setUsuario } = useAuth();
  const [formulario, setFormulario] = useState({
    ...usuario,
    senha: '',
  });
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');
  const [salvando, setSalvando] = useState(false);
  const [excluir, setExcluir] = useState(false);

  function mudar(evento) {
    setFormulario({
      ...formulario,
      [evento.target.name]: evento.target.value,
    });
  }

  async function salvar(evento) {
    evento.preventDefault();
    setSalvando(true);
    setErro('');
    setSucesso('');
    try {
      const usuarioAtualizado = await api('/usuarios/' + usuario.id, {
        method: 'PUT',
        body: {
          nome: formulario.nome,
          cpf: formulario.cpf,
          email: formulario.email,
          senha: formulario.senha || null,
        },
      });
      setUsuario(usuarioAtualizado);
      setFormulario({
        ...usuarioAtualizado,
        senha: '',
      });
      setSucesso('Seus dados foram atualizados.');
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setSalvando(false);
    }
  }

  async function remover() {
    setSalvando(true);
    setErro('');
    try {
      await api('/usuarios/' + usuario.id, {
        method: 'DELETE',
      });
      removerToken();
      setUsuario(null);
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <>
      <PageHeader title="Minha conta" description="Seus dados e suas preferências de acesso." />
      <section className="panel account-panel">
        <div className="panel-heading">
          <div>
            <h2>Dados pessoais</h2>
            <p>Mantenha suas informações em dia.</p>
          </div>
        </div>
        <form onSubmit={salvar} className="account-form">
          <Notice error>{!excluir && erro}</Notice>
          <Notice>{sucesso}</Notice>
          <Field
            label="Nome completo"
            name="nome"
            required
            maxLength={100}
            value={formulario.nome}
            onChange={mudar}
          />
          <div className="form-grid">
            <Field
              label="CPF"
              name="cpf"
              pattern="[0-9]{11}"
              maxLength={11}
              required
              value={formulario.cpf}
              onChange={mudar}
            />
            <Field
              label="E-mail"
              type="email"
              name="email"
              required
              maxLength={35}
              value={formulario.email}
              onChange={mudar}
            />
          </div>
          <Field
            label="Nova senha (opcional)"
            type="password"
            name="senha"
            autoComplete="new-password"
            minLength={8}
            maxLength={100}
            placeholder="Deixe em branco para manter a atual"
            value={formulario.senha}
            onChange={mudar}
          />
          <div className="form-actions">
            <button className="primary" disabled={salvando}>
              {salvando ? 'Salvando…' : 'Salvar alterações'}
            </button>
          </div>
        </form>
      </section>
      <section className="account-danger">
        <div>
          <h3>Excluir minha conta</h3>
          <p>Remova primeiro seus movimentos, investimentos, dívidas e bancos.</p>
        </div>
        <button
          className="secondary delete"
          onClick={() => {
            setErro('');
            setExcluir(true);
          }}
        >
          Excluir conta
        </button>
      </section>
      {excluir && (
        <DeleteDialog
          name="sua conta"
          busy={salvando}
          error={erro}
          onCancel={() => setExcluir(false)}
          onConfirm={remover}
        />
      )}
    </>
  );
}
