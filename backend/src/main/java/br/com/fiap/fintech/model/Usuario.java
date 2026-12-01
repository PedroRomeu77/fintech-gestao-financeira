package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Evolução do model.Usuario original; os nomes físicos continuam os mesmos. */
@Entity
@Table(name = "T_FIN_USUARIO")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_usuario")
    private Long idUsuario;

    @Column(name = "nm_usuario", length = 100, columnDefinition = "CHAR(100)")
    private String nome;

    @Column(name = "nr_cpf", length = 15, columnDefinition = "CHAR(15)")
    private String cpf;

    @Column(name = "ds_email", length = 35, columnDefinition = "CHAR(35)")
    private String email;

    @Column(name = "ds_senha_hash", length = 100, columnDefinition = "CHAR(100)")
    private String senha;

    // O Oracle guarda 1 para ativo e 0 para inativo.
    @Column(name = "fl_ativo", columnDefinition = "NUMBER(1)", nullable = false)
    private int ativo = 1;

    @Column(name = "dt_cadastro", nullable = false, updatable = false)
    private java.time.LocalDate dataCadastro = java.time.LocalDate.now();

    // Saldo e lista eram calculados no modelo anterior; não inventamos colunas.
    @Transient
    private BigDecimal saldo = BigDecimal.ZERO;

    @Transient
    private final List<MovimentoFinanceiro> movimentos = new ArrayList<>();

    public Usuario() {}

    public void aplicarMovimento(MovimentoFinanceiro movimento) {
        if (movimento == null) return;
        saldo = saldo.add(movimento.calcularImpactoSaldo());
        movimentos.add(movimento);
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    // O DTO mantém o campo "id" consumido pelo React.
    public Long getId() {
        return idUsuario;
    }

    public String getNome() {
        return texto(nome);
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return texto(cpf);
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return texto(email);
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return texto(senha);
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getSenhaHash() {
        return getSenha();
    }

    public void setSenhaHash(String senha) {
        setSenha(senha);
    }

    public java.time.LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public Boolean getAtivo() {
        return ativo == 1;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = Boolean.TRUE.equals(ativo) ? 1 : 0;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public Integer getQuantidadeMovimentos() {
        return movimentos.size();
    }

    public List<MovimentoFinanceiro> getMovimentos() {
        return new ArrayList<>(movimentos);
    }

    private String texto(String valor) {
        return valor == null ? null : valor.stripTrailing();
    }
}
