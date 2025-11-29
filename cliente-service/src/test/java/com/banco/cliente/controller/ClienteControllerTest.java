package com.banco.cliente.controller;

import com.banco.cliente.exception.ClienteDuplicadoException;
import com.banco.cliente.exception.ClienteNotFoundException;
import com.banco.cliente.model.ClienteDTO;
import com.banco.cliente.service.ClienteService;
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

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias para ClienteController
 * Utiliza JUnit 5, Mockito y AssertJ
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas del Controlador de Clientes")
class ClienteControllerTest {
    
    @Mock
    private ClienteService clienteService;
    
    @InjectMocks
    private ClienteController clienteController;
    
    private ClienteDTO clienteDTO;
    
    @BeforeEach
    void setUp() {
        clienteDTO = new ClienteDTO(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
    }
    
    @Test
    @DisplayName("Debería obtener todos los clientes")
    void deberiaObtenerTodosLosClientes() {
        // Given
        ClienteDTO clienteDTO2 = new ClienteDTO(
                2L,
                "María",
                "González",
                "maria.gonzalez@email.com",
                "87654321",
                LocalDateTime.now(),
                true
        );
        
        when(clienteService.obtenerTodos()).thenReturn(Flux.just(clienteDTO, clienteDTO2));
        
        // When
        Mono<ResponseEntity<Flux<ClienteDTO>>> result = clienteController.obtenerTodos();
        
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
    @DisplayName("Debería obtener un cliente por ID")
    void deberiaObtenerClientePorId() {
        // Given
        when(clienteService.obtenerPorId(1L)).thenReturn(Mono.just(clienteDTO));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.obtenerPorId(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().id()).isEqualTo(1L);
                    assertThat(response.getBody().nombre()).isEqualTo("Juan");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 404 cuando no se encuentra el cliente")
    void deberiaRetornar404CuandoNoSeEncuentraCliente() {
        // Given
        when(clienteService.obtenerPorId(999L))
                .thenReturn(Mono.error(new ClienteNotFoundException("Cliente no encontrado")));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.obtenerPorId(999L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería crear un nuevo cliente")
    void deberiaCrearNuevoCliente() {
        // Given
        ClienteDTO nuevoClienteDTO = new ClienteDTO(
                null,
                "Carlos",
                "Rodríguez",
                "carlos.rodriguez@email.com",
                "11223344",
                null,
                null
        );
        
        ClienteDTO clienteCreado = new ClienteDTO(
                3L,
                "Carlos",
                "Rodríguez",
                "carlos.rodriguez@email.com",
                "11223344",
                LocalDateTime.now(),
                true
        );
        
        when(clienteService.crear(any(ClienteDTO.class))).thenReturn(Mono.just(clienteCreado));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.crear(nuevoClienteDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().id()).isEqualTo(3L);
                    assertThat(response.getBody().nombre()).isEqualTo("Carlos");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 409 cuando se intenta crear un cliente duplicado")
    void deberiaRetornar409CuandoSeIntentaCrearClienteDuplicado() {
        // Given
        ClienteDTO nuevoClienteDTO = new ClienteDTO(
                null,
                "Carlos",
                "Rodríguez",
                "juan.perez@email.com",
                "11223344",
                null,
                null
        );
        
        when(clienteService.crear(any(ClienteDTO.class)))
                .thenReturn(Mono.error(new ClienteDuplicadoException("Cliente duplicado")));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.crear(nuevoClienteDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería actualizar un cliente existente")
    void deberiaActualizarClienteExistente() {
        // Given
        ClienteDTO clienteActualizadoDTO = new ClienteDTO(
                1L,
                "Juan Carlos",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                clienteDTO.fechaCreacion(),
                true
        );
        
        when(clienteService.actualizar(anyLong(), any(ClienteDTO.class)))
                .thenReturn(Mono.just(clienteActualizadoDTO));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.actualizar(1L, clienteActualizadoDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().nombre()).isEqualTo("Juan Carlos");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería eliminar un cliente")
    void deberiaEliminarCliente() {
        // Given
        when(clienteService.eliminar(1L)).thenReturn(Mono.empty());
        
        // When
        Mono<ResponseEntity<Void>> result = clienteController.eliminar(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería obtener clientes activos")
    void deberiaObtenerClientesActivos() {
        // Given
        when(clienteService.obtenerActivos()).thenReturn(Flux.just(clienteDTO));
        
        // When
        Mono<ResponseEntity<Flux<ClienteDTO>>> result = clienteController.obtenerActivos();
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    StepVerifier.create(response.getBody())
                            .assertNext(dto -> assertThat(dto.activo()).isTrue())
                            .verifyComplete();
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería buscar clientes por nombre")
    void deberiaBuscarClientesPorNombre() {
        // Given
        when(clienteService.buscarPorNombre("Juan")).thenReturn(Flux.just(clienteDTO));
        
        // When
        Mono<ResponseEntity<Flux<ClienteDTO>>> result = clienteController.buscarPorNombre("Juan");
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    StepVerifier.create(response.getBody())
                            .assertNext(dto -> assertThat(dto.nombre()).contains("Juan"))
                            .verifyComplete();
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 404 cuando se intenta actualizar un cliente inexistente")
    void deberiaRetornar404CuandoSeIntentaActualizarClienteInexistente() {
        // Given
        ClienteDTO clienteActualizadoDTO = new ClienteDTO(
                999L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
        
        when(clienteService.actualizar(anyLong(), any(ClienteDTO.class)))
                .thenReturn(Mono.error(new ClienteNotFoundException("Cliente no encontrado")));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.actualizar(999L, clienteActualizadoDTO);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 404 cuando se intenta eliminar un cliente inexistente")
    void deberiaRetornar404CuandoSeIntentaEliminarClienteInexistente() {
        // Given
        when(clienteService.eliminar(999L))
                .thenReturn(Mono.error(new ClienteNotFoundException("Cliente no encontrado")));
        
        // When
        Mono<ResponseEntity<Void>> result = clienteController.eliminar(999L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería retornar 500 cuando ocurre un error interno")
    void deberiaRetornar500CuandoOcurreErrorInterno() {
        // Given
        when(clienteService.obtenerPorId(1L))
                .thenReturn(Mono.error(new RuntimeException("Error interno")));
        
        // When
        Mono<ResponseEntity<ClienteDTO>> result = clienteController.obtenerPorId(1L);
        
        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                })
                .verifyComplete();
    }
}

