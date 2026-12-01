'use client';

import { useEffect, useState } from 'react';
import { api } from '../../api';
import Icon from './Icon';
import { PageHeader, Field, Notice, Empty, Loading, Modal, DeleteDialog } from './UI';

const tipos = {
  RECEITA: 'Receita',
  DESPESA: 'Despesa',
  INVESTIMENTO: 'Investimento',
};

export default function Categorias() {
  const [registros, setRegistros] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');
  const [formulario, setFormulario] = useState(null);
  const [excluir, setExcluir] = useState(null);
  const [salvando, setSalvando] = useState(false);
  const [erroFormulario, setErroFormulario] = useState('');

  async function carregar() {
    setErro('');
    try {
      setRegistros(await api('/categorias'));
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  function abrir(item) {
    setSucesso('');
    setErroFormulario('');
    setFormulario(
      item
        ? {
            ...item,
            tipo: tipos[item.tipo?.trim().toUpperCase()]
              ? item.tipo.trim().toUpperCase()
              : item.tipo || 'RECEITA',
          }
        : {
            nome: '',
            tipo: 'RECEITA',
          },
    );
  }

  async function salvar(evento) {
    evento.preventDefault();
    setSalvando(true);
    setErroFormulario('');
    try {
      await api(`/categorias${formulario.id ? '/' + formulario.id : ''}`, {
        method: formulario.id ? 'PUT' : 'POST',
        body: {
          nome: formulario.nome,
          tipo: formulario.tipo,
        },
      });
      setFormulario(null);
      setSucesso('Categoria salva com sucesso.');
      await carregar();
    } catch (erroRequisicao) {
      setErroFormulario(erroRequisicao.message);
    } finally {
      setSalvando(false);
    }
  }

  async function remover() {
    setSalvando(true);
    setErroFormulario('');
    try {
      await api('/categorias/' + excluir.id, {
        method: 'DELETE',
      });
      setExcluir(null);
      setSucesso('Categoria excluída.');
      await carregar();
    } catch (erroRequisicao) {
      setErroFormulario(erroRequisicao.message);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <>
      <PageHeader
        eyebrow="ORGANIZAÇÃO"
        title="Categorias"
        description="Categorias compartilhadas, conforme o modelo original do projeto."
      >
        <button className="primary" onClick={() => abrir()}>
          <Icon name="plus" />
          Nova categoria
        </button>
      </PageHeader>
      <Notice error>{erro}</Notice>
      <Notice>{sucesso}</Notice>
      <section className="panel">
        <div className="panel-heading">
          <div>
            <h2>Categorias do sistema</h2>
            <p>A edição de uma categoria é refletida para todos os usuários.</p>
          </div>
          <span className="pill">{registros.length} categorias</span>
        </div>
        {carregando ? (
          <Loading />
        ) : !registros.length ? (
          <Empty>Crie uma categoria para começar a registrar suas finanças.</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Nome</th>
                  <th>Tipo</th>
                  <th className="actions-col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {registros.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <strong>{item.nome}</strong>
                    </td>
                    <td>
                      <span className={`badge ${(item.tipo || '').trim().toLowerCase()}`}>
                        {tipos[item.tipo?.trim().toUpperCase()] || item.tipo || 'Sem tipo'}
                      </span>
                    </td>
                    <td>
                      <div className="row-actions">
                        <button
                          className="icon-button"
                          title={`Editar ${item.nome}`}
                          aria-label={`Editar ${item.nome}`}
                          onClick={() => abrir(item)}
                        >
                          <Icon name="edit" size={18} />
                        </button>
                        <button
                          className="icon-button delete"
                          title={`Excluir ${item.nome}`}
                          aria-label={`Excluir ${item.nome}`}
                          onClick={() => {
                            setErroFormulario('');
                            setExcluir(item);
                          }}
                        >
                          <Icon name="trash" size={18} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
      {formulario && (
        <Modal
          title={formulario.id ? 'Editar categoria' : 'Nova categoria'}
          onClose={() => !salvando && setFormulario(null)}
        >
          <form onSubmit={salvar}>
            <Notice error>{erroFormulario}</Notice>
            <Field
              label="Nome"
              autoFocus
              required
              maxLength={10}
              value={formulario.nome}
              onChange={(evento) =>
                setFormulario({
                  ...formulario,
                  nome: evento.target.value,
                })
              }
            />
            <Field label="Tipo">
              <select
                value={formulario.tipo}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    tipo: evento.target.value,
                  })
                }
              >
                {!tipos[formulario.tipo] && (
                  <option value={formulario.tipo}>{formulario.tipo}</option>
                )}
                {Object.entries(tipos).map(([v, n]) => (
                  <option value={v} key={v}>
                    {n}
                  </option>
                ))}
              </select>
            </Field>
            <p className="hint">
              Categorias em uso podem ser renomeadas. Para alterar o tipo ou excluir, remova os
              vínculos primeiro.
            </p>
            <div className="form-actions">
              <button
                type="button"
                className="secondary"
                disabled={salvando}
                onClick={() => setFormulario(null)}
              >
                Cancelar
              </button>
              <button className="primary" disabled={salvando}>
                {salvando ? 'Salvando…' : 'Salvar categoria'}
              </button>
            </div>
          </form>
        </Modal>
      )}
      {excluir && (
        <DeleteDialog
          name={excluir.nome}
          busy={salvando}
          error={erroFormulario}
          onCancel={() => setExcluir(null)}
          onConfirm={remover}
        />
      )}
    </>
  );
}
