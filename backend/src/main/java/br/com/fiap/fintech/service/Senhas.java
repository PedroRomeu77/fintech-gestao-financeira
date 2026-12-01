package br.com.fiap.fintech.service;

import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class Senhas {

    public String gerar(String senha) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return (
            Base64.getEncoder().encodeToString(salt) +
            ":" +
            Base64.getEncoder().encodeToString(derivar(senha, salt))
        );
    }

    public boolean conferir(String senha, String hash) {
        if (senha == null || hash == null || hash.isBlank()) return false;
        try {
            String[] partes = hash.stripTrailing().split(":");
            return MessageDigest.isEqual(
                Base64.getDecoder().decode(partes[1]),
                derivar(senha, Base64.getDecoder().decode(partes[0]))
            );
        } catch (IllegalArgumentException | IndexOutOfBoundsException excecao) {
            return false;
        }
    }

    private byte[] derivar(String senha, byte[] salt) {
        PBEKeySpec especificacaoSenha = new PBEKeySpec(senha.toCharArray(), salt, 210000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(especificacaoSenha)
                .getEncoded();
        } catch (GeneralSecurityException excecao) {
            throw new IllegalStateException("Não foi possível proteger a senha.", excecao);
        } finally {
            especificacaoSenha.clearPassword();
        }
    }
}
