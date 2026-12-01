package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.Despesa;
import br.com.fiap.fintech.model.MovimentoFinanceiro;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentoSaida(
    Long id,
    String descricao,
    BigDecimal valor,
    LocalDate data,
    CategoriaSaida categoria,
    Boolean paga,
    Long idDividaExterna
) {
    public static MovimentoSaida de(MovimentoFinanceiro movimento) {
        return new MovimentoSaida(
            movimento.getId(),
            movimento.getDescricao(),
            movimento.getValor(),
            movimento.getData(),
            CategoriaSaida.de(movimento.getCategoria()),
            movimento instanceof Despesa despesa ? despesa.isPaga() : null,
            movimento instanceof Despesa despesa ? despesa.getIdDividaExterna() : null
        );
    }

    public MovimentoSaida(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        CategoriaSaida categoria,
        Boolean paga
    ) {
        this(id, descricao, valor, data, categoria, paga, null);
    }
}
