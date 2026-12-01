package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.Resumo;
import br.com.fiap.fintech.model.Despesa;
import br.com.fiap.fintech.model.Investimento;
import br.com.fiap.fintech.model.MovimentoFinanceiro;
import br.com.fiap.fintech.model.Receita;
import br.com.fiap.fintech.repository.DespesaRepository;
import br.com.fiap.fintech.repository.InvestimentoRepository;
import br.com.fiap.fintech.repository.ReceitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final InvestimentoRepository investimentoRepository;

    public DashboardService(
        ReceitaRepository receitaRepository,
        DespesaRepository despesaRepository,
        InvestimentoRepository investimentoRepository
    ) {
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.investimentoRepository = investimentoRepository;
    }

    public Resumo resumo(Long idUsuario) {
        var entradas = this.receitaRepository.findByUsuarioIdOrderByDataDescIdDesc(idUsuario);
        var saidas = this.despesaRepository.findByUsuarioIdOrderByDataDescIdDesc(idUsuario);
        List<MovimentoFinanceiro> movimentos = new ArrayList<>();
        movimentos.addAll(entradas);
        movimentos.addAll(saidas.stream().filter(Despesa::isPaga).toList());
        // Polimorfismo real: a mesma chamada soma receitas e desconta despesas pagas.
        BigDecimal saldo = movimentos
            .stream()
            .map(MovimentoFinanceiro::calcularImpactoSaldo)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Resumo(
            entradas.stream().map(Receita::getValor).reduce(BigDecimal.ZERO, BigDecimal::add),
            saidas
                .stream()
                .filter(Despesa::isPaga)
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add),
            saidas
                .stream()
                .filter(despesa -> !despesa.isPaga())
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add),
            this.investimentoRepository
                .findByUsuarioIdUsuarioOrderByDataInvestimentoDescIdInvestimentoDesc(idUsuario)
                .stream()
                .map(Investimento::getValorInvestido)
                .reduce(BigDecimal.ZERO, BigDecimal::add),
            saldo
        );
    }
}
