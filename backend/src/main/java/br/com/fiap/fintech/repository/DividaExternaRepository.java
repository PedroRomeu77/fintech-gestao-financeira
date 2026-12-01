package br.com.fiap.fintech.repository;

import br.com.fiap.fintech.model.DividaExterna;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DividaExternaRepository extends JpaRepository<DividaExterna, Long> {
    List<DividaExterna> findByBancoUsuarioIdUsuarioOrderByUltimaModificacaoDescIdDividaExternaDesc(
        Long idUsuario
    );

    Optional<DividaExterna> findByIdDividaExternaAndBancoUsuarioIdUsuario(Long id, Long idUsuario);

    boolean existsByBancoIdBanco(Long banco);
}
