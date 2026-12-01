package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.BancoEntrada;
import br.com.fiap.fintech.dto.BancoSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.Banco;
import br.com.fiap.fintech.repository.BancoRepository;
import br.com.fiap.fintech.repository.DividaExternaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BancoService {

    private final BancoRepository bancoRepository;
    private final UsuarioService usuarioService;
    private final DividaExternaRepository dividaExternaRepository;

    public BancoService(
        BancoRepository bancoRepository,
        UsuarioService usuarioService,
        DividaExternaRepository dividaExternaRepository
    ) {
        this.bancoRepository = bancoRepository;
        this.usuarioService = usuarioService;
        this.dividaExternaRepository = dividaExternaRepository;
    }

    public Banco buscar(Long id, Long idUsuario) {
        return this.bancoRepository
            .findByIdBancoAndUsuarioIdUsuario(id, idUsuario)
            .orElseThrow(() -> new RegraException(HttpStatus.NOT_FOUND, "Banco não encontrado."));
    }

    public List<BancoSaida> listar(Long idUsuario) {
        return this.bancoRepository
            .findByUsuarioIdUsuarioOrderByNomeBancoAsc(idUsuario)
            .stream()
            .map(BancoSaida::de)
            .toList();
    }

    public BancoSaida salvar(Long id, Long idUsuario, BancoEntrada dadosBanco) {
        Banco banco = id == null ? new Banco() : buscar(id, idUsuario);
        banco.setUsuario(this.usuarioService.buscar(idUsuario));
        banco.setNomeBanco(dadosBanco.nomeBanco().strip());
        banco.setSiglaBanco(dadosBanco.siglaBanco());
        banco.setCodigoBanco(dadosBanco.codigoBanco());
        banco.setTipoConta(dadosBanco.tipoConta());
        banco.setConexaoAtiva(dadosBanco.conexaoAtiva());
        banco.setNumeroConta(dadosBanco.numeroConta().strip());
        banco.setNumeroAgencia(dadosBanco.numeroAgencia().strip());
        return BancoSaida.de(this.bancoRepository.save(banco));
    }

    public void excluir(Long id, Long idUsuario) {
        Banco banco = buscar(id, idUsuario);
        if (this.dividaExternaRepository.existsByBancoIdBanco(id)) throw new RegraException(
            HttpStatus.CONFLICT,
            "Remova as dívidas vinculadas antes de excluir o banco."
        );
        this.bancoRepository.delete(banco);
    }
}
