package com.banco.cuenta.model;

import java.time.LocalDateTime;

/**
 * DTO para recibir información del microservicio de Clientes
 * Usa Record de Java 17
 */
public record ClienteDTO(
        Long id,
        String nombre,
        String apellido,
        String email,
        String documentoIdentidad,
        LocalDateTime fechaCreacion,
        Boolean activo
) {}


