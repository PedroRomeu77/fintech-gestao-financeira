package br.com.fiap.fintech.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestimentoEntrada(
    @NotBlank
    @Size(max = 50)
    String nome,

    @NotBlank
    @Size(max = 30)
    String tipo,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 7, fraction = 2)
    BigDecimal valorInvestido,

    @NotNull
    LocalDate dataInvestimento,

    @Digits(integer = 3, fraction = 4)
    BigDecimal rentabilidade,

    @Size(max = 100)
    String observacao
) {}
