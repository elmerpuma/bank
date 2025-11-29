package com.banco.cuenta.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias para CuentaDTO
 * Utiliza JUnit 5 y AssertJ
 */
@DisplayName("Pruebas del DTO CuentaDTO")
class CuentaDTOTest {
    
    @Test
    @DisplayName("Debería transformar Cuenta a CuentaDTO")
    void deberiaTransformarCuentaACuentaDTO() {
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
        
        // When
        CuentaDTO cuentaDTO = CuentaDTO.transformar(cuenta);
        
        // Then
        assertThat(cuentaDTO.id()).isEqualTo(1L);
        assertThat(cuentaDTO.clienteId()).isEqualTo(1L);
        assertThat(cuentaDTO.numeroCuenta()).isEqualTo("CUENTA001");
        assertThat(cuentaDTO.tipoCuenta()).isEqualTo(Cuenta.TipoCuenta.AHORROS);
        assertThat(cuentaDTO.saldo()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(cuentaDTO.activa()).isTrue();
        assertThat(cuentaDTO.clienteInfo()).isNull();
    }
    
    @Test
    @DisplayName("Debería convertir CuentaDTO a Cuenta usando toEntity")
    void deberiaConvertirCuentaDTOACuentaUsandoToEntity() {
        // Given
        CuentaDTO cuentaDTO = new CuentaDTO(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("1000.00"),
                LocalDateTime.now(),
                true,
                null
        );
        
        // When
        Cuenta cuenta = cuentaDTO.toEntity();
        
        // Then
        assertThat(cuenta.id()).isEqualTo(1L);
        assertThat(cuenta.clienteId()).isEqualTo(1L);
        assertThat(cuenta.numeroCuenta()).isEqualTo("CUENTA001");
        assertThat(cuenta.tipoCuenta()).isEqualTo(Cuenta.TipoCuenta.AHORROS);
        assertThat(cuenta.saldo()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(cuenta.activa()).isTrue();
    }
    
    @Test
    @DisplayName("Debería convertir CuentaDTO a Cuenta usando toNewEntity con ID null")
    void deberiaConvertirCuentaDTOACuentaUsandoToNewEntity() {
        // Given
        CuentaDTO cuentaDTO = new CuentaDTO(
                null,
                1L,
                "CUENTA003",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("500.00"),
                null,
                null,
                null
        );
        
        // When
        Cuenta cuenta = cuentaDTO.toNewEntity();
        
        // Then
        assertThat(cuenta.id()).isNull();
        assertThat(cuenta.clienteId()).isEqualTo(1L);
        assertThat(cuenta.numeroCuenta()).isEqualTo("CUENTA003");
        assertThat(cuenta.tipoCuenta()).isEqualTo(Cuenta.TipoCuenta.AHORROS);
        assertThat(cuenta.saldo()).isEqualByComparingTo(new BigDecimal("500.00"));
        assertThat(cuenta.activa()).isTrue(); // Valor por defecto
        assertThat(cuenta.fechaCreacion()).isNotNull(); // Valor por defecto
    }
    
    @Test
    @DisplayName("Debería usar valores por defecto cuando saldo es null en toEntity")
    void deberiaUsarValoresPorDefectoCuandoSaldoEsNullEnToEntity() {
        // Given
        CuentaDTO cuentaDTO = new CuentaDTO(
                null,
                1L,
                "CUENTA004",
                Cuenta.TipoCuenta.CORRIENTE,
                null,
                null,
                null,
                null
        );
        
        // When
        Cuenta cuenta = cuentaDTO.toEntity();
        
        // Then
        assertThat(cuenta.saldo()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(cuenta.fechaCreacion()).isNotNull();
        assertThat(cuenta.activa()).isTrue();
    }
    
    @Test
    @DisplayName("Debería preservar valores cuando están presentes en toEntity")
    void deberiaPreservarValoresCuandoEstanPresentesEnToEntity() {
        // Given
        LocalDateTime fechaEspecifica = LocalDateTime.of(2024, 1, 15, 12, 0);
        CuentaDTO cuentaDTO = new CuentaDTO(
                1L,
                1L,
                "CUENTA001",
                Cuenta.TipoCuenta.AHORROS,
                new BigDecimal("2000.00"),
                fechaEspecifica,
                false,
                null
        );
        
        // When
        Cuenta cuenta = cuentaDTO.toEntity();
        
        // Then
        assertThat(cuenta.fechaCreacion()).isEqualTo(fechaEspecifica);
        assertThat(cuenta.activa()).isFalse();
        assertThat(cuenta.saldo()).isEqualByComparingTo(new BigDecimal("2000.00"));
    }
    
    @Test
    @DisplayName("Debería crear ClienteInfo correctamente")
    void deberiaCrearClienteInfoCorrectamente() {
        // Given
        CuentaDTO.ClienteInfo clienteInfo = new CuentaDTO.ClienteInfo(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com"
        );
        
        // Then
        assertThat(clienteInfo.id()).isEqualTo(1L);
        assertThat(clienteInfo.nombre()).isEqualTo("Juan");
        assertThat(clienteInfo.apellido()).isEqualTo("Pérez");
        assertThat(clienteInfo.email()).isEqualTo("juan.perez@email.com");
    }
}


