package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaEntrada(
    @NotBlank
    @Size(max = 10)
    String nome,

    @NotBlank
    @Size(max = 50)
    String tipo
) {
    public CategoriaEntrada(String nome, TipoCategoria tipo) {
        this(nome, tipo.name());
    }
}
