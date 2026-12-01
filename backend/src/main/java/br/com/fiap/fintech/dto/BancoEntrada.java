package br.com.fiap.fintech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BancoEntrada(
    @NotBlank
    @Size(max = 10)
    String nomeBanco,

    @Size(max = 10)
    String siglaBanco,

    @NotBlank
    @Pattern(regexp = "[0-9]{3}")
    String codigoBanco,

    @Size(max = 30)
    String tipoConta,

    @NotNull
    Boolean conexaoAtiva,

    @NotBlank
    @Size(max = 15)
    String numeroConta,

    @NotBlank
    @Size(max = 8)
    String numeroAgencia
) {}
