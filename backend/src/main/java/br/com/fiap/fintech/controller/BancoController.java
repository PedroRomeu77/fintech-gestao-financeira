package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.BancoEntrada;
import br.com.fiap.fintech.dto.BancoSaida;
import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.service.BancoService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/bancos", produces = MediaType.APPLICATION_JSON_VALUE)
public class BancoController {

    private final BancoService bancoService;

    public BancoController(BancoService bancoService) {
        this.bancoService = bancoService;
    }

    @GetMapping
    public ResponseEntity<List<BancoSaida>> listar(
        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        return ResponseEntity.ok(this.bancoService.listar(idUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BancoSaida> buscar(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = BancoSaida.de(this.bancoService.buscar(id, idUsuario));
        return ResponseEntity.ok(dados);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BancoSaida> criar(
        @Valid
        @RequestBody
        BancoEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.bancoService.salvar(null, idUsuario, entrada);
        return ResponseEntity.created(URI.create("/api/bancos/" + dados.id())).body(dados);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BancoSaida> atualizar(
        @PathVariable
        Long id,

        @Valid
        @RequestBody
        BancoEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.bancoService.salvar(id, idUsuario, entrada);
        return ResponseEntity.ok(dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensagemSaida> excluir(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        this.bancoService.excluir(id, idUsuario);
        return ResponseEntity.ok(new MensagemSaida("Registro excluído com sucesso."));
    }
}
