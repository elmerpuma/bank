package com.banco.cuenta.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para transferencia de datos de Cuenta
 * Usa Record de Java 17 para inmutabilidad
 */
@Schema(description = "Datos de una cuenta bancaria")
public record CuentaDTO(
        @Schema(description = "ID único de la cuenta", example = "1")
        Long id,
        
        @NotNull(message = "El ID del cliente es obligatorio")
        @Schema(description = "ID del cliente propietario de la cuenta", example = "1", required = true)
        Long clienteId,
        
        @NotNull(message = "El número de cuenta es obligatorio")
        @Schema(description = "Número único de la cuenta", example = "CUENTA001", required = true)
        String numeroCuenta,
        
        @NotNull(message = "El tipo de cuenta es obligatorio")
        @Schema(description = "Tipo de cuenta bancaria", example = "AHORROS", required = true)
        Cuenta.TipoCuenta tipoCuenta,
        
        @NotNull(message = "El saldo es obligatorio")
        @DecimalMin(value = "0.0", message = "El saldo no puede ser negativo")
        @Schema(description = "Saldo actual de la cuenta", example = "1000.00", required = true)
        BigDecimal saldo,
        
        @Schema(description = "Fecha de creación de la cuenta", example = "2024-01-15T10:30:00")
        LocalDateTime fechaCreacion,
        
        @Schema(description = "Indica si la cuenta está activa", example = "true")
        Boolean activa,
        
        // Información del cliente obtenida del microservicio de clientes
        @Schema(description = "Información del cliente obtenida del servicio de clientes")
        ClienteInfo clienteInfo
) {
    /**
     * Método funcional para convertir Cuenta a CuentaDTO
     */
    public static CuentaDTO transformar(Cuenta cuenta) {
        return new CuentaDTO(
                cuenta.id(),
                cuenta.clienteId(),
                cuenta.numeroCuenta(),
                cuenta.tipoCuenta(),
                cuenta.saldo(),
                cuenta.fechaCreacion(),
                cuenta.activa(),
                null
        );
    }
    
    /**
     * Método funcional para convertir CuentaDTO a Cuenta
     * Si el ID es null, se crea una nueva Cuenta sin ID (para que R2DBC lo genere automáticamente)
     */
    public Cuenta toEntity() {
        return new Cuenta(
                this.id, // Si es null, R2DBC generará el ID automáticamente
                this.clienteId,
                this.numeroCuenta,
                this.tipoCuenta,
                this.saldo != null ? this.saldo : BigDecimal.ZERO,
                this.fechaCreacion != null ? this.fechaCreacion : LocalDateTime.now(),
                this.activa != null ? this.activa : true
        );
    }
    
    /**
     * Método para crear una entidad sin ID (para nuevas cuentas)
     * El ID será generado automáticamente por R2DBC
     */
    public Cuenta toNewEntity() {
        return new Cuenta(
                null, // ID siempre null para nuevas cuentas
                this.clienteId,
                this.numeroCuenta,
                this.tipoCuenta,
                this.saldo != null ? this.saldo : BigDecimal.ZERO,
                this.fechaCreacion != null ? this.fechaCreacion : LocalDateTime.now(),
                this.activa != null ? this.activa : true
        );
    }
    
    /**
     * Record para información del cliente obtenida del microservicio de clientes
     */
    @Schema(description = "Información del cliente asociado a la cuenta")
    public record ClienteInfo(
            @Schema(description = "ID del cliente", example = "1")
            Long id,
            @Schema(description = "Nombre del cliente", example = "Juan")
            String nombre,
            @Schema(description = "Apellido del cliente", example = "Pérez")
            String apellido,
            @Schema(description = "Email del cliente", example = "juan.perez@email.com")
            String email
    ) {}
}

