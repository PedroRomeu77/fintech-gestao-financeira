package br.com.fiap.fintech.model;

import java.util.function.BiPredicate;

/** Conserva a regra de usuário ativo; a verificação de hash é fornecida pelo service. */
public class Login {

    private String username;
    private String password;

    public Login() {}

    public Login(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean autenticar(Usuario usuario, BiPredicate<String, String> verificarSenha) {
        return (
            usuario != null &&
            Boolean.TRUE.equals(usuario.getAtivo()) &&
            username != null &&
            password != null &&
            username.equalsIgnoreCase(usuario.getEmail()) &&
            verificarSenha.test(password, usuario.getSenha())
        );
    }

    public void logout() {
        username = null;
        password = null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
