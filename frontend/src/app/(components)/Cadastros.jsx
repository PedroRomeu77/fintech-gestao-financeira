'use client';

import { useEffect, useState } from 'react';
import { api, moeda, dataBR, hoje } from '../../api';
import { PageHeader, Field, Notice, Empty, Loading, Modal, DeleteDialog } from './UI';
import Icon from './Icon';

// Composição por configuração: a mesma página trabalha com três contratos distintos.
const configuracoes = {
  bancos: {
    titulo: 'Bancos',
    singular: 'banco',
    descricao: 'Suas contas e os vínculos com dívidas externas.',
    nome: 'nomeBanco',
    vazio: {
      nomeBanco: '',
      siglaBanco: '',
      codigoBanco: '',
      tipoConta: '',
      conexaoAtiva: false,
      numeroConta: '',
      numeroAgencia: '',
    },
    campos: [
      {
        nome: 'nomeBanco',
        label: 'Nome do banco',
        max: 10,
        required: true,
      },
      {
        nome: 'siglaBanco',
        label: 'Sigla',
        max: 10,
      },
      {
        nome: 'codigoBanco',
        label: 'Código bancário (3 dígitos)',
        max: 3,
        pattern: '[0-9]{3}',
        required: true,
      },
      {
        nome: 'tipoConta',
        label: 'Tipo de conta',
        max: 30,
      },
      {
        nome: 'numeroConta',
        label: 'Número da conta',
        max: 15,
        required: true,
      },
      {
        nome: 'numeroAgencia',
        label: 'Agência',
        max: 8,
        required: true,
      },
      {
        nome: 'conexaoAtiva',
        label: 'Vínculo ativo no cadastro',
        tipo: 'checkbox',
      },
    ],
    colunas: [
      ['nomeBanco', 'Banco'],
      ['numeroAgencia', 'Agência'],
      ['numeroConta', 'Conta'],
      ['conexaoAtiva', 'Vínculo', 'boolean'],
    ],
  },
  dividas: {
    titulo: 'Dívidas externas',
    singular: 'dívida',
    descricao: 'Dívidas vinculadas às suas contas bancárias.',
    nome: 'nome',
    vazio: {
      nome: '',
      bancoId: '',
      valor: '',
      quitada: false,
    },
    campos: [
      {
        nome: 'nome',
        label: 'Nome da dívida',
        max: 50,
        required: true,
      },
      {
        nome: 'bancoId',
        label: 'Banco',
        tipo: 'banco',
        required: true,
      },
      {
        nome: 'valor',
        label: 'Valor (R$)',
        tipo: 'number',
        min: 0,
        step: '0.01',
        maxNumero: '9999999.99',
        required: true,
      },
      {
        nome: 'quitada',
        label: 'Dívida quitada',
        tipo: 'checkbox',
      },
    ],
    colunas: [
      ['nome', 'Dívida'],
      ['nomeBanco', 'Banco'],
      ['valor', 'Valor', 'moeda'],
      ['quitada', 'Quitada', 'boolean'],
      ['ultimaModificacao', 'Atualizada em', 'data'],
    ],
  },
  investimentos: {
    titulo: 'Investimentos',
    singular: 'investimento',
    descricao: 'Suas aplicações, conforme o modelo financeiro do projeto.',
    nome: 'nome',
    vazio: {
      nome: '',
      tipo: '',
      valorInvestido: '',
      dataInvestimento: '',
      rentabilidade: '',
      observacao: '',
    },
    campos: [
      {
        nome: 'nome',
        label: 'Nome',
        max: 50,
        required: true,
      },
      {
        nome: 'tipo',
        label: 'Tipo de investimento',
        max: 30,
        required: true,
      },
      {
        nome: 'valorInvestido',
        label: 'Valor investido (R$)',
        tipo: 'number',
        min: '0.01',
        step: '0.01',
        maxNumero: '9999999.99',
        required: true,
      },
      {
        nome: 'dataInvestimento',
        label: 'Data',
        tipo: 'date',
        required: true,
      },
      {
        nome: 'rentabilidade',
        label: 'Rentabilidade (%) — opcional',
        tipo: 'number',
        step: '0.0001',
        min: '-999.9999',
        maxNumero: '999.9999',
      },
      {
        nome: 'observacao',
        label: 'Observação',
        max: 100,
      },
    ],
    colunas: [
      ['nome', 'Investimento'],
      ['tipo', 'Tipo'],
      ['valorInvestido', 'Valor', 'moeda'],
      ['dataInvestimento', 'Data', 'data'],
      ['rentabilidade', 'Rentabilidade (%)'],
    ],
  },
};

