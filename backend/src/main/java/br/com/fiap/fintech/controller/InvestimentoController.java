package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.InvestimentoEntrada;
import br.com.fiap.fintech.dto.InvestimentoSaida;
import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.service.InvestimentoService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/investimentos", produces = MediaType.APPLICATION_JSON_VALUE)
public class InvestimentoController {

    private final InvestimentoService investimentoService;

    public InvestimentoController(InvestimentoService investimentoService) {
        this.investimentoService = investimentoService;
    }

    @GetMapping
    public ResponseEntity<List<InvestimentoSaida>> listar(
        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        return ResponseEntity.ok(this.investimentoService.listar(idUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvestimentoSaida> buscar(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = InvestimentoSaida.de(this.investimentoService.buscar(id, idUsuario));
        return ResponseEntity.ok(dados);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InvestimentoSaida> criar(
        @Valid
        @RequestBody
        InvestimentoEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.investimentoService.salvar(null, idUsuario, entrada);
        return ResponseEntity.created(URI.create("/api/investimentos/" + dados.id())).body(dados);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InvestimentoSaida> atualizar(
        @PathVariable
        Long id,

        @Valid
        @RequestBody
        InvestimentoEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.investimentoService.salvar(id, idUsuario, entrada);
        return ResponseEntity.ok(dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensagemSaida> excluir(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        this.investimentoService.excluir(id, idUsuario);
        return ResponseEntity.ok(new MensagemSaida("Registro excluído com sucesso."));
    }
}
