package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.Banco;

public record BancoSaida(
    Long id,
    String nomeBanco,
    String siglaBanco,
    String codigoBanco,
    String tipoConta,
    Boolean conexaoAtiva,
    String numeroConta,
    String numeroAgencia
) {
    public static BancoSaida de(Banco banco) {
        return new BancoSaida(
            banco.getIdBanco(),
            banco.getNomeBanco(),
            banco.getSiglaBanco(),
            banco.getCodigoBanco(),
            banco.getTipoConta(),
            banco.getConexaoAtiva(),
            banco.getNumeroConta(),
            banco.getNumeroAgencia()
        );
    }
}
