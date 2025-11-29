package com.banco.cliente.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias para ClienteDTO
 * Utiliza JUnit 5 y AssertJ
 */
@DisplayName("Pruebas del DTO ClienteDTO")
class ClienteDTOTest {
    
    @Test
    @DisplayName("Debería transformar Cliente a ClienteDTO")
    void deberiaTransformarClienteAClienteDTO() {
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
        ClienteDTO clienteDTO = ClienteDTO.transforma(cliente);
        
        // Then
        assertThat(clienteDTO.id()).isEqualTo(1L);
        assertThat(clienteDTO.nombre()).isEqualTo("Juan");
        assertThat(clienteDTO.apellido()).isEqualTo("Pérez");
        assertThat(clienteDTO.email()).isEqualTo("juan.perez@email.com");
        assertThat(clienteDTO.documentoIdentidad()).isEqualTo("12345678");
        assertThat(clienteDTO.activo()).isTrue();
    }
    
    @Test
    @DisplayName("Debería convertir ClienteDTO a Cliente usando toEntity")
    void deberiaConvertirClienteDTOAClienteUsandoToEntity() {
        // Given
        ClienteDTO clienteDTO = new ClienteDTO(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
        
        // When
        Cliente cliente = clienteDTO.toEntity();
        
        // Then
        assertThat(cliente.id()).isEqualTo(1L);
        assertThat(cliente.nombre()).isEqualTo("Juan");
        assertThat(cliente.apellido()).isEqualTo("Pérez");
        assertThat(cliente.email()).isEqualTo("juan.perez@email.com");
        assertThat(cliente.documentoIdentidad()).isEqualTo("12345678");
        assertThat(cliente.activo()).isTrue();
    }
    
    @Test
    @DisplayName("Debería convertir ClienteDTO a Cliente usando toNewEntity con ID null")
    void deberiaConvertirClienteDTOAClienteUsandoToNewEntity() {
        // Given
        ClienteDTO clienteDTO = new ClienteDTO(
                null,
                "Carlos",
                "Rodríguez",
                "carlos.rodriguez@email.com",
                "11223344",
                null,
                null
        );
        
        // When
        Cliente cliente = clienteDTO.toNewEntity();
        
        // Then
        assertThat(cliente.id()).isNull();
        assertThat(cliente.nombre()).isEqualTo("Carlos");
        assertThat(cliente.apellido()).isEqualTo("Rodríguez");
        assertThat(cliente.email()).isEqualTo("carlos.rodriguez@email.com");
        assertThat(cliente.documentoIdentidad()).isEqualTo("11223344");
        assertThat(cliente.activo()).isTrue(); // Valor por defecto
        assertThat(cliente.fechaCreacion()).isNotNull(); // Valor por defecto
    }
    
    @Test
    @DisplayName("Debería usar valores por defecto cuando fechaCreacion es null en toEntity")
    void deberiaUsarValoresPorDefectoCuandoFechaCreacionEsNullEnToEntity() {
        // Given
        ClienteDTO clienteDTO = new ClienteDTO(
                null,
                "Pedro",
                "Martínez",
                "pedro.martinez@email.com",
                "99887766",
                null,
                null
        );
        
        // When
        Cliente cliente = clienteDTO.toEntity();
        
        // Then
        assertThat(cliente.fechaCreacion()).isNotNull();
        assertThat(cliente.activo()).isTrue();
    }
    
    @Test
    @DisplayName("Debería preservar valores cuando están presentes en toEntity")
    void deberiaPreservarValoresCuandoEstanPresentesEnToEntity() {
        // Given
        LocalDateTime fechaEspecifica = LocalDateTime.of(2024, 1, 15, 12, 0);
        ClienteDTO clienteDTO = new ClienteDTO(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                fechaEspecifica,
                false
        );
        
        // When
        Cliente cliente = clienteDTO.toEntity();
        
        // Then
        assertThat(cliente.fechaCreacion()).isEqualTo(fechaEspecifica);
        assertThat(cliente.activo()).isFalse();
    }
}


