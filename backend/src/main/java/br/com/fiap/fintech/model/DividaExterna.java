package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** No MER, dívida tem tabela própria e não compartilha uma PK com despesa. */
@Entity
@Table(name = "T_FIN_DIVIDA_EXT")
public class DividaExterna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_divida_ext")
    private Long idDividaExterna;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cd_banco")
    private Banco banco;

    @Column(name = "nm_divida", length = 50, columnDefinition = "CHAR(50)")
    private String nome;

    @Column(name = "vl_divida", precision = 9, scale = 2)
    private BigDecimal valor;

    // O Oracle guarda 1 para quitada e 0 para pendente.
    @Column(name = "fl_quitada", columnDefinition = "NUMBER(1)", nullable = false)
    private int quitada = 0;

    @Column(name = "dt_ultima_modificacao")
    private LocalDate ultimaModificacao = LocalDate.now();

    public boolean quitar() {
        if (quitada == 1) return false;
        quitada = 1;
        ultimaModificacao = LocalDate.now();
        return true;
    }

    public BigDecimal calcularImpactoSaldo() {
        return quitada == 1 ? valor.negate() : BigDecimal.ZERO;
    }

    public Long getIdDividaExterna() {
        return idDividaExterna;
    }

    public Banco getBanco() {
        return banco;
    }

    public void setBanco(Banco banco) {
        this.banco = banco;
    }

    public String getNome() {
        return nome == null ? null : nome.stripTrailing();
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Boolean getQuitada() {
        return quitada == 1;
    }

    public void setQuitada(Boolean quitada) {
        this.quitada = Boolean.TRUE.equals(quitada) ? 1 : 0;
    }

    public LocalDate getUltimaModificacao() {
        return ultimaModificacao;
    }

    public void setUltimaModificacao(LocalDate data) {
        ultimaModificacao = data;
    }
}
