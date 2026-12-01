package br.com.fiap.fintech.service;

import br.com.fiap.fintech.dto.LoginEntrada;
import br.com.fiap.fintech.dto.UsuarioEntrada;
import br.com.fiap.fintech.dto.UsuarioSaida;
import br.com.fiap.fintech.exception.RegraException;
import br.com.fiap.fintech.model.Login;
import br.com.fiap.fintech.model.Usuario;
import br.com.fiap.fintech.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final Senhas senhas;
    private final ReceitaRepository receitaRepository;
    private final DespesaRepository despesaRepository;
    private final BancoRepository bancoRepository;
    private final InvestimentoRepository investimentoRepository;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        Senhas senhas,
        ReceitaRepository receitaRepository,
        DespesaRepository despesaRepository,
        BancoRepository bancoRepository,
        InvestimentoRepository investimentoRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.senhas = senhas;
        this.receitaRepository = receitaRepository;
        this.despesaRepository = despesaRepository;
        this.bancoRepository = bancoRepository;
        this.investimentoRepository = investimentoRepository;
    }

    public Usuario buscar(Long id) {
        return this.usuarioRepository
            .findById(id)
            .orElseThrow(() -> new RegraException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    public UsuarioSaida criar(UsuarioEntrada dadosUsuario) {
        String email = dadosUsuario.email().strip().toLowerCase(Locale.ROOT);
        if (
            this.usuarioRepository.existsByEmail(email) ||
            this.usuarioRepository.existsByCpf(dadosUsuario.cpf())
        ) throw new RegraException(HttpStatus.CONFLICT, "E-mail ou CPF já cadastrado.");
        validarSenha(dadosUsuario.senha());
        Usuario usuario = new Usuario();
        preencher(usuario, dadosUsuario);
        usuario.setSenhaHash(senhas.gerar(dadosUsuario.senha()));
        return UsuarioSaida.de(this.usuarioRepository.save(usuario));
    }

    public UsuarioSaida atualizar(Long id, UsuarioEntrada dadosUsuario) {
        Usuario usuario = buscar(id);
        if (
            this.usuarioRepository.existsByEmailAndIdNot(
                dadosUsuario.email().strip().toLowerCase(Locale.ROOT),
                id
            ) ||
            this.usuarioRepository.existsByCpfAndIdNot(dadosUsuario.cpf(), id)
        ) throw new RegraException(HttpStatus.CONFLICT, "E-mail ou CPF já cadastrado.");
        preencher(usuario, dadosUsuario);
        if (dadosUsuario.senha() != null && !dadosUsuario.senha().isBlank()) {
            validarSenha(dadosUsuario.senha());
            usuario.setSenhaHash(senhas.gerar(dadosUsuario.senha()));
        }
        return UsuarioSaida.de(this.usuarioRepository.save(usuario));
    }

    public void excluir(Long id) {
        if (
            this.receitaRepository.existsByUsuarioIdUsuario(id) ||
            this.despesaRepository.existsByUsuarioIdUsuario(id) ||
            this.bancoRepository.existsByUsuarioIdUsuario(id) ||
            this.investimentoRepository.existsByUsuarioIdUsuario(id)
        ) throw new RegraException(
            HttpStatus.CONFLICT,
            "Remova seus movimentos, investimentos e bancos antes de excluir a conta."
        );
        this.usuarioRepository.delete(buscar(id));
    }

    public UsuarioSaida autenticar(LoginEntrada dadosLogin) {
        Usuario usuario = this.usuarioRepository
            .findByEmail(dadosLogin.email().strip().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> invalido());
        if (
            !new Login(
                dadosLogin.email().strip().toLowerCase(Locale.ROOT),
                dadosLogin.senha()
            ).autenticar(usuario, senhas::conferir)
        ) throw invalido();
        return UsuarioSaida.de(usuario);
    }

    private RegraException invalido() {
        return new RegraException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos.");
    }

    private void validarSenha(String senha) {
        if (senha == null || senha.length() < 8 || senha.length() > 100) throw new RegraException(
            HttpStatus.BAD_REQUEST,
            "A senha precisa ter de 8 a 100 caracteres."
        );
    }

    private void preencher(Usuario usuario, UsuarioEntrada dadosUsuario) {
        usuario.setNome(dadosUsuario.nome().strip());
        usuario.setCpf(dadosUsuario.cpf());
        usuario.setEmail(dadosUsuario.email().strip().toLowerCase(Locale.ROOT));
    }
}
