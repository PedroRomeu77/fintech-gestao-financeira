package br.com.fiap.fintech.repository;

import br.com.fiap.fintech.model.Investimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvestimentoRepository extends JpaRepository<Investimento, Long> {
    List<Investimento> findByUsuarioIdUsuarioOrderByDataInvestimentoDescIdInvestimentoDesc(
        Long idUsuario
    );

    Optional<Investimento> findByIdInvestimentoAndUsuarioIdUsuario(Long id, Long idUsuario);

    boolean existsByUsuarioIdUsuario(Long idUsuario);
}
