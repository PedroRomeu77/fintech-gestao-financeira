package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.MovimentoEntrada;
import br.com.fiap.fintech.dto.MovimentoSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.Categoria;
import br.com.fiap.fintech.model.Receita;
import br.com.fiap.fintech.model.TipoCategoria;
import br.com.fiap.fintech.repository.ReceitaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public ReceitaService(
        ReceitaRepository receitaRepository,
        CategoriaService categoriaService,
        UsuarioService usuarioService
    ) {
        this.receitaRepository = receitaRepository;
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    public Receita buscar(Long id, Long idUsuario) {
        return this.receitaRepository
            .findByIdAndUsuarioId(id, idUsuario)
            .orElseThrow(() -> new RegraException(HttpStatus.NOT_FOUND, "Receita não encontrada."));
    }

    public List<MovimentoSaida> listar(Long idUsuario) {
        return this.receitaRepository
            .findByUsuarioIdOrderByDataDescIdDesc(idUsuario)
            .stream()
            .map(MovimentoSaida::de)
            .toList();
    }

    public MovimentoSaida salvar(Long id, Long idUsuario, MovimentoEntrada dadosReceita) {
        Receita receita = id == null ? new Receita() : buscar(id, idUsuario);
        Categoria categoria = this.categoriaService.buscar(dadosReceita.categoriaId(), idUsuario);
        if (
            !categoria.possuiTipo(TipoCategoria.RECEITA) &&
            !categoria.possuiTipo(TipoCategoria.INVESTIMENTO)
        ) throw new RegraException(
            HttpStatus.BAD_REQUEST,
            "Tipo de categoria incompatível com receita."
        );
        receita.setCategoria(categoria);
        receita.setUsuario(this.usuarioService.buscar(idUsuario));
        receita.setDescricao(dadosReceita.descricao().strip());
        receita.setValor(dadosReceita.valor());
        receita.setData(dadosReceita.data());

        return MovimentoSaida.de(this.receitaRepository.save(receita));
    }

    public void excluir(Long id, Long idUsuario) {
        this.receitaRepository.delete(buscar(id, idUsuario));
    }
}
