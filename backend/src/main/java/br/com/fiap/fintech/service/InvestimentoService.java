package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.InvestimentoEntrada;
import br.com.fiap.fintech.dto.InvestimentoSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.Investimento;
import br.com.fiap.fintech.repository.InvestimentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InvestimentoService {

    private final InvestimentoRepository investimentoRepository;
    private final UsuarioService usuarioService;

    public InvestimentoService(
        InvestimentoRepository investimentoRepository,
        UsuarioService usuarioService
    ) {
        this.investimentoRepository = investimentoRepository;
        this.usuarioService = usuarioService;
    }

    public Investimento buscar(Long id, Long idUsuario) {
        return this.investimentoRepository
            .findByIdInvestimentoAndUsuarioIdUsuario(id, idUsuario)
            .orElseThrow(() ->
                new RegraException(HttpStatus.NOT_FOUND, "Investimento não encontrado.")
            );
    }

    public List<InvestimentoSaida> listar(Long idUsuario) {
        return this.investimentoRepository
            .findByUsuarioIdUsuarioOrderByDataInvestimentoDescIdInvestimentoDesc(idUsuario)
            .stream()
            .map(InvestimentoSaida::de)
            .toList();
    }

    public InvestimentoSaida salvar(
        Long id,
        Long idUsuario,
        InvestimentoEntrada dadosInvestimento
    ) {
        Investimento investimento = id == null ? new Investimento() : buscar(id, idUsuario);
        investimento.setUsuario(this.usuarioService.buscar(idUsuario));
        investimento.setNome(dadosInvestimento.nome().strip());
        investimento.setTipo(dadosInvestimento.tipo().strip());
        investimento.setValorInvestido(dadosInvestimento.valorInvestido());
        investimento.setDataInvestimento(dadosInvestimento.dataInvestimento());
        investimento.setRentabilidade(dadosInvestimento.rentabilidade());
        investimento.setObservacao(dadosInvestimento.observacao());
        return InvestimentoSaida.de(this.investimentoRepository.save(investimento));
    }

    public void excluir(Long id, Long idUsuario) {
        this.investimentoRepository.delete(buscar(id, idUsuario));
    }
}
