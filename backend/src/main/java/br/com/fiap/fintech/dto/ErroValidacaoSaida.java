package br.com.fiap.fintech.dto;

import java.util.List;

public record ErroValidacaoSaida(String mensagem, List<String> erros) {}
