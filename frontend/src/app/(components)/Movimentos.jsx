'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { api, moeda, dataBR, hoje } from '../../api';
import Icon from './Icon';
import { PageHeader, Field, Notice, Empty, Loading, Modal, DeleteDialog } from './UI';
// Receitas e despesas compartilham a interface e especializam campos por props.

export default function Movimentos({ tipo }) {
  const receita = tipo === 'receitas';
  const singular = receita ? 'receita' : 'despesa';
  const [registros, setRegistros] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [dividas, setDividas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');
  const [formulario, setFormulario] = useState(null);
  const [excluir, setExcluir] = useState(null);
  const [salvando, setSalvando] = useState(false);
  const [erroFormulario, setErroFormulario] = useState('');
  const [busca, setBusca] = useState('');

  async function carregar() {
    setErro('');
    try {
      const [movimentosRecebidos, categoriasRecebidas, dividasRecebidas] = await Promise.all([
        api('/' + tipo),
        api('/categorias'),
        receita ? Promise.resolve([]) : api('/dividas'),
      ]);
      setDividas(dividasRecebidas);
      setRegistros(movimentosRecebidos);
      setCategorias(
        categoriasRecebidas.filter((categoria) =>
          receita
            ? ['RECEITA', 'INVESTIMENTO'].includes(categoria.tipo?.trim().toUpperCase())
            : categoria.tipo?.trim().toUpperCase() === 'DESPESA',
        ),
      );
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
  }, [tipo]);

  function abrir(item) {
    setErroFormulario('');
    setSucesso('');
    setFormulario(
      item
        ? {
            id: item.id,
            descricao: item.descricao,
            valor: item.valor,
            data: item.data,
            categoriaId: item.categoria.id,
            paga: item.paga ?? false,
            idDividaExterna: item.idDividaExterna || '',
          }
        : {
            descricao: '',
            valor: '',
            data: hoje(),
            categoriaId: categorias[0]?.id || '',
            paga: false,
            idDividaExterna: '',
          },
    );
  }

  async function salvar(evento) {
    evento.preventDefault();
    setSalvando(true);
    setErroFormulario('');
    try {
      await api(`/${tipo}${formulario.id ? '/' + formulario.id : ''}`, {
        method: formulario.id ? 'PUT' : 'POST',
        body: {
          descricao: formulario.descricao,
          valor: Number(formulario.valor),
          data: formulario.data,
          categoriaId: Number(formulario.categoriaId),
          ...(!receita
            ? {
                paga: formulario.paga,
                idDividaExterna: formulario.idDividaExterna
                  ? Number(formulario.idDividaExterna)
                  : null,
              }
            : {}),
        },
      });
      setFormulario(null);
      setSucesso(`${receita ? 'Receita' : 'Despesa'} salva com sucesso.`);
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
      await api(`/${tipo}/${excluir.id}`, {
        method: 'DELETE',
      });
      setExcluir(null);
      setSucesso('Registro excluído.');
      await carregar();
    } catch (erroRequisicao) {
      setErroFormulario(erroRequisicao.message);
    } finally {
      setSalvando(false);
    }
  }

  const filtrados = registros.filter((movimento) =>
    `${movimento.descricao} ${movimento.categoria.nome}`
      .toLocaleLowerCase('pt-BR')
      .includes(busca.toLocaleLowerCase('pt-BR')),
  );

  return (
    <>
      <PageHeader
        eyebrow={receita ? 'ENTRADAS' : 'SAÍDAS'}
        title={receita ? 'Receitas' : 'Despesas'}
        description={
          receita
            ? 'Acompanhe suas entradas e rendimentos.'
            : 'Saiba para onde seu dinheiro está indo.'
        }
      >
        <button className="primary" onClick={() => abrir()}>
          <Icon name="plus" />
          Nova {singular}
        </button>
      </PageHeader>
      <Notice error>{erro}</Notice>
      <Notice>{sucesso}</Notice>
      <section className="panel">
        <div className="panel-heading">
          <div>
            <h2>{receita ? 'Suas receitas' : 'Suas despesas'}</h2>
            <p>Da mais recente para a mais antiga.</p>
          </div>
          <input
            className="search"
            type="search"
            aria-label="Buscar movimentações"
            placeholder="Buscar descrição ou categoria"
            value={busca}
            onChange={(evento) => setBusca(evento.target.value)}
          />
        </div>
        {carregando ? (
          <Loading />
        ) : !filtrados.length ? (
          <Empty title={busca ? 'Nenhum resultado encontrado' : 'Seu próximo registro começa aqui'}>
            {busca
              ? 'Tente buscar por outra descrição ou categoria.'
              : `Adicione uma ${singular} para acompanhar suas finanças.`}
          </Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Descrição</th>
                  <th>Categoria</th>
                  <th>Data</th>
                  <th>Valor</th>
                  {!receita && <th>Situação</th>}
                  <th className="actions-col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {filtrados.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <strong>{item.descricao}</strong>
                    </td>
                    <td>
                      {item.categoria.nome}
                      {item.categoria.tipo?.trim().toUpperCase() === 'INVESTIMENTO' && (
                        <small className="cell-note">Investimento</small>
                      )}
                    </td>
                    <td className="nowrap">{dataBR(item.data)}</td>
                    <td className={`nowrap ${receita ? 'positive' : ''}`}>
                      <strong>{moeda(item.valor)}</strong>
                    </td>
                    {!receita && (
                      <td>
                        <span className={`badge ${item.paga ? 'receita' : 'pendente'}`}>
                          {item.paga ? 'Paga' : 'Pendente'}
                        </span>
                      </td>
                    )}
                    <td>
                      <div className="row-actions">
                        <button
                          className="icon-button"
                          title={`Editar ${item.descricao}`}
                          aria-label={`Editar ${item.descricao}`}
                          onClick={() => abrir(item)}
                        >
                          <Icon name="edit" size={18} />
                        </button>
                        <button
                          className="icon-button delete"
                          title={`Excluir ${item.descricao}`}
                          aria-label={`Excluir ${item.descricao}`}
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
        <div className="table-footer">
          {filtrados.length} registros{' '}
          <strong>
            {moeda(
              filtrados.reduce(
                (totalAcumulado, movimento) => totalAcumulado + Number(movimento.valor),
                0,
              ),
            )}
          </strong>
        </div>
      </section>
      {formulario && (
        <Modal
          title={`${formulario.id ? 'Editar' : 'Nova'} ${singular}`}
          onClose={() => !salvando && setFormulario(null)}
        >
          {!categorias.length ? (
            <>
              <p>Crie uma categoria compatível antes de cadastrar esta {singular}.</p>
              <Link className="primary" href="/categorias">
                Ir para categorias
              </Link>
            </>
          ) : (
            <form onSubmit={salvar}>
              <Notice error>{erroFormulario}</Notice>
              <Field
                label="Descrição"
                autoFocus
                required
                maxLength={receita ? 100 : 50}
                value={formulario.descricao}
                onChange={(evento) =>
                  setFormulario({
                    ...formulario,
                    descricao: evento.target.value,
                  })
                }
              />
              <div className="form-grid">
                <Field
                  label="Valor (R$)"
                  type="number"
                  min="0.01"
                  max="9999999.99"
                  step="0.01"
                  required
                  value={formulario.valor}
                  onChange={(evento) =>
                    setFormulario({
                      ...formulario,
                      valor: evento.target.value,
                    })
                  }
                />
                <Field
                  label="Data"
                  type="date"
                  required
                  value={formulario.data}
                  onChange={(evento) =>
                    setFormulario({
                      ...formulario,
                      data: evento.target.value,
                    })
                  }
                />
              </div>
              <Field label="Categoria">
                <select
                  required
                  value={formulario.categoriaId}
                  onChange={(evento) =>
                    setFormulario({
                      ...formulario,
                      categoriaId: evento.target.value,
                    })
                  }
                >
                  {categorias.map((categoria) => (
                    <option key={categoria.id} value={categoria.id}>
                      {categoria.nome}
                      {categoria.tipo?.trim().toUpperCase() === 'INVESTIMENTO'
                        ? ' (Investimento)'
                        : ''}
                    </option>
                  ))}
                </select>
              </Field>
              {!receita && (
                <Field label="Dívida externa (opcional)">
                  <select
                    value={formulario.idDividaExterna}
                    onChange={(evento) =>
                      setFormulario({
                        ...formulario,
                        idDividaExterna: evento.target.value,
                      })
                    }
                  >
                    <option value="">Sem vínculo</option>
                    {dividas.map((divida) => (
                      <option key={divida.id} value={divida.id}>
                        {divida.nome} · {divida.nomeBanco}
                      </option>
                    ))}
                  </select>
                </Field>
              )}
              {!receita && (
                <label className="checkbox">
                  <input
                    type="checkbox"
                    checked={formulario.paga}
                    onChange={(evento) =>
                      setFormulario({
                        ...formulario,
                        paga: evento.target.checked,
                      })
                    }
                  />
                  Esta despesa já foi paga
                </label>
              )}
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
                  {salvando ? 'Salvando…' : `Salvar ${singular}`}
                </button>
              </div>
            </form>
          )}
        </Modal>
      )}
      {excluir && (
        <DeleteDialog
          name={excluir.descricao}
          busy={salvando}
          error={erroFormulario}
          onCancel={() => setExcluir(null)}
          onConfirm={remover}
        />
      )}
    </>
  );
}
