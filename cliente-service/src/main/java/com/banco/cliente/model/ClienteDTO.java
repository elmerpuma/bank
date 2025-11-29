package com.banco.cliente.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

/**
 * DTO para transferencia de datos de Cliente
 * Usa Record de Java 17 para inmutabilidad
 */
@Schema(description = "Datos de un cliente bancario")
public record ClienteDTO(
        @Schema(description = "ID único del cliente", example = "1")
        Long id,
        
        @NotBlank(message = "El nombre es obligatorio")
        @Schema(description = "Nombre del cliente", example = "Juan", required = true)
        String nombre,
        
        @NotBlank(message = "El apellido es obligatorio")
        @Schema(description = "Apellido del cliente", example = "Pérez", required = true)
        String apellido,
        
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe tener un formato válido")
        @Schema(description = "Email del cliente", example = "juan.perez@email.com", required = true)
        String email,
        
        @NotBlank(message = "El documento de identidad es obligatorio")
        @Pattern(regexp = "\\d{8,12}", message = "El documento debe tener entre 8 y 12 dígitos")
        @Schema(description = "Documento de identidad (8-12 dígitos)", example = "12345678", required = true)
        String documentoIdentidad,
        
        @Schema(description = "Fecha de creación del cliente", example = "2024-01-15T10:30:00")
        LocalDateTime fechaCreacion,
        
        @Schema(description = "Indica si el cliente está activo", example = "true")
        Boolean activo
) {
    /**
     * Método funcional para convertir Cliente a ClienteDTO
     */
    public static ClienteDTO transforma(Cliente cliente) {
        return new ClienteDTO(
                cliente.id(),
                cliente.nombre(),
                cliente.apellido(),
                cliente.email(),
                cliente.documentoIdentidad(),
                cliente.fechaCreacion(),
                cliente.activo()
        );
    }
    
    /**
     * Método funcional para convertir ClienteDTO a Cliente
     * Si el ID es null, se crea un nuevo Cliente sin ID (para que R2DBC lo genere automáticamente)
     */
    public Cliente toEntity() {
        return new Cliente(
                this.id, // Si es null, R2DBC generará el ID automáticamente
                this.nombre,
                this.apellido,
                this.email,
                this.documentoIdentidad,
                this.fechaCreacion != null ? this.fechaCreacion : LocalDateTime.now(),
                this.activo != null ? this.activo : true
        );
    }
    
    /**
     * Método para crear una entidad sin ID (para nuevos clientes)
     * El ID será generado automáticamente por R2DBC
     */
    public Cliente toNewEntity() {
        return new Cliente(
                null, // ID siempre null para nuevos clientes
                this.nombre,
                this.apellido,
                this.email,
                this.documentoIdentidad,
                this.fechaCreacion != null ? this.fechaCreacion : LocalDateTime.now(),
                this.activo != null ? this.activo : true
        );
    }
}

