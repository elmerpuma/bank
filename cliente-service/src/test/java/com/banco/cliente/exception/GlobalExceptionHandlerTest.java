package com.banco.cliente.exception;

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
        fieldErrors.add(new FieldError("clienteDTO", "nombre", "El nombre es obligatorio"));
        fieldErrors.add(new FieldError("clienteDTO", "email", "El email debe tener un formato válido"));
        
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
                    assertThat(message).contains("nombre");
                    assertThat(message).contains("email");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar ClienteNotFoundException")
    void deberiaManejarClienteNotFoundException() {
        // Given
        ClienteNotFoundException ex = new ClienteNotFoundException("Cliente no encontrado con ID: 999");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleClienteNotFound(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.NOT_FOUND.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Cliente no encontrado");
                    assertThat(response.getBody().get("message")).isEqualTo("Cliente no encontrado con ID: 999");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar ClienteDuplicadoException")
    void deberiaManejarClienteDuplicadoException() {
        // Given
        ClienteDuplicadoException ex = new ClienteDuplicadoException("Ya existe un cliente con el email: test@test.com");
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleClienteDuplicado(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("status")).isEqualTo(HttpStatus.CONFLICT.value());
                    assertThat(response.getBody().get("error")).isEqualTo("Cliente duplicado");
                    assertThat(response.getBody().get("message")).isEqualTo("Ya existe un cliente con el email: test@test.com");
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
    @DisplayName("Debería manejar excepciones genéricas con causa")
    void deberiaManejarExcepcionesGenericasConCausa() {
        // Given
        RuntimeException causa = new RuntimeException("Causa raíz");
        RuntimeException ex = new RuntimeException("Error inesperado", causa);
        
        // When
        Mono<ResponseEntity<Map<String, Object>>> result = exceptionHandler.handleGenericException(ex);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().get("cause")).isEqualTo("Causa raíz");
                    assertThat(response.getBody().get("causeType")).isEqualTo("RuntimeException");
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
                    assertThat(response.getBody().get("message")).isEqualTo("RuntimeException");
                })
                .verifyComplete();
    }
}


