package com.banco.cuenta.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias para GlobalExceptionHandler
 * Utiliza JUnit 5, Mockito y AssertJ
 */
@DisplayName("Pruebas del Manejador Global de Excepciones")
class GlobalExceptionHandlerTest {
    
    private GlobalExceptionHandler exceptionHandler;
    
    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }
    
    @Test
    @DisplayName("Debería manejar errores de validación")
    void deberiaManejarErroresDeValidacion() {
        // Given
        BindingResult bindingResult = mock(BindingResult.class);
        List<FieldError> fieldErrors = new ArrayList<>();
        fieldErrors.add(new FieldError("cuentaDTO", "clienteId", "El ID del cliente es obligatorio"));
        fieldErrors.add(new FieldError("cuentaDTO", "saldo", "El saldo no puede ser negativo"));
        
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);
        
        WebExchangeBindException ex = mock(WebExchangeBindException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleValidationErrors(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.BAD_REQUEST.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Error de validación");
                    assertThat(response.getBody().get("message")).isNotNull();
                    String message = (String) response.getBody().get("message");
                    assertThat(message).contains("clienteId");
                    assertThat(message).contains("saldo");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar CuentaNotFoundException")
    void deberiaManejarCuentaNotFoundException() {
        // Given
        CuentaNotFoundException ex = new CuentaNotFoundException("Cuenta no encontrada con ID: 999");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleCuentaNotFound(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.NOT_FOUND.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Cuenta no encontrada");
                    assertThat(response.getBody().get("message")).isEqualTo("Cuenta no encontrada con ID: 999");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar CuentaDuplicadaException")
    void deberiaManejarCuentaDuplicadaException() {
        // Given
        CuentaDuplicadaException ex = new CuentaDuplicadaException("Ya existe una cuenta con el número: CUENTA001");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleCuentaDuplicada(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.CONFLICT.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Cuenta duplicada");
                    assertThat(response.getBody().get("message")).isEqualTo("Ya existe una cuenta con el número: CUENTA001");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar ClienteNoEncontradoException")
    void deberiaManejarClienteNoEncontradoException() {
        // Given
        ClienteNoEncontradoException ex = new ClienteNoEncontradoException("Cliente no encontrado con ID: 999");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleClienteNoEncontrado(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.BAD_REQUEST.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Cliente no encontrado");
                    assertThat(response.getBody().get("message")).isEqualTo("Cliente no encontrado con ID: 999");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar SaldoInsuficienteException")
    void deberiaManejarSaldoInsuficienteException() {
        // Given
        SaldoInsuficienteException ex = new SaldoInsuficienteException("Saldo insuficiente. Saldo actual: 100.00, monto solicitado: 500.00");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleSaldoInsuficiente(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.BAD_REQUEST.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Saldo insuficiente");
                    assertThat(response.getBody().get("message")).isEqualTo("Saldo insuficiente. Saldo actual: 100.00, monto solicitado: 500.00");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar excepciones genéricas")
    void deberiaManejarExcepcionesGenericas() {
        // Given
        RuntimeException ex = new RuntimeException("Error inesperado");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleGenericException(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Error interno del servidor");
                    assertThat(response.getBody().get("message")).isEqualTo("Error inesperado");
                    assertThat(response.getBody().get("type")).isEqualTo("RuntimeException");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar excepciones genéricas sin mensaje")
    void deberiaManejarExcepcionesGenericasSinMensaje() {
        // Given
        RuntimeException ex = new RuntimeException();
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleGenericException(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    assertThat(response.getBody()).isNotNull();
                    // Cuando el mensaje es null, el handler retorna el nombre de la clase
                    assertThat(response.getBody().get("message")).isEqualTo("RuntimeException");
                    assertThat(response.getBody().get("type")).isEqualTo("RuntimeException");
                })
                .verifyComplete();
    }
}

