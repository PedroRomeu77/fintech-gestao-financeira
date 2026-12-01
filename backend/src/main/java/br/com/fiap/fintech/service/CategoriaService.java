package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.CategoriaEntrada;
import br.com.fiap.fintech.dto.CategoriaSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.Categoria;
import br.com.fiap.fintech.repository.CategoriaRepository;
import br.com.fiap.fintech.repository.DespesaRepository;
import br.com.fiap.fintech.repository.ReceitaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;

    public CategoriaService(
        CategoriaRepository categoriaRepository,
        ReceitaRepository receitaRepository,
        DespesaRepository despesaRepository
    ) {
        this.categoriaRepository = categoriaRepository;
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
    }

    // A tabela original não tem cd_usuario: categorias continuam compartilhadas.
    public Categoria buscar(Long id, Long idUsuario) {
        return this.categoriaRepository
            .findById(id)
            .orElseThrow(() ->
                new RegraException(HttpStatus.NOT_FOUND, "Categoria não encontrada.")
            );
    }

    public List<CategoriaSaida> listar(Long idUsuario) {
        return this.categoriaRepository
            .findAllByOrderByNomeAsc()
            .stream()
            .map(CategoriaSaida::de)
            .toList();
    }

    public CategoriaSaida salvar(Long id, Long idUsuario, CategoriaEntrada dados) {
        Categoria categoria = id == null ? new Categoria() : buscar(id, idUsuario);
        if (
            id != null && !dados.tipo().strip().equalsIgnoreCase(categoria.getTipo()) && emUso(id)
        ) {
            throw new RegraException(
                HttpStatus.CONFLICT,
                "Não é possível mudar o tipo de uma categoria em uso."
            );
        }
        categoria.setNome(dados.nome().strip());
        categoria.setTipo(dados.tipo().strip());
        return CategoriaSaida.de(this.categoriaRepository.save(categoria));
    }

    public void excluir(Long id, Long idUsuario) {
        Categoria categoria = buscar(id, idUsuario);
        if (emUso(id)) throw new RegraException(
            HttpStatus.CONFLICT,
            "Remova ou altere os movimentos que usam esta categoria."
        );
        this.categoriaRepository.delete(categoria);
    }

    private boolean emUso(Long id) {
        return (
            this.receitaRepository.existsByCategoriaId(id) ||
            this.despesaRepository.existsByCategoriaId(id)
        );
    }
}
