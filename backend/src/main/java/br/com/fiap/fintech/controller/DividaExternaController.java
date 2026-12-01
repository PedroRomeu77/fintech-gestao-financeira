package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.DividaExternaEntrada;
import br.com.fiap.fintech.dto.DividaExternaSaida;
import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.service.DividaExternaService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/dividas", produces = MediaType.APPLICATION_JSON_VALUE)
public class DividaExternaController {

    private final DividaExternaService dividaExternaService;

    public DividaExternaController(DividaExternaService dividaExternaService) {
        this.dividaExternaService = dividaExternaService;
    }

    @GetMapping
    public ResponseEntity<List<DividaExternaSaida>> listar(
            @RequestAttribute("usuarioId")
            Long idUsuario
    ) {
        return ResponseEntity.ok(this.dividaExternaService.listar(idUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DividaExternaSaida> buscar(
            @PathVariable
            Long id,

            @RequestAttribute("usuarioId")
            Long idUsuario
    ) {
        var dados = this.dividaExternaService.consultar(id, idUsuario);
        return ResponseEntity.ok(dados);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DividaExternaSaida> criar(
            @Valid
            @RequestBody
            DividaExternaEntrada entrada,

            @RequestAttribute("usuarioId")
            Long idUsuario
    ) {
        var dados = this.dividaExternaService.salvar(null, idUsuario, entrada);
        return ResponseEntity.created(URI.create("/api/dividas/" + dados.id())).body(dados);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DividaExternaSaida> atualizar(
            @PathVariable
            Long id,

            @Valid
            @RequestBody
            DividaExternaEntrada entrada,

            @RequestAttribute("usuarioId")
            Long idUsuario
    ) {
        var dados = this.dividaExternaService.salvar(id, idUsuario, entrada);
        return ResponseEntity.ok(dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensagemSaida> excluir(
            @PathVariable
            Long id,

            @RequestAttribute("usuarioId")
            Long idUsuario
    ) {
        this.dividaExternaService.excluir(id, idUsuario);
        return ResponseEntity.ok(new MensagemSaida("Registro excluído com sucesso."));
    }
}
