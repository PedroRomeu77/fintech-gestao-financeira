package br.com.fiap.fintech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginEntrada(
    @NotBlank
    @Email
    @Size(max = 35)
    String email,

    @NotBlank
    String senha
) {}
