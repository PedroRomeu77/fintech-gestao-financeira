package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.Categoria;
import br.com.fiap.fintech.model.TipoCategoria;

public record CategoriaSaida(Long id, String nome, String tipo) {
    public CategoriaSaida(Long id, String nome, TipoCategoria tipo) {
        this(id, nome, tipo.name());
    }

    public static CategoriaSaida de(Categoria categoria) {
        return new CategoriaSaida(
            categoria.getIdCategoria(),
            categoria.getNome(),
            categoria.getTipo()
        );
    }
}
