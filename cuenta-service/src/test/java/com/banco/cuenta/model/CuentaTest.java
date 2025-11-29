package com.banco.cuenta.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias para la entidad Cuenta
 * Utiliza JUnit 5 y AssertJ
 */
@DisplayName("Pruebas de la Entidad Cuenta")
class CuentaTest {
    
    @Test
    @DisplayName("Debería crear una cuenta con valores por defecto")
    void deberiaCrearCuentaConValoresPorDefecto() {
        // When
        Cuenta cuenta = new Cuenta(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                null,
                null,
                null
        );
        
        // Then
        assertThat(cuenta.id()).isEqualTo(1L);
        assertThat(cuenta.clienteId()).isEqualTo(1L);
        assertThat(cuenta.numeroCuenta()).isEqualTo("CUENTA001");
        assertThat(cuenta.saldo()).isEqualByComparingTo(BigDecimal.ZERO); // Valor por defecto
        assertThat(cuenta.activa()).isTrue(); // Valor por defecto
        assertThat(cuenta.fechaCreacion()).isNotNull(); // Valor por defecto
    }
    
    @Test
    @DisplayName("Debería crear una cuenta usando el constructor simplificado")
    void deberiaCrearCuentaConConstructorSimplificado() {
        // When
        Cuenta cuenta = new Cuenta(
                1L,
                "CUENTA002",
                Cuenta.TipoCuenta.CORRIENTE,
                new BigDecimal("1000.00")
        );
        
        // Then
        assertThat(cuenta.id()).isNull();
        assertThat(cuenta.clienteId()).isEqualTo(1L);
        assertThat(cuenta.numeroCuenta()).isEqualTo("CUENTA002");
        assertThat(cuenta.tipoCuenta()).isEqualTo(Cuenta.TipoCuenta.CORRIENTE);
        assertThat(cuenta.saldo()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(cuenta.activa()).isTrue();
        assertThat(cuenta.fechaCreacion()).isNotNull();
    }
    
    @Test
    @DisplayName("Debería verificar si la cuenta está activa")
    void deberiaVerificarSiCuentaEstaActiva() {
        // Given
        Cuenta cuentaActiva = new Cuenta(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("1000.00"),
                LocalDateTime.now(),
                true
        );
        
        Cuenta cuentaInactiva = new Cuenta(
                2L,
                1L,
                "CUENTA002",
                Cuenta.TipoCuenta.CORRIENTE,
                new BigDecimal("500.00"),
                LocalDateTime.now(),
                false
        );
        
        // Then
        assertThat(cuentaActiva.estaActiva()).isTrue();
        assertThat(cuentaInactiva.estaActiva()).isFalse();
    }
    
    @Test
    @DisplayName("Debería verificar si tiene saldo suficiente")
    void deberiaVerificarSiTieneSaldoSuficiente() {
        // Given
        Cuenta cuenta = new Cuenta(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("1000.00"),
                LocalDateTime.now(),
                true
        );
        
        // Then
        assertThat(cuenta.tieneSaldoSuficiente(new BigDecimal("500.00"))).isTrue();
        assertThat(cuenta.tieneSaldoSuficiente(new BigDecimal("1000.00"))).isTrue();
        assertThat(cuenta.tieneSaldoSuficiente(new BigDecimal("1500.00"))).isFalse();
    }
    
    @Test
    @DisplayName("Debería manejar cuenta con activa null como activa")
    void deberiaManejarCuentaConActivaNullComoActiva() {
        // When
        Cuenta cuenta = new Cuenta(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("1000.00"),
                LocalDateTime.now(),
                null
        );
        
        // Then
        assertThat(cuenta.activa()).isTrue();
        assertThat(cuenta.estaActiva()).isTrue();
    }
    
    @Test
    @DisplayName("Debería manejar cuenta con saldo null como cero")
    void deberiaManejarCuentaConSaldoNullComoCero() {
        // When
        Cuenta cuenta = new Cuenta(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                null,
                LocalDateTime.now(),
                true
        );
        
        // Then
        assertThat(cuenta.saldo()).isEqualByComparingTo(BigDecimal.ZERO);
    }
    
    @Test
    @DisplayName("Debería verificar todos los tipos de cuenta")
    void deberiaVerificarTodosLosTiposDeCuenta() {
        // Then
        assertThat(Cuenta.TipoCuenta.AHORROS).isNotNull();
        assertThat(Cuenta.TipoCuenta.CORRIENTE).isNotNull();
        assertThat(Cuenta.TipoCuenta.PLAZO_FIJO).isNotNull();
    }
}


