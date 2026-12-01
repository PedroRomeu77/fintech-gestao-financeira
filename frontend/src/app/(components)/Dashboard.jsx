'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { api, moeda, dataBR } from '../../api';
import { useAuth } from './AuthProvider';
import Icon from './Icon';
import { PageHeader, Notice, Empty, Loading } from './UI';

function StatCard({ label, value, icon, tone, caption }) {
  return (
    <article className={`stat-card ${tone || ''}`}>
      <div>
        <span>{label}</span>
        <Icon name={icon} />
      </div>
      <strong>{moeda(value)}</strong>
      <small>{caption}</small>
    </article>
  );
}

export default function Dashboard() {
  const { usuario } = useAuth();
  const [dados, setDados] = useState(null);
  const [erro, setErro] = useState('');
  useEffect(() => {
    Promise.all([api('/dashboard'), api('/receitas'), api('/despesas')])
      .then(([resumo, receitas, despesas]) =>
        setDados({
          resumo,
          receitas,
          despesas,
        }),
      )
      .catch((erroRequisicao) => setErro(erroRequisicao.message));
  }, []);
  const movimentos = dados
    ? [
        ...dados.receitas.map((movimento) => ({
          ...movimento,
          tipo: 'receita',
        })),
        ...dados.despesas.map((movimento) => ({
          ...movimento,
          tipo: 'despesa',
        })),
      ]
        .sort(
          (movimentoAnterior, movimentoSeguinte) =>
            movimentoSeguinte.data.localeCompare(movimentoAnterior.data) ||
            movimentoSeguinte.id - movimentoAnterior.id,
        )
        .slice(0, 6)
    : [];

  return (
    <>
      <PageHeader
        eyebrow="VISÃO GERAL"
        title={`Olá, ${usuario.nome.split(' ')[0]}.`}
        description="Um olhar simples sobre sua vida financeira."
      >
        <Link className="primary" href="/receitas">
          <Icon name="plus" />
          Nova receita
        </Link>
      </PageHeader>
      <Notice error>{erro}</Notice>
      {!dados && !erro ? (
        <Loading />
      ) : (
        dados && (
          <>
            <section className="stats">
              <StatCard
                label="Saldo disponível"
                value={dados.resumo.saldo}
                icon="wallet"
                tone="featured"
                caption="Receitas menos despesas pagas"
              />
              <StatCard
                label="Total de receitas"
                value={dados.resumo.receitas}
                icon="up"
                caption="Todas as entradas registradas"
              />
              <StatCard
                label="Despesas pagas"
                value={dados.resumo.despesas}
                icon="down"
                caption="Pagamentos já realizados"
              />
            </section>
            <div className="dashboard-grid">
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <h2>Últimas movimentações</h2>
                    <p>Seu histórico mais recente, em um só lugar.</p>
                  </div>
                  <span className="pill">{movimentos.length} registros</span>
                </div>
                {movimentos.length ? (
                  <div className="movement-list">
                    {movimentos.map((movimento) => (
                      <div className="movement-row" key={`${movimento.tipo}-${movimento.id}`}>
                        <span className={`movement-icon ${movimento.tipo}`}>
                          <Icon name={movimento.tipo === 'receita' ? 'up' : 'down'} />
                        </span>
                        <div className="movement-title">
                          <strong>{movimento.descricao}</strong>
                          <small>
                            {movimento.categoria.nome} · {dataBR(movimento.data)}
                          </small>
                        </div>
                        <div className="movement-value">
                          <strong className={movimento.tipo === 'receita' ? 'positive' : ''}>
                            {movimento.tipo === 'receita' ? '+' : '−'} {moeda(movimento.valor)}
                          </strong>
                          <small>
                            {movimento.tipo === 'receita'
                              ? 'Entrada'
                              : movimento.paga
                                ? 'Pago'
                                : 'Pendente'}
                          </small>
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <Empty title="Seu histórico começa aqui">
                    Cadastre uma receita ou despesa para acompanhar suas movimentações.
                  </Empty>
                )}
              </section>
              <div className="dashboard-aside">
                <section className="panel focus-panel">
                  <span className="eyebrow">NO SEU RADAR</span>
                  <h2>Contas a pagar</h2>
                  <strong>{moeda(dados.resumo.pendentes)}</strong>
                  <p>Despesas pendentes ainda não são descontadas do saldo.</p>
                  <Link href="/despesas">
                    Ver minhas despesas <Icon name="arrow" size={18} />
                  </Link>
                </section>
                <section className="investment-panel">
                  <span className="eyebrow">PENSANDO NO FUTURO</span>
                  <h2>Total investido</h2>
                  <strong>{moeda(dados.resumo.investimentos)}</strong>
                  <p>
                    Aplicações cadastradas separadamente, conforme o modelo entregue à faculdade.
                  </p>
                  <Link href="/investimentos">
                    Acompanhar investimentos <Icon name="arrow" size={18} />
                  </Link>
                </section>
              </div>
            </div>
            <div className="bottom-note">
              <Icon name="check" size={18} />
              <span>Pequenos registros de hoje ajudam nas decisões de amanhã.</span>
            </div>
          </>
        )
      )}
    </>
  );
}
