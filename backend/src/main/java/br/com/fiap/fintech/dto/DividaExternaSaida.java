package br.com.fiap.fintech.dto;

import br.com.fiap.fintech.model.DividaExterna;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DividaExternaSaida(
    Long id,
    Long bancoId,
    String nomeBanco,
    String nome,
    BigDecimal valor,
    Boolean quitada,
    LocalDate ultimaModificacao
) {
    public static DividaExternaSaida de(DividaExterna dividaExterna) {
        return new DividaExternaSaida(
            dividaExterna.getIdDividaExterna(),
            dividaExterna.getBanco().getIdBanco(),
            dividaExterna.getBanco().getNomeBanco(),
            dividaExterna.getNome(),
            dividaExterna.getValor(),
            dividaExterna.getQuitada(),
            dividaExterna.getUltimaModificacao()
        );
    }
}
