package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.MovimentoEntrada;
import br.com.fiap.fintech.dto.MovimentoSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.Categoria;
import br.com.fiap.fintech.model.Despesa;
import br.com.fiap.fintech.model.TipoCategoria;
import br.com.fiap.fintech.repository.DespesaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;
    private final DividaExternaService dividaExternaService;

    public DespesaService(
        DespesaRepository despesaRepository,
        CategoriaService categoriaService,
        UsuarioService usuarioService,
        DividaExternaService dividaExternaService
    ) {
        this.despesaRepository = despesaRepository;
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
        this.dividaExternaService = dividaExternaService;
    }

    public Despesa buscar(Long id, Long idUsuario) {
        return this.despesaRepository
            .findByIdAndUsuarioId(id, idUsuario)
            .orElseThrow(() -> new RegraException(HttpStatus.NOT_FOUND, "Despesa não encontrada."));
    }

    public List<MovimentoSaida> listar(Long idUsuario) {
        return this.despesaRepository
            .findByUsuarioIdOrderByDataDescIdDesc(idUsuario)
            .stream()
            .map(MovimentoSaida::de)
            .toList();
    }

    public MovimentoSaida salvar(Long id, Long idUsuario, MovimentoEntrada dadosDespesa) {
        Despesa despesa = id == null ? new Despesa() : buscar(id, idUsuario);
        Categoria categoria = this.categoriaService.buscar(dadosDespesa.categoriaId(), idUsuario);
        if (!categoria.possuiTipo(TipoCategoria.DESPESA)) throw new RegraException(
            HttpStatus.BAD_REQUEST,
            "Tipo de categoria incompatível com despesa."
        );
        if (dadosDespesa.descricao().strip().length() > 50) throw new RegraException(
            HttpStatus.BAD_REQUEST,
            "A descrição da despesa deve ter até 50 caracteres."
        );
        if (dadosDespesa.idDividaExterna() != null) this.dividaExternaService.buscar(
            dadosDespesa.idDividaExterna(),
            idUsuario
        );
        despesa.setIdDividaExterna(dadosDespesa.idDividaExterna());
        despesa.setCategoria(categoria);
        despesa.setUsuario(this.usuarioService.buscar(idUsuario));
        despesa.setDescricao(dadosDespesa.descricao().strip());
        despesa.setValor(dadosDespesa.valor());
        despesa.setData(dadosDespesa.data());
        if (dadosDespesa.paga() == null) throw new RegraException(
            HttpStatus.BAD_REQUEST,
            "Informe a situação do pagamento."
        );
        despesa.setPaga(dadosDespesa.paga());
        return MovimentoSaida.de(this.despesaRepository.save(despesa));
    }

    public void excluir(Long id, Long idUsuario) {
        this.despesaRepository.delete(buscar(id, idUsuario));
    }
}
