package br.com.fiap.fintech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioEntrada(
    @NotBlank
    @Size(max = 100)
    String nome,

    @NotBlank
    @Pattern(regexp = "[0-9]{11}", message = "Informe 11 dígitos no CPF")
    String cpf,

    @NotBlank
    @Email
    @Size(max = 35)
    String email,

    @Size(max = 100)
    String senha
) {}
