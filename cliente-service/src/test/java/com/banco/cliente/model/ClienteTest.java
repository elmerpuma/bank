package com.banco.cliente.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias para la entidad Cliente
 * Utiliza JUnit 5 y AssertJ
 */
@DisplayName("Pruebas de la Entidad Cliente")
class ClienteTest {
    
    @Test
    @DisplayName("Debería crear un cliente con valores por defecto")
    void deberiaCrearClienteConValoresPorDefecto() {
        // When
        Cliente cliente = new Cliente(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                null,
                null
        );
        
        // Then
        assertThat(cliente.id()).isEqualTo(1L);
        assertThat(cliente.nombre()).isEqualTo("Juan");
        assertThat(cliente.activo()).isTrue(); // Valor por defecto
        assertThat(cliente.fechaCreacion()).isNotNull(); // Valor por defecto
    }
    
    @Test
    @DisplayName("Debería crear un cliente usando el constructor simplificado")
    void deberiaCrearClienteConConstructorSimplificado() {
        // When
        Cliente cliente = new Cliente(
                "María",
                "González",
                "maria.gonzalez@email.com",
                "87654321"
        );
        
        // Then
        assertThat(cliente.id()).isNull();
        assertThat(cliente.nombre()).isEqualTo("María");
        assertThat(cliente.apellido()).isEqualTo("González");
        assertThat(cliente.email()).isEqualTo("maria.gonzalez@email.com");
        assertThat(cliente.documentoIdentidad()).isEqualTo("87654321");
        assertThat(cliente.activo()).isTrue();
        assertThat(cliente.fechaCreacion()).isNotNull();
    }
    
    @Test
    @DisplayName("Debería verificar si el cliente está activo")
    void deberiaVerificarSiClienteEstaActivo() {
        // Given
        Cliente clienteActivo = new Cliente(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
        
        Cliente clienteInactivo = new Cliente(
                2L,
                "María",
                "González",
                "maria.gonzalez@email.com",
                "87654321",
                LocalDateTime.now(),
                false
        );
        
        // Then
        assertThat(clienteActivo.estaActivo()).isTrue();
        assertThat(clienteInactivo.estaActivo()).isFalse();
    }
    
    @Test
    @DisplayName("Debería obtener el nombre completo")
    void deberiaObtenerNombreCompleto() {
        // Given
        Cliente cliente = new Cliente(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
        
        // When
        String nombreCompleto = cliente.nombreCompleto();
        
        // Then
        assertThat(nombreCompleto).isEqualTo("Juan Pérez");
    }
    
    @Test
    @DisplayName("Debería manejar cliente con activo null como activo")
    void deberiaManejarClienteConActivoNullComoActivo() {
        // When
        Cliente cliente = new Cliente(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                null
        );
        
        // Then
        assertThat(cliente.activo()).isTrue();
        assertThat(cliente.estaActivo()).isTrue();
    }
}


