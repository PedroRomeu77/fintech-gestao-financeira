package br.com.fiap.fintech.repository;

import br.com.fiap.fintech.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {
    @Query(
        "select despesa from Despesa despesa join fetch despesa.categoria where despesa.usuario.idUsuario = :usuarioId order by despesa.data desc, despesa.id desc"
    )
    List<Despesa> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);

    @Query(
        "select despesa from Despesa despesa join fetch despesa.categoria where despesa.id = :id and despesa.usuario.idUsuario = :usuarioId"
    )
    Optional<Despesa> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query(
        "select count(despesa) > 0 from Despesa despesa where despesa.categoria.idCategoria = :categoriaId"
    )
    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByUsuarioIdUsuario(Long idUsuario);
    boolean existsByIdDividaExterna(Long idDividaExterna);
}
