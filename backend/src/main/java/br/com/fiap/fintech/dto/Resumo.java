package br.com.fiap.fintech.dto;

import java.math.BigDecimal;

public record Resumo(
    BigDecimal receitas,
    BigDecimal despesas,
    BigDecimal pendentes,
    BigDecimal investimentos,
    BigDecimal saldo
) {}
