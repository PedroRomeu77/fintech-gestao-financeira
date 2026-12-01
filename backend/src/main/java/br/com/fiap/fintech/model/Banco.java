package br.com.fiap.fintech.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "T_FIN_BANCO")
public class Banco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cd_banco")
    private Long idBanco;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cd_usuario")
    private Usuario usuario;

    @Column(name = "nm_banco", columnDefinition = "CHAR(10)", length = 10)
    private String nomeBanco;

    @Column(name = "sg_banco", columnDefinition = "CHAR(10)", length = 10)
    private String siglaBanco;

    @Column(name = "nr_cd_banco", columnDefinition = "CHAR(3)", length = 3)
    private String codigoBanco;

    @Column(name = "ds_tipo_conta", columnDefinition = "CHAR(30)", length = 30)
    private String tipoConta;

    // Este estado cadastral usa 1 para ativo e 0 para inativo no Oracle.
    @Column(name = "st_conexao", columnDefinition = "NUMBER(1)", nullable = false)
    private int conexaoAtiva = 0;

    @Column(name = "nr_conta", columnDefinition = "CHAR(15)", length = 15)
    private String numeroConta;

    @Column(name = "nr_agencia", columnDefinition = "CHAR(8)", length = 8)
    private String numeroAgencia;

    @OneToMany(mappedBy = "banco")
    private List<DividaExterna> dividasInformadas = new ArrayList<>();

    public void conectar() {
        conexaoAtiva = 1;
    }

    public void informarDividaExterna(DividaExterna divida) {
        if (divida != null && conexaoAtiva == 1) {
            divida.setBanco(this);
            dividasInformadas.add(divida);
        }
    }

    public Long getIdBanco() {
        return idBanco;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNomeBanco() {
        return texto(nomeBanco);
    }

    public void setNomeBanco(String nomeBanco) {
        this.nomeBanco = nomeBanco;
    }

    public String getSiglaBanco() {
        return texto(siglaBanco);
    }

    public void setSiglaBanco(String siglaBanco) {
        this.siglaBanco = siglaBanco;
    }

    public String getCodigoBanco() {
        return texto(codigoBanco);
    }

    public void setCodigoBanco(String codigoBanco) {
        this.codigoBanco = codigoBanco;
    }

    public String getTipoConta() {
        return texto(tipoConta);
    }

    public void setTipoConta(String tipoConta) {
        this.tipoConta = tipoConta;
    }

    public Boolean getConexaoAtiva() {
        return conexaoAtiva == 1;
    }

    public void setConexaoAtiva(Boolean conexaoAtiva) {
        this.conexaoAtiva = Boolean.TRUE.equals(conexaoAtiva) ? 1 : 0;
    }

    public String getNumeroConta() {
        return texto(numeroConta);
    }

    public void setNumeroConta(String numeroConta) {
        this.numeroConta = numeroConta;
    }

    public String getNumeroAgencia() {
        return texto(numeroAgencia);
    }

    public void setNumeroAgencia(String numeroAgencia) {
        this.numeroAgencia = numeroAgencia;
    }

    public Integer getQuantidadeDividasInformadas() {
        return dividasInformadas.size();
    }

    public List<DividaExterna> getDividasInformadas() {
        return new ArrayList<>(dividasInformadas);
    }

    private String texto(String textoRecebido) {
        return textoRecebido == null ? null : textoRecebido.stripTrailing();
    }
}
