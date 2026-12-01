package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "T_RECEITA")
public class Receita extends MovimentoFinanceiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_receita")
    private Long id;

    @Column(name = "vl_receita", precision = 9, scale = 2)
    private BigDecimal valor;

    @Column(name = "dt_receita")
    private LocalDate data;

    @Column(name = "ds_observacao", length = 100, columnDefinition = "CHAR(100)")
    private String descricao;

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
        return getValor();
    }
}
