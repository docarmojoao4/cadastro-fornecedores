package br.fatec.ecommerce.controller;

import br.fatec.ecommerce.exception.NaoEncontradoException;
import br.fatec.ecommerce.exception.RegraNegocioException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converte exceções em respostas JSON no formato {"erros": [...]}. */
@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, List<String>>> regraNegocio(RegraNegocioException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("erros", e.getErros()));
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<Map<String, List<String>>> naoEncontrado(NaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erros", List.of(e.getMessage())));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, List<String>>> integridade(DataIntegrityViolationException e) {
        String causa = e.getMostSpecificCause().getMessage();
        log.error("Violação de integridade: {}", causa, e);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("erros", List.of("Violação de integridade no banco: " + causa)));
    }
}
