package br.com.fiap.fintech.repository;

import br.com.fiap.fintech.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReceitaRepository extends JpaRepository<Receita, Long> {
    @Query(
        "select receita from Receita receita join fetch receita.categoria where receita.usuario.idUsuario = :usuarioId order by receita.data desc, receita.id desc"
    )
    List<Receita> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);

    @Query(
        "select receita from Receita receita join fetch receita.categoria where receita.id = :id and receita.usuario.idUsuario = :usuarioId"
    )
    Optional<Receita> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query(
        "select count(receita) > 0 from Receita receita where receita.categoria.idCategoria = :categoriaId"
    )
    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByUsuarioIdUsuario(Long idUsuario);
}
