package br.com.fiap.fintech.repository;

import br.com.fiap.fintech.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // TRIM mantém compatibilidade com as colunas CHAR lidas pelo DAO antigo.
    @Query("select usuario from Usuario usuario where lower(trim(usuario.email)) = lower(:email)")
    Optional<Usuario> findByEmail(String email);

    @Query(
        "select count(usuario) > 0 from Usuario usuario where lower(trim(usuario.email)) = lower(:email) and usuario.idUsuario <> :id"
    )
    boolean existsByEmailAndIdNot(String email, Long id);

    @Query(
        "select count(usuario) > 0 from Usuario usuario where trim(usuario.cpf) = :cpf and usuario.idUsuario <> :id"
    )
    boolean existsByCpfAndIdNot(String cpf, Long id);

    @Query(
        "select count(usuario) > 0 from Usuario usuario where lower(trim(usuario.email)) = lower(:email)"
    )
    boolean existsByEmail(String email);

    @Query("select count(usuario) > 0 from Usuario usuario where trim(usuario.cpf) = :cpf")
    boolean existsByCpf(String cpf);
}
