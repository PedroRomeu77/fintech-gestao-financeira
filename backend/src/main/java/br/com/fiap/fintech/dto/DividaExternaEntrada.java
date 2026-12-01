package br.com.fiap.fintech.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record DividaExternaEntrada(
    @NotNull
    @Positive
    Long bancoId,

    @NotBlank
    @Size(max = 50)
    String nome,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 7, fraction = 2)
    BigDecimal valor,

    @NotNull
    Boolean quitada
) {}
