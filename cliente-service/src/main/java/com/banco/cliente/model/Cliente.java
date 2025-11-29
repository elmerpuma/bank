package com.banco.cliente.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Entidad Cliente usando Record de Java 17
 * Representa un cliente del banco con información básica
 */
@Table("clientes")
public record Cliente(
        @Id
        Long id,
        
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,
        
        @NotBlank(message = "El apellido es obligatorio")
        String apellido,
        
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe tener un formato válido")
        String email,
        
        @NotBlank(message = "El documento de identidad es obligatorio")
        @Pattern(regexp = "\\d{8,12}", message = "El documento debe tener entre 8 y 12 dígitos")
        @Column("documento_identidad")
        String documentoIdentidad,
        
        @NotNull(message = "La fecha de creación es obligatoria")
        @Column("fecha_creacion")
        LocalDateTime fechaCreacion,
        
        Boolean activo
) {

 // Constructor con valores por defecto

    public Cliente {
        if (activo == null) {
            activo = true;
        }
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

     // Constructor para crear nuevos clientes sin ID
    public Cliente(String nombre, String apellido, String email, String documentoIdentidad) {
        this(null, nombre, apellido, email, documentoIdentidad, LocalDateTime.now(), true);
    }

     // Método funcional para verificar si el cliente está activo
    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }
    //Método funcional para obtener el nombre completo

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }
}

