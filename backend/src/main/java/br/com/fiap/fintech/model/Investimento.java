package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Preserva a tabela de investimento publicada no PDF da entrega. */
@Entity
@Table(name = "T_FIN_INVESTIMENTO")
public class Investimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_investimento")
    private Long idInvestimento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cd_usuario")
    private Usuario usuario;

    @Column(name = "nm_investimento", length = 50, columnDefinition = "CHAR(50)")
    private String nome;

    @Column(name = "ds_tipo_investimento", length = 30, columnDefinition = "CHAR(30)")
    private String tipo;

    @Column(name = "vl_investido", precision = 9, scale = 2)
    private BigDecimal valorInvestido;

    @Column(name = "dt_investimento")
    private LocalDate dataInvestimento;

    @Column(name = "pc_rentabilidade", precision = 7, scale = 4)
    private BigDecimal rentabilidade;

    @Column(name = "ds_observacao", length = 100, columnDefinition = "CHAR(100)")
    private String observacao;

    public Long getIdInvestimento() {
        return idInvestimento;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNome() {
        return texto(nome);
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipo() {
        return texto(tipo);
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValorInvestido() {
        return valorInvestido;
    }

    public void setValorInvestido(BigDecimal valor) {
        valorInvestido = valor;
    }

    public LocalDate getDataInvestimento() {
        return dataInvestimento;
    }

    public void setDataInvestimento(LocalDate data) {
        dataInvestimento = data;
    }

    public BigDecimal getRentabilidade() {
        return rentabilidade;
    }

    public void setRentabilidade(BigDecimal rentabilidade) {
        this.rentabilidade = rentabilidade;
    }

    public String getObservacao() {
        return texto(observacao);
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    private String texto(String valor) {
        return valor == null ? null : valor.stripTrailing();
    }
}