export default function Cadastros({ recurso }) {
  const configuracao = configuracoes[recurso];
  const [registros, setRegistros] = useState([]);
  const [bancos, setBancos] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');
  const [erroFormulario, setErroFormulario] = useState('');
  const [formulario, setFormulario] = useState(null);
  const [excluir, setExcluir] = useState(null);
  const [salvando, setSalvando] = useState(false);

  async function carregar() {
    setErro('');
    try {
      const [lista, contas] = await Promise.all([
        api('/' + recurso),
        recurso === 'dividas' ? api('/bancos') : Promise.resolve([]),
      ]);
      setRegistros(lista);
      setBancos(contas);
    } catch (erroRequisicao) {
      setErro(erroRequisicao.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
  }, [recurso]);

  function abrir(item) {
    setErroFormulario('');
    setSucesso('');
    setFormulario(
      item
        ? {
            ...item,
            rentabilidade: item.rentabilidade ?? '',
            observacao: item.observacao ?? '',
            siglaBanco: item.siglaBanco ?? '',
            tipoConta: item.tipoConta ?? '',
          }
        : {
            ...configuracao.vazio,
            ...(recurso === 'investimentos'
              ? {
                  dataInvestimento: hoje(),
                }
              : {}),
            ...(recurso === 'dividas'
              ? {
                  bancoId: bancos[0]?.id || '',
                }
              : {}),
          },
    );
  }

  async function salvar(evento) {
    evento.preventDefault();
    setSalvando(true);
    setErroFormulario('');
    const body = {};
    for (const campo of configuracao.campos) {
      const value = formulario[campo.nome];
      body[campo.nome] =
        campo.tipo === 'number' || campo.tipo === 'banco'
          ? value === ''
            ? null
            : Number(value)
          : value;
    }
    try {
      await api(`/${recurso}${formulario.id ? '/' + formulario.id : ''}`, {
        method: formulario.id ? 'PUT' : 'POST',
        body,
      });
      setFormulario(null);
      setSucesso('Registro salvo com sucesso.');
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
      await api(`/${recurso}/${excluir.id}`, {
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

  function valor(item, [chave, , tipo]) {
    if (tipo === 'moeda') return moeda(item[chave]);
    if (tipo === 'data') return dataBR(item[chave]);
    if (tipo === 'boolean') return item[chave] ? 'Sim' : 'Não';

    return item[chave] ?? '—';
  }

  return (
    <>
      <PageHeader title={configuracao.titulo} description={configuracao.descricao}>
        <button className="primary" onClick={() => abrir()}>
          <Icon name="plus" />
          Adicionar {configuracao.singular}
        </button>
      </PageHeader>
      <Notice error>{erro}</Notice>
      <Notice>{sucesso}</Notice>
      <section className="panel">
        <div className="panel-heading">
          <h2>{configuracao.titulo}</h2>
          <span className="pill">{registros.length} registros</span>
        </div>
        {carregando ? (
          <Loading />
        ) : !registros.length ? (
          <Empty>Adicione um registro para começar.</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  {configuracao.colunas.map((coluna) => (
                    <th key={coluna[0]}>{coluna[1]}</th>
                  ))}
                  <th className="actions-col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {registros.map((item) => (
                  <tr key={item.id}>
                    {configuracao.colunas.map((coluna) => (
                      <td key={coluna[0]}>{valor(item, coluna)}</td>
                    ))}
                    <td>
                      <div className="row-actions">
                        <button
                          className="icon-button"
                          aria-label={`Editar ${item[configuracao.nome]}`}
                          onClick={() => abrir(item)}
                        >
                          <Icon name="edit" size={18} />
                        </button>
                        <button
                          className="icon-button delete"
                          aria-label={`Excluir ${item[configuracao.nome]}`}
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
          title={`${formulario.id ? 'Editar' : 'Adicionar'} ${configuracao.singular}`}
          onClose={() => !salvando && setFormulario(null)}
        >
          <form onSubmit={salvar}>
            <Notice error>{erroFormulario}</Notice>
            {configuracao.campos.map((campo) =>
              campo.tipo === 'checkbox' ? (
                <label className="checkbox" key={campo.nome}>
                  <input
                    type="checkbox"
                    checked={formulario[campo.nome]}
                    onChange={(evento) =>
                      setFormulario({
                        ...formulario,
                        [campo.nome]: evento.target.checked,
                      })
                    }
                  />
                  {campo.label}
                </label>
              ) : campo.tipo === 'banco' ? (
                <Field label={campo.label} key={campo.nome}>
                  <select
                    required
                    value={formulario.bancoId}
                    onChange={(evento) =>
                      setFormulario({
                        ...formulario,
                        bancoId: evento.target.value,
                      })
                    }
                  >
                    <option value="">Selecione um banco</option>
                    {bancos.map((banco) => (
                      <option key={banco.id} value={banco.id}>
                        {banco.nomeBanco} · {banco.numeroConta}
                      </option>
                    ))}
                  </select>
                  {!bancos.length && (
                    <small>Cadastre um banco antes de registrar uma dívida.</small>
                  )}
                </Field>
              ) : (
                <Field
                  key={campo.nome}
                  label={campo.label}
                  type={campo.tipo || 'text'}
                  maxLength={campo.max}
                  max={campo.maxNumero}
                  min={campo.min}
                  step={campo.step}
                  pattern={campo.pattern}
                  required={campo.required}
                  value={formulario[campo.nome]}
                  onChange={(evento) =>
                    setFormulario({
                      ...formulario,
                      [campo.nome]: evento.target.value,
                    })
                  }
                />
              ),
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
                {salvando ? 'Salvando…' : 'Salvar'}
              </button>
            </div>
          </form>
        </Modal>
      )}
      {excluir && (
        <DeleteDialog
          name={excluir[configuracao.nome]}
          error={erroFormulario}
          busy={salvando}
          onCancel={() => setExcluir(null)}
          onConfirm={remover}
        />
      )}
    </>
  );
}
