package com.sysprotect.receitasmedicas.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.core.MethodParameter;
import org.springframework.context.MessageSourceResolvable;

import com.sysprotect.receitasmedicas.dto.response.ErroResponseDto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Test
    @DisplayName("tratarErroValidacao prioriza NotBlank e agrupa erros por campo")
    void tratarErroValidacaoComErrosDeCampo() throws Exception {
        // Arrange
        MethodParameter parameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", UUID.class), -1);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "nome", null, false,
                new String[]{"Size"}, null, "Tamanho inválido"));
        bindingResult.addError(new FieldError("request", "nome", null, false,
                new String[]{"NotBlank"}, null, "Campo obrigatório"));
        bindingResult.addError(new FieldError("request", "cpf", null, false,
                new String[]{"Pattern"}, null, "Formato inválido"));
        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);
        when(messageSource.getMessage(any(MessageSourceResolvable.class), eq(Locale.ROOT)))
                .thenReturn("mensagem de validação");

        // Act
        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroValidacao(exception, Locale.ROOT);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem())
                .contains("nome: mensagem de validação")
                .contains("cpf: mensagem de validação");
    }

    @Test
    @DisplayName("tratarErroValidacao usa mensagem genérica quando não há erros de campo")
    void tratarErroValidacaoSemErrosDeCampo() throws Exception {
        // Arrange
        MethodParameter parameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", UUID.class), -1);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);
        when(messageSource.getMessage(eq("error.validation"), eq(null), eq(Locale.ROOT)))
                .thenReturn("Dados inválidos");

        // Act
        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroValidacao(exception, Locale.ROOT);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).isEqualTo("Dados inválidos");
    }

    @Test
    @DisplayName("tratarRegistroNaoEncontrado retorna 404")
    void deveRetornarNotFoundQuandoRegistroNaoEncontrado() {
        RegistroNaoEncontradoException ex = new RegistroNaoEncontradoException(
                "tipoFraude.notfound", UUID.randomUUID());
        when(messageSource.getMessage(eq("tipoFraude.notfound"), any(), any(Locale.class)))
                .thenReturn("Tipo fraude nao encontrado");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarRegistroNaoEncontrado(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(response.getBody().mensagem()).isEqualTo("Tipo fraude nao encontrado");
    }

    @Test
    @DisplayName("tratarRegraDeNegocio retorna 400")
    void deveRetornarBadRequestQuandoRegraDeNegocioViolada() {
        RegraDeNegocioException ex = new RegraDeNegocioException(
                "paciente.cpf.duplicado", "123");
        when(messageSource.getMessage(eq("paciente.cpf.duplicado"), any(), any(Locale.class)))
                .thenReturn("CPF duplicado");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarRegraDeNegocio(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("tratarErroValidacao prioriza erro NotBlank por campo e retorna 400")
    void deveRetornarBadRequestQuandoValidacaoDeCamposFalhar() throws Exception {
        MethodParameter parameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", UUID.class), 0);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "paciente");
        bindingResult.addError(new FieldError("paciente", "nome", "tamanho invalido"));
        bindingResult.addError(new FieldError("paciente", "nome", null, false,
                new String[]{"NotBlank"}, null, "nao pode estar em branco"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);
        when(messageSource.getMessage(any(FieldError.class), any(Locale.class)))
                .thenReturn("nao pode estar em branco");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroValidacao(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).isEqualTo("nome: nao pode estar em branco");
    }

    @Test
    @DisplayName("tratarErroValidacao sem field errors usa mensagem padrao")
    void deveRetornarMensagemPadraoQuandoNaoHouverFieldErrors() throws Exception {
        MethodParameter parameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", UUID.class), 0);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "paciente");
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);
        when(messageSource.getMessage(eq("error.validation"), any(), any(Locale.class)))
                .thenReturn("Erro de validacao");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroValidacao(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).isEqualTo("Erro de validacao");
    }

    @Test
    @DisplayName("tratarConstraintViolation retorna 400")
    void deveRetornarBadRequestQuandoConstraintViolation() {
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("cpf");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("invalido");

        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarConstraintViolation(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).contains("cpf: invalido");
    }

    @Test
    @DisplayName("tratarConstraintViolation vazio usa mensagem padrao")
    void deveRetornarMensagemPadraoQuandoConstraintViolationVazio() {
        ConstraintViolationException ex = new ConstraintViolationException(Set.of());
        when(messageSource.getMessage(eq("error.validation"), any(), any(Locale.class)))
                .thenReturn("Erro de validacao");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarConstraintViolation(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).isEqualTo("Erro de validacao");
    }

    @Test
    @DisplayName("tratarHandlerMethodValidation retorna 400")
    void deveRetornarBadRequestQuandoHandlerMethodValidation() {
        HandlerMethodValidationException ex = mock(HandlerMethodValidationException.class);
        when(messageSource.getMessage(eq("error.validation"), any(), any(Locale.class)))
                .thenReturn("Erro de validacao");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarHandlerMethodValidation(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).isEqualTo("Erro de validacao");
    }

    @Test
    @DisplayName("tratarParametroAusente retorna 400")
    void deveRetornarBadRequestQuandoParametroObrigatorioAusente() {
        MissingServletRequestParameterException ex =
                new MissingServletRequestParameterException("page", "int");
        when(messageSource.getMessage(eq("error.parameter.missing"), any(), any(Locale.class)))
                .thenReturn("Parametro ausente");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarParametroAusente(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mensagem()).isEqualTo("Parametro ausente");
    }

    @Test
    @DisplayName("tratarErroJsonInvalido retorna 400")
    void deveRetornarBadRequestQuandoJsonInvalido() {
        HttpInputMessage inputMessage = mock(HttpInputMessage.class);
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException(
                "JSON invalido", inputMessage);
        when(messageSource.getMessage(eq("error.json.invalid"), any(), any(Locale.class)))
                .thenReturn("JSON invalido");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroJsonInvalido(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("tratarErroTipoParametro retorna 400")
    void deveRetornarBadRequestQuandoTipoParametroInvalido() throws Exception {
        MethodParameter parameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyMethod", UUID.class), 0);
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
                "abc", UUID.class, "id", parameter, null);
        when(messageSource.getMessage(eq("error.parameter.invalid"), any(), any(Locale.class)))
                .thenReturn("Parametro invalido");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroTipoParametro(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("tratarErroAutenticacao retorna 401")
    void deveRetornarUnauthorizedQuandoErroAutenticacao() {
        BadCredentialsException ex = new BadCredentialsException("Bad credentials");
        when(messageSource.getMessage(eq("error.unauthorized"), any(), any(Locale.class)))
                .thenReturn("Nao autorizado");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroAutenticacao(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    @DisplayName("tratarAcessoNegado retorna 403")
    void deveRetornarForbiddenQuandoAcessoNegado() {
        AccessDeniedException ex = new AccessDeniedException("Denied");
        when(messageSource.getMessage(eq("error.access.denied"), any(), any(Locale.class)))
                .thenReturn("Acesso negado");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarAcessoNegado(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }

    @SuppressWarnings("unused")
    private void dummyMethod(UUID id) {
    }

    @Test
    @DisplayName("tratarMetodoNaoSuportado retorna 405")
    void deveRetornarMethodNotAllowedQuandoMetodoNaoSuportado() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("DELETE");
        when(messageSource.getMessage(eq("error.method.not.supported"), any(), any(Locale.class)))
                .thenReturn("Metodo nao suportado");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarMetodoNaoSuportado(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED.value());
    }

    @Test
    @DisplayName("tratarViolacaoIntegridade retorna 409")
    void deveRetornarConflictQuandoViolacaoIntegridade() {
        DataIntegrityViolationException ex = new DataIntegrityViolationException("violation");
        when(messageSource.getMessage(eq("error.data.integrity"), any(), any(Locale.class)))
                .thenReturn("Integridade violada");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarViolacaoIntegridade(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.CONFLICT.value());
    }

    @Test
    @DisplayName("tratarErroInesperado retorna 500")
    void deveRetornarInternalServerErrorQuandoErroInesperado() {
        Exception ex = new Exception("erro inesperado");
        when(messageSource.getMessage(eq("error.internal"), any(), any(Locale.class)))
                .thenReturn("Erro interno");

        ResponseEntity<ErroResponseDto> response = exceptionHandler
                .tratarErroInesperado(ex, Locale.ROOT);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
    }
}
