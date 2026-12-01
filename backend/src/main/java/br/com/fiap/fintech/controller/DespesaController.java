package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.dto.MovimentoEntrada;
import br.com.fiap.fintech.dto.MovimentoSaida;
import br.com.fiap.fintech.service.DespesaService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/despesas", produces = MediaType.APPLICATION_JSON_VALUE)
public class DespesaController {

    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    @GetMapping
    public ResponseEntity<List<MovimentoSaida>> listar(
        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        return ResponseEntity.ok(this.despesaService.listar(idUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentoSaida> buscar(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = MovimentoSaida.de(this.despesaService.buscar(id, idUsuario));
        return ResponseEntity.ok(dados);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MovimentoSaida> criar(
        @Valid
        @RequestBody
        MovimentoEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.despesaService.salvar(null, idUsuario, entrada);
        return ResponseEntity.created(URI.create("/api/despesas/" + dados.id())).body(dados);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MovimentoSaida> atualizar(
        @PathVariable
        Long id,

        @Valid
        @RequestBody
        MovimentoEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.despesaService.salvar(id, idUsuario, entrada);
        return ResponseEntity.ok(dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensagemSaida> excluir(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        this.despesaService.excluir(id, idUsuario);
        return ResponseEntity.ok(new MensagemSaida("Registro excluído com sucesso."));
    }
}
