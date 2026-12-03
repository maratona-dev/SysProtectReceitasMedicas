package com.sysprotect.receitasmedicas.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.sysprotect.receitasmedicas.dto.response.ErroResponseDto;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDto> tratarRegistroNaoEncontrado(
            RegistroNaoEncontradoException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage(
                ex.getMessageKey(),
                ex.getArgs(),
                locale
        );

        return buildResponse(HttpStatus.NOT_FOUND, mensagem);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErroResponseDto> tratarRegraDeNegocio(
            RegraDeNegocioException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage(
                ex.getMessageKey(),
                ex.getArgs(),
                locale
        );

        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDto> tratarErroValidacao(
            MethodArgumentNotValidException ex,
            Locale locale) {

        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.groupingBy(
                        erro -> erro.getField(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ))
                .entrySet()
                .stream()
                .map(entry -> {
                    var erros = entry.getValue();
                    var erroNotBlank = erros.stream()
                            .filter(erro -> "NotBlank".equals(erro.getCode()))
                            .findFirst();
                    var erro = erroNotBlank.orElse(erros.get(0));
                    return erro.getField() + ": " + messageSource.getMessage(erro, locale);
                })
                .collect(Collectors.joining("; "));

        if (mensagem.isEmpty()) {
            mensagem = messageSource.getMessage("error.validation", null, locale);
        }

        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroResponseDto> tratarConstraintViolation(
            ConstraintViolationException ex,
            Locale locale) {

        String mensagem = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));

        if (mensagem.isEmpty()) {
            mensagem = messageSource.getMessage("error.validation", null, locale);
        }

        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResponseDto> tratarHandlerMethodValidation(
            HandlerMethodValidationException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage("error.validation", null, locale);
        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponseDto> tratarParametroAusente(
            MissingServletRequestParameterException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage(
                "error.parameter.missing",
                new Object[]{ex.getParameterName()},
                locale
        );

        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDto> tratarErroJsonInvalido(
            HttpMessageNotReadableException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage("error.json.invalid", null, locale);
        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDto> tratarErroTipoParametro(
            MethodArgumentTypeMismatchException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage(
                "error.parameter.invalid",
                new Object[]{ex.getName(), ex.getValue()},
                locale
        );

        return buildResponse(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroResponseDto> tratarErroAutenticacao(
            AuthenticationException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage("error.unauthorized", null, locale);
        return buildResponse(HttpStatus.UNAUTHORIZED, mensagem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponseDto> tratarAcessoNegado(
            AccessDeniedException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage("error.access.denied", null, locale);
        return buildResponse(HttpStatus.FORBIDDEN, mensagem);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponseDto> tratarMetodoNaoSuportado(
            HttpRequestMethodNotSupportedException ex,
            Locale locale) {

        String mensagem = messageSource.getMessage(
                "error.method.not.supported",
                new Object[]{ex.getMethod()},
                locale
        );

        return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, mensagem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponseDto> tratarViolacaoIntegridade(
            DataIntegrityViolationException ex,
            Locale locale) {

        log.warn("Violação de integridade de dados: {}", ex.getMostSpecificCause().getMessage());
        String mensagem = messageSource.getMessage("error.data.integrity", null, locale);
        return buildResponse(HttpStatus.CONFLICT, mensagem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDto> tratarErroInesperado(
            Exception ex,
            Locale locale) {

        log.error("Erro inesperado ao processar requisição", ex);
        String mensagem = messageSource.getMessage("error.internal", null, locale);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, mensagem);
    }

    private ResponseEntity<ErroResponseDto> buildResponse(HttpStatus status, String mensagem) {
        ErroResponseDto erro = new ErroResponseDto(
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                Instant.now()
        );
        return ResponseEntity.status(status).body(erro);
    }
}
