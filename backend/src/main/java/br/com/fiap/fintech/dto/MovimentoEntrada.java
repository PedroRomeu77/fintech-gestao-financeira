package br.com.fiap.fintech.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentoEntrada(
    @NotBlank
    @Size(max = 100)
    String descricao,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 7, fraction = 2)
    BigDecimal valor,

    @NotNull
    LocalDate data,

    @NotNull
    @Positive
    Long categoriaId,
    Boolean paga,
    Long idDividaExterna
) {
    public MovimentoEntrada(
        String descricao,
        BigDecimal valor,
        LocalDate data,
        Long categoriaId,
        Boolean paga
    ) {
        this(descricao, valor, data, categoriaId, paga, null);
    }
}
