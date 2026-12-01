package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.dto.UsuarioEntrada;
import br.com.fiap.fintech.dto.UsuarioSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.service.TokenService;
import br.com.fiap.fintech.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final TokenService tokenService;

    public UsuarioController(UsuarioService usuarioService, TokenService tokenService) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioSaida>> listar(
        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        return ResponseEntity.ok(List.of(UsuarioSaida.de(this.usuarioService.buscar(idUsuario))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioSaida> buscar(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        verificar(id, idUsuario);
        return ResponseEntity.ok(UsuarioSaida.de(this.usuarioService.buscar(id)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioSaida> criar(
        @Valid
        @RequestBody
        UsuarioEntrada dadosUsuario
    ) {
        var usuarioCriado = this.usuarioService.criar(dadosUsuario);
        return ResponseEntity.created(URI.create("/api/usuarios/" + usuarioCriado.id())).body(
            usuarioCriado
        );
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioSaida> atualizar(
        @PathVariable
        Long id,

        @Valid
        @RequestBody
        UsuarioEntrada dadosUsuario,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        verificar(id, idUsuario);
        return ResponseEntity.ok(this.usuarioService.atualizar(id, dadosUsuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensagemSaida> excluir(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        verificar(id, idUsuario);
        this.usuarioService.excluir(id);
        tokenService.revogarDoUsuario(id);
        return ResponseEntity.ok(new MensagemSaida("Conta excluída com sucesso."));
    }

    private void verificar(Long id, Long idUsuario) {
        if (!id.equals(idUsuario)) throw new RegraException(
            HttpStatus.NOT_FOUND,
            "Usuário não encontrado."
        );
    }
}
