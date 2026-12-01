package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(name = "T_FIN_CATEGORIA")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_categoria")
    private Long idCategoria;

    @Column(name = "nm_categoria", length = 10, columnDefinition = "CHAR(10)")
    private String nome;

    // Continua String: registros antigos podem conter tipos personalizados.
    @Column(name = "ds_tipo_categoria", length = 50, columnDefinition = "CHAR(50)")
    private String tipo;

    public Categoria() {}

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Long getId() {
        return idCategoria;
    }

    public String getNome() {
        return nome == null ? null : nome.stripTrailing();
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipo() {
        return tipo == null ? null : tipo.stripTrailing();
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setTipo(TipoCategoria tipo) {
        this.tipo = tipo.name();
    }

    public boolean possuiTipo(TipoCategoria tipoEsperado) {
        return (
            getTipo() != null &&
            getTipo().strip().toUpperCase(Locale.ROOT).equals(tipoEsperado.name())
        );
    }

    @Override
    public String toString() {
        return getNome() + " (" + getTipo() + ")";
    }
}
