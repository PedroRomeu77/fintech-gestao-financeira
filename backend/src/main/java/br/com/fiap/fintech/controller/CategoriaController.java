package br.com.fiap.fintech.controller;

import br.com.fiap.fintech.dto.CategoriaEntrada;
import br.com.fiap.fintech.dto.CategoriaSaida;
import br.com.fiap.fintech.dto.MensagemSaida;
import br.com.fiap.fintech.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/categorias", produces = MediaType.APPLICATION_JSON_VALUE)
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaSaida>> listar(
        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        return ResponseEntity.ok(this.categoriaService.listar(idUsuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaSaida> buscar(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = CategoriaSaida.de(this.categoriaService.buscar(id, idUsuario));
        return ResponseEntity.ok(dados);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoriaSaida> criar(
        @Valid
        @RequestBody
        CategoriaEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.categoriaService.salvar(null, idUsuario, entrada);
        return ResponseEntity.created(URI.create("/api/categorias/" + dados.id())).body(dados);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoriaSaida> atualizar(
        @PathVariable
        Long id,

        @Valid
        @RequestBody
        CategoriaEntrada entrada,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        var dados = this.categoriaService.salvar(id, idUsuario, entrada);
        return ResponseEntity.ok(dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MensagemSaida> excluir(
        @PathVariable
        Long id,

        @RequestAttribute("usuarioId")
        Long idUsuario
    ) {
        this.categoriaService.excluir(id, idUsuario);
        return ResponseEntity.ok(new MensagemSaida("Registro excluído com sucesso."));
    }
}
