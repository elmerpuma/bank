package com.banco.cuenta.controller;

import com.banco.cuenta.exception.*;
import com.banco.cuenta.model.Cuenta;
import com.banco.cuenta.model.CuentaDTO;
import com.banco.cuenta.service.CuentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias para CuentaController
 * Utiliza JUnit 5, Mockito y AssertJ
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas del Controlador de Cuentas")
class CuentaControllerTest {
    
    @Mock
    private CuentaService cuentaService;
    
    @InjectMocks
    private CuentaController cuentaController;
    
    private CuentaDTO cuentaDTO;
    
    @BeforeEach
    void setUp() {
        cuentaDTO = new CuentaDTO(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("1000.00"),
                LocalDateTime.now(),
                true,
                null
        );
    }
    
    @Test
    @DisplayName("Debería obtener todas las cuentas")
    void deberiaObtenerTodasLasCuentas() {
        // Given
        CuentaDTO cuentaDTO2 = new CuentaDTO(
                2L,
                2L,
                "CUENTA002",
                Cuenta.TipoCuenta.CORRIENTE,
                new BigDecimal("500.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        when(cuentaService.obtenerTodas()).thenReturn(Flux.just(cuentaDTO, cuentaDTO2));
        
        // When
        Mono<ResponseEntity<Flux<CuentaDTO>>> result = cuentaController.obtenerTodas();
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    StepVerifier.create(response.getBody())
                            .assertNext(dto -> assertThat(dto.id()).isEqualTo(1L))
                            .assertNext(dto -> assertThat(dto.id()).isEqualTo(2L))
                            .verifyComplete();
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería obtener una cuenta por ID")
    void deberiaObtenerCuentaPorId() {
        // Given
        when(cuentaService.obtenerPorId(1L)).thenReturn(Mono.just(cuentaDTO));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.obtenerPorId(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().id()).isEqualTo(1L);
                    assertThat(response.getBody().numeroCuenta()).isEqualTo("CUENTA001");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 404 cuando no se encuentra la cuenta")
    void deberiaRetornar404CuandoNoSeEncuentraCuenta() {
        // Given
        when(cuentaService.obtenerPorId(999L))
                .thenReturn(Mono.error(new CuentaNotFoundException("Cuenta no encontrada")));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.obtenerPorId(999L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería crear una nueva cuenta")
    void deberiaCrearNuevaCuenta() {
        // Given
        CuentaDTO nuevaCuentaDTO = new CuentaDTO(
                null,
                1L,
                "CUENTA003",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("0.00"),
                null,
                null,
                null
        );
        
        CuentaDTO cuentaCreada = new CuentaDTO(
                3L,
                1L,
                "CUENTA003",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("0.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        when(cuentaService.crear(any(CuentaDTO.class))).thenReturn(Mono.just(cuentaCreada));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.crear(nuevaCuentaDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().id()).isEqualTo(3L);
                    assertThat(response.getBody().numeroCuenta()).isEqualTo("CUENTA003");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería depositar dinero en una cuenta")
    void deberiaDepositarDineroEnCuenta() {
        // Given
        BigDecimal monto = new BigDecimal("500.00");
        CuentaDTO cuentaActualizada = new CuentaDTO(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("1500.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        when(cuentaService.depositar(1L, monto)).thenReturn(Mono.just(cuentaActualizada));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.depositar(1L, monto);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().saldo()).isEqualByComparingTo(new BigDecimal("1500.00"));
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retirar dinero de una cuenta")
    void deberiaRetirarDineroDeCuenta() {
        // Given
        BigDecimal monto = new BigDecimal("300.00");
        CuentaDTO cuentaActualizada = new CuentaDTO(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("700.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        when(cuentaService.retirar(1L, monto)).thenReturn(Mono.just(cuentaActualizada));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.retirar(1L, monto);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().saldo()).isEqualByComparingTo(new BigDecimal("700.00"));
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 400 cuando no hay saldo suficiente")
    void deberiaRetornar400CuandoNoHaySaldoSuficiente() {
        // Given
        BigDecimal monto = new BigDecimal("2000.00");
        
        when(cuentaService.retirar(1L, monto))
                .thenReturn(Mono.error(new SaldoInsuficienteException("Saldo insuficiente")));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.retirar(1L, monto);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería eliminar una cuenta")
    void deberiaEliminarCuenta() {
        // Given
        when(cuentaService.eliminar(1L)).thenReturn(Mono.empty());
        
        // When
        Mono<ResponseEntity<Void>> result = cuentaController.eliminar(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 409 cuando se intenta crear una cuenta duplicada")
    void deberiaRetornar409CuandoSeIntentaCrearCuentaDuplicada() {
        // Given
        CuentaDTO nuevaCuentaDTO = new CuentaDTO(
                null,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("0.00"),
                null,
                null,
                null
        );
        
        when(cuentaService.crear(any(CuentaDTO.class)))
                .thenReturn(Mono.error(new CuentaDuplicadaException("Cuenta duplicada")));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.crear(nuevaCuentaDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 400 cuando el cliente no existe al crear cuenta")
    void deberiaRetornar400CuandoClienteNoExisteAlCrearCuenta() {
        // Given
        CuentaDTO nuevaCuentaDTO = new CuentaDTO(
                null,
                999L,
                "CUENTA003",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("0.00"),
                null,
                null,
                null
        );
        
        when(cuentaService.crear(any(CuentaDTO.class)))
                .thenReturn(Mono.error(new ClienteNoEncontradoException("Cliente no encontrado")));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.crear(nuevaCuentaDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería actualizar una cuenta existente")
    void deberiaActualizarCuentaExistente() {
        // Given
        CuentaDTO cuentaActualizadaDTO = new CuentaDTO(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.CORRIENTE,
                new BigDecimal("2000.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        when(cuentaService.actualizar(anyLong(), any(CuentaDTO.class)))
                .thenReturn(Mono.just(cuentaActualizadaDTO));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.actualizar(1L, cuentaActualizadaDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().saldo()).isEqualByComparingTo(new BigDecimal("2000.00"));
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería obtener cuentas por cliente ID")
    void deberiaObtenerCuentasPorClienteId() {
        // Given
        CuentaDTO cuentaDTO2 = new CuentaDTO(
                2L,
                1L,
                "CUENTA002",
                Cuenta.TipoCuenta.CORRIENTE,
                new BigDecimal("500.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        when(cuentaService.obtenerPorClienteId(1L)).thenReturn(Flux.just(cuentaDTO, cuentaDTO2));
        
        // When
        Mono<ResponseEntity<Flux<CuentaDTO>>> result = cuentaController.obtenerPorClienteId(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    StepVerifier.create(response.getBody())
                            .assertNext(dto -> assertThat(dto.clienteId()).isEqualTo(1L))
                            .assertNext(dto -> assertThat(dto.clienteId()).isEqualTo(1L))
                            .verifyComplete();
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería obtener cuentas activas")
    void deberiaObtenerCuentasActivas() {
        // Given
        when(cuentaService.obtenerActivas()).thenReturn(Flux.just(cuentaDTO));
        
        // When
        Mono<ResponseEntity<Flux<CuentaDTO>>> result = cuentaController.obtenerActivas();
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    StepVerifier.create(response.getBody())
                            .assertNext(dto -> assertThat(dto.activa()).isTrue())
                            .verifyComplete();
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 500 cuando ocurre un error interno")
    void deberiaRetornar500CuandoOcurreErrorInterno() {
        // Given
        when(cuentaService.obtenerPorId(1L))
                .thenReturn(Mono.error(new RuntimeException("Error interno")));
        
        // When
        Mono<ResponseEntity<CuentaDTO>> result = cuentaController.obtenerPorId(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                })
                .verifyComplete();
    }
}

