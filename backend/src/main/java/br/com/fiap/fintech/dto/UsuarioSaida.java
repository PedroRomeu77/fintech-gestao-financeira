package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.Usuario;

public record UsuarioSaida(Long id, String nome, String cpf, String email) {
    public static UsuarioSaida de(Usuario usuario) {
        return new UsuarioSaida(
            usuario.getId(),
            usuario.getNome(),
            usuario.getCpf(),
            usuario.getEmail()
        );
    }
}
