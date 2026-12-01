package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.DividaExternaEntrada;
import br.com.fiap.fintech.dto.DividaExternaSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.DividaExterna;
import br.com.fiap.fintech.repository.DespesaRepository;
import br.com.fiap.fintech.repository.DividaExternaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class DividaExternaService {

    private final DividaExternaRepository dividaExternaRepository;
    private final BancoService bancoService;
    private final DespesaRepository despesaRepository;

    public DividaExternaService(
            DividaExternaRepository dividaExternaRepository,
            BancoService bancoService,
            DespesaRepository despesaRepository
    ) {
        this.dividaExternaRepository = dividaExternaRepository;
        this.bancoService = bancoService;
        this.despesaRepository = despesaRepository;
    }

    public DividaExterna buscar(Long id, Long idUsuario) {
        return this.dividaExternaRepository
                .findByIdDividaExternaAndBancoUsuarioIdUsuario(id, idUsuario)
                .orElseThrow(() -> new RegraException(HttpStatus.NOT_FOUND, "Dívida não encontrada."));
    }

    @Transactional(readOnly = true)
    public DividaExternaSaida consultar(Long id, Long idUsuario) {
        // Lê os dados do banco relacionado antes de encerrar a transação.
        return DividaExternaSaida.de(buscar(id, idUsuario));
    }

    public List<DividaExternaSaida> listar(Long idUsuario) {
        return this.dividaExternaRepository
                .findByBancoUsuarioIdUsuarioOrderByUltimaModificacaoDescIdDividaExternaDesc(idUsuario)
                .stream()
                .map(DividaExternaSaida::de)
                .toList();
    }

    public DividaExternaSaida salvar(Long id, Long idUsuario, DividaExternaEntrada dadosDivida) {
        DividaExterna divida = id == null ? new DividaExterna() : buscar(id, idUsuario);
        divida.setBanco(this.bancoService.buscar(dadosDivida.bancoId(), idUsuario));
        divida.setNome(dadosDivida.nome().strip());
        divida.setValor(dadosDivida.valor());
        divida.setQuitada(dadosDivida.quitada());
        divida.setUltimaModificacao(LocalDate.now());
        return DividaExternaSaida.de(this.dividaExternaRepository.save(divida));
    }

    public void excluir(Long id, Long idUsuario) {
        DividaExterna dividaExterna = buscar(id, idUsuario);
        if (this.despesaRepository.existsByIdDividaExterna(id)) throw new RegraException(
                HttpStatus.CONFLICT,
                "Remova o vínculo das despesas antes de excluir a dívida."
        );
        this.dividaExternaRepository.delete(dividaExterna);
    }
}
