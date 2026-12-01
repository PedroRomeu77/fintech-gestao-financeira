package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.Investimento;
import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestimentoSaida(
    Long id,
    String nome,
    String tipo,
    BigDecimal valorInvestido,
    LocalDate dataInvestimento,
    BigDecimal rentabilidade,
    String observacao
) {
    public static InvestimentoSaida de(Investimento investimento) {
        return new InvestimentoSaida(
            investimento.getIdInvestimento(),
            investimento.getNome(),
            investimento.getTipo(),
            investimento.getValorInvestido(),
            investimento.getDataInvestimento(),
            investimento.getRentabilidade(),
            investimento.getObservacao()
        );
    }
}
