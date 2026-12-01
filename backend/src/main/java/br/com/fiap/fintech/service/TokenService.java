package br.com.fiap.fintech.service;

import br.com.fiap.fintech.exception.RegraException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {

    private final Map<String, Long> usuariosPorToken = new ConcurrentHashMap<>();
    private final SecureRandom gerador = new SecureRandom();

    public String emitir(Long idUsuario) {
        byte[] bytesAleatorios = new byte[32];
        gerador.nextBytes(bytesAleatorios);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytesAleatorios);
        usuariosPorToken.put(token, idUsuario);
        return token;
    }

    public Long identificar(String autorizacao) {
        String token = extrair(autorizacao);
        Long idUsuario = token == null ? null : usuariosPorToken.get(token);
        if (idUsuario == null) {
            throw new RegraException(
                HttpStatus.UNAUTHORIZED,
                "Faça login e envie o token Bearer para continuar."
            );
        }
        return idUsuario;
    }

    public void revogar(String autorizacao) {
        String token = extrair(autorizacao);
        if (token != null) usuariosPorToken.remove(token);
    }

    public void revogarDoUsuario(Long idUsuario) {
        usuariosPorToken.entrySet().removeIf(registro -> registro.getValue().equals(idUsuario));
    }

    private String extrair(String autorizacao) {
        if (
            autorizacao == null || !autorizacao.regionMatches(true, 0, "Bearer ", 0, 7)
        ) return null;
        String token = autorizacao.substring(7).strip();
        return token.isEmpty() ? null : token;
    }
}
