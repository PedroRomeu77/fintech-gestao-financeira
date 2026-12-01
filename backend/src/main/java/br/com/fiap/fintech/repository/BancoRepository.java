package br.com.fiap.fintech.repository;

import br.com.fiap.fintech.model.Banco;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BancoRepository extends JpaRepository<Banco, Long> {
    List<Banco> findByUsuarioIdUsuarioOrderByNomeBancoAsc(Long idUsuario);

    Optional<Banco> findByIdBancoAndUsuarioIdUsuario(Long id, Long idUsuario);

    boolean existsByUsuarioIdUsuario(Long idUsuario);
}
