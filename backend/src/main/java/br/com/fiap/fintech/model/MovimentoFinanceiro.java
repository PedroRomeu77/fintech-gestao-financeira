package br.com.fiap.fintech.model;

import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Compartilha os relacionamentos e o contrato polimórfico entre receita e despesa. */
@MappedSuperclass
public abstract class MovimentoFinanceiro {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cd_usuario")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cd_categoria")
    private Categoria categoria;

    public abstract BigDecimal calcularImpactoSaldo();

    public abstract Long getId();

    public abstract void setId(Long id);

    public abstract BigDecimal getValor();

    public abstract void setValor(BigDecimal valor);

    public abstract LocalDate getData();

    public abstract void setData(LocalDate data);

    public abstract String getDescricao();

    public abstract void setDescricao(String descricao);

    public Long getIdUsuario() {
        return usuario == null ? null : usuario.getIdUsuario();
    }

    public void setIdUsuario(Long idUsuario) {
        if (idUsuario == null) {
            usuario = null;
            return;
        }
        usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
