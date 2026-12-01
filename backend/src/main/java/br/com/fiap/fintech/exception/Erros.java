package br.com.fiap.fintech.exception;

import br.com.fiap.fintech.dto.ErroValidacaoSaida;
import br.com.fiap.fintech.dto.MensagemSaida;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class Erros {

    private static final Logger log = LoggerFactory.getLogger(Erros.class);

    @ExceptionHandler(RegraException.class)
    ResponseEntity<?> regra(RegraException excecao) {
        return mensagem(excecao.getStatus(), excecao.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validacao(MethodArgumentNotValidException excecao) {
        var erros = excecao
            .getBindingResult()
            .getFieldErrors()
            .stream()
            .map(erroCampo -> erroCampo.getField() + ": " + erroCampo.getDefaultMessage())
            .toList();
        return ResponseEntity.badRequest()
            .contentType(MediaType.APPLICATION_JSON)
            .body(new ErroValidacaoSaida("Confira os campos informados.", erros));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
    })
    ResponseEntity<?> formato(Exception excecao) {
        return mensagem(HttpStatus.BAD_REQUEST, "Dados em formato inválido.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> conflito(Exception excecao) {
        return mensagem(HttpStatus.CONFLICT, "Registro duplicado ou vinculado a outros dados.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<MensagemSaida> tipoDeConteudo(HttpMediaTypeNotSupportedException excecao) {
        return mensagem(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Envie o corpo da requisição em application/json."
        );
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    ResponseEntity<MensagemSaida> formatoDaResposta(HttpMediaTypeNotAcceptableException excecao) {
        return mensagem(
            HttpStatus.NOT_ACCEPTABLE,
            "Esta API retorna respostas em application/json."
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<MensagemSaida> metodo(HttpRequestMethodNotSupportedException excecao) {
        HttpHeaders headers = new HttpHeaders();
        if (excecao.getSupportedHttpMethods() != null) headers.setAllow(
            excecao.getSupportedHttpMethods()
        );
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
            .headers(headers)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new MensagemSaida("Método HTTP não permitido para este endereço."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<MensagemSaida> endereco(NoResourceFoundException excecao) {
        return mensagem(HttpStatus.NOT_FOUND, "Endereço da API não encontrado.");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<MensagemSaida> inesperado(Exception excecao) {
        log.error("Falha inesperada ao processar a requisição.", excecao);
        return mensagem(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Não foi possível concluir a operação. Tente novamente."
        );
    }

    private ResponseEntity<MensagemSaida> mensagem(HttpStatus status, String texto) {
        return ResponseEntity.status(status)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new MensagemSaida(texto));
    }
}
