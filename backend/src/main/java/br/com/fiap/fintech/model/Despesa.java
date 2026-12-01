package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "T_DESPESA")
public class Despesa extends MovimentoFinanceiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_despesa")
    private Long id;

    @Column(name = "vl_despesa", precision = 9, scale = 2)
    private BigDecimal valor;

    @Column(name = "dt_despesa")
    private LocalDate data;

    @Column(name = "ds_observacao", length = 50, columnDefinition = "CHAR(50)")
    private String descricao;

    // O Oracle guarda 1 para paga e 0 para pendente.
    @Column(name = "st_pagamento", columnDefinition = "NUMBER(1)", nullable = false)
    private int paga = 0;

    @Column(name = "cd_divida_ext")
    private Long idDividaExterna;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cd_divida_ext", insertable = false, updatable = false)
    private DividaExterna dividaExterna;

    public Boolean getPaga() {
        return paga == 1;
    }

    public boolean isPaga() {
        return paga == 1;
    }

    public void setPaga(Boolean paga) {
        this.paga = Boolean.TRUE.equals(paga) ? 1 : 0;
    }

    public void marcarComoPaga() {
        paga = 1;
    }

    public Long getIdDividaExterna() {
        return idDividaExterna;
    }

    public void setIdDividaExterna(Long idDividaExterna) {
        this.idDividaExterna = idDividaExterna;
    }

    public DividaExterna getDividaExterna() {
        return dividaExterna;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public BigDecimal getValor() {
        return valor;
    }

    @Override
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    @Override
    public LocalDate getData() {
        return data;
    }

    @Override
    public void setData(LocalDate data) {
        this.data = data;
    }

    @Override
    public String getDescricao() {
        return descricao == null ? null : descricao.stripTrailing();
    }

    @Override
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public BigDecimal calcularImpactoSaldo() {
        return getValor().negate();
    }
}
