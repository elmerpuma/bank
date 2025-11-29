package com.banco.cuenta.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad Cuenta usando Record de Java 17
 * Representa una cuenta bancaria asociada a un cliente
 */
@Table("cuentas")
public record Cuenta(
        @Id
        Long id,
        
        @NotNull(message = "El ID del cliente es obligatorio")
        @Column("cliente_id")
        Long clienteId,
        
        @NotNull(message = "El número de cuenta es obligatorio")
        @Column("numero_cuenta")
        String numeroCuenta,
        
        @NotNull(message = "El tipo de cuenta es obligatorio")
        @Column("tipo_cuenta")
        TipoCuenta tipoCuenta,
        
        @NotNull(message = "El saldo es obligatorio")
        @DecimalMin(value = "0.0", message = "El saldo no puede ser negativo")
        BigDecimal saldo,
        
        @NotNull(message = "La fecha de creación es obligatoria")
        @Column("fecha_creacion")
        LocalDateTime fechaCreacion,
        
        Boolean activa
) {
    /**
     * Constructor con valores por defecto
     */
    public Cuenta {
        if (activa == null) {
            activa = true;
        }
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
        if (saldo == null) {
            saldo = BigDecimal.ZERO;
        }
    }
    
    /**
     * Constructor para crear nuevas cuentas sin ID
     */
    public Cuenta(Long clienteId, String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldo) {
        this(null, clienteId, numeroCuenta, tipoCuenta, saldo, LocalDateTime.now(), true);
    }
    
    /**
     * Método funcional para verificar si la cuenta está activa
     */
    public boolean estaActiva() {
        return Boolean.TRUE.equals(activa);
    }
    
    /**
     * Método funcional para verificar si tiene saldo suficiente
     */
    public boolean tieneSaldoSuficiente(BigDecimal monto) {
        return saldo.compareTo(monto) >= 0;
    }
    
    /**
     * Enum para tipos de cuenta
     */
    public enum TipoCuenta {
        AHORROS,
        CORRIENTE,
        PLAZO_FIJO
    }
}

