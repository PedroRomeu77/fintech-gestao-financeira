package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.LoginEntrada;
import br.com.fiap.fintech.dto.LoginSaida;
import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.dto.UsuarioSaida;
import br.com.fiap.fintech.service.TokenService;
import br.com.fiap.fintech.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    private final UsuarioService usuarioService;
    private final TokenService tokenService;

    public AuthController(UsuarioService usuarioService, TokenService tokenService) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginSaida> login(
        @Valid
        @RequestBody
        LoginEntrada dadosLogin
    ) {
        UsuarioSaida usuario = usuarioService.autenticar(dadosLogin);
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(new LoginSaida(tokenService.emitir(usuario.id()), usuario));
    }

    // Mantém a URL anterior para consultar o usuário autenticado, sem HttpSession.
    @GetMapping("/sessao")
    public ResponseEntity<UsuarioSaida> atual(
        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(UsuarioSaida.de(usuarioService.buscar(idUsuario)));
    }

    @PostMapping("/logout")
    public ResponseEntity<MensagemSaida> logout(
        @RequestHeader(value = "Authorization", required = false)
        String autorizacao
    ) {
        tokenService.revogar(autorizacao);
        return ResponseEntity.ok(new MensagemSaida("Login encerrado com sucesso."));
    }
}
