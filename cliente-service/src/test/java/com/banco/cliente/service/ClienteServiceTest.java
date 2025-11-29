package com.banco.cliente.service;

import com.banco.cliente.exception.ClienteDuplicadoException;
import com.banco.cliente.exception.ClienteNotFoundException;
import com.banco.cliente.model.Cliente;
import com.banco.cliente.model.ClienteDTO;
import com.banco.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias para ClienteService
 * Utiliza JUnit 5, Mockito y AssertJ
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas del Servicio de Clientes")
class ClienteServiceTest {
    
    @Mock
    private ClienteRepository clienteRepository;
    
    @Mock
    private DatabaseClient databaseClient;
    
    private ClienteService clienteService;
    
    private Cliente cliente;
    private ClienteDTO clienteDTO;
    
    @BeforeEach
    void setUp() {
        clienteService = new ClienteService(clienteRepository, databaseClient);
        
        cliente = new Cliente(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
        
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
        Cliente cliente2 = new Cliente(
                2L,
                "María",
                "González",
                "maria.gonzalez@email.com",
                "87654321",
                LocalDateTime.now(),
                true
        );
        
        when(clienteRepository.findAll()).thenReturn(Flux.just(cliente, cliente2));
        
        // When & Then
        StepVerifier.create(clienteService.obtenerTodos())
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.id()).isEqualTo(1L);
                    assertThat(dto.nombre()).isEqualTo("Juan");
                })
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.id()).isEqualTo(2L);
                    assertThat(dto.nombre()).isEqualTo("María");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería obtener un cliente por ID")
    void deberiaObtenerClientePorId() {
        // Given
        when(clienteRepository.findById(1L)).thenReturn(Mono.just(cliente));
        
        // When & Then
        StepVerifier.create(clienteService.obtenerPorId(1L))
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.id()).isEqualTo(1L);
                    assertThat(dto.nombre()).isEqualTo("Juan");
                    assertThat(dto.email()).isEqualTo("juan.perez@email.com");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería lanzar excepción cuando no se encuentra el cliente")
    void deberiaLanzarExcepcionCuandoNoSeEncuentraCliente() {
        // Given
        when(clienteRepository.findById(999L)).thenReturn(Mono.empty());
        
        // When & Then
        StepVerifier.create(clienteService.obtenerPorId(999L))
                .expectErrorMatches(throwable -> 
                        throwable instanceof ClienteNotFoundException &&
                        throwable.getMessage().contains("999"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería obtener solo clientes activos")
    void deberiaObtenerSoloClientesActivos() {
        // Given
        Cliente clienteInactivo = new Cliente(
                2L,
                "María",
                "González",
                "maria.gonzalez@email.com",
                "87654321",
                LocalDateTime.now(),
                false
        );
        
        when(clienteRepository.findAllActivos()).thenReturn(Flux.just(cliente));
        
        // When & Then
        StepVerifier.create(clienteService.obtenerActivos())
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.activo()).isTrue();
                    assertThat(dto.nombre()).isEqualTo("Juan");
                })
                .verifyComplete();
    }
    
    @Test
    @Disabled("Temporalmente deshabilitado - requiere mockear DatabaseClient con tipos internos no accesibles")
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
        
        Cliente clienteGuardado = new Cliente(
                3L,
                nuevoClienteDTO.nombre(),
                nuevoClienteDTO.apellido(),
                nuevoClienteDTO.email(),
                nuevoClienteDTO.documentoIdentidad(),
                LocalDateTime.now(),
                true
        );
        
        // Mockear la validación (no existe cliente con ese email/documento)
        when(clienteRepository.findByEmail(anyString())).thenReturn(Mono.empty());
        when(clienteRepository.findByDocumentoIdentidad(anyString())).thenReturn(Mono.empty());
        
        // TODO: Mockear DatabaseClient correctamente
        // Los tipos internos (GenericExecuteSpec.BindSpec, FetchSpec) no son accesibles directamente
        // Por ahora, este test está deshabilitado hasta encontrar una solución adecuada
        
        // Mockear la búsqueda del cliente recién insertado
        when(clienteRepository.findByEmail("carlos.rodriguez@email.com"))
                .thenReturn(Mono.just(clienteGuardado));
        
        // When & Then
        StepVerifier.create(clienteService.crear(nuevoClienteDTO))
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.id()).isEqualTo(3L);
                    assertThat(dto.nombre()).isEqualTo("Carlos");
                    assertThat(dto.email()).isEqualTo("carlos.rodriguez@email.com");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería lanzar excepción al crear cliente con email duplicado")
    void deberiaLanzarExcepcionAlCrearClienteConEmailDuplicado() {
        // Given
        ClienteDTO nuevoClienteDTO = new ClienteDTO(
                null,
                "Carlos",
                "Rodríguez",
                "juan.perez@email.com", // Email duplicado
                "11223344",
                null,
                null
        );
        
        // Mockear ambos métodos de validación
        when(clienteRepository.findByEmail("juan.perez@email.com"))
                .thenReturn(Mono.just(cliente));
        when(clienteRepository.findByDocumentoIdentidad("11223344"))
                .thenReturn(Mono.empty()); // El documento no existe
        
        // When & Then
        StepVerifier.create(clienteService.crear(nuevoClienteDTO))
                .expectErrorMatches(throwable -> 
                        throwable instanceof ClienteDuplicadoException &&
                        throwable.getMessage().contains("email"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería lanzar excepción al crear cliente con documento duplicado")
    void deberiaLanzarExcepcionAlCrearClienteConDocumentoDuplicado() {
        // Given
        ClienteDTO nuevoClienteDTO = new ClienteDTO(
                null,
                "Carlos",
                "Rodríguez",
                "carlos.rodriguez@email.com",
                "12345678", // Documento duplicado
                null,
                null
        );
        
        // Mockear ambos métodos de validación
        when(clienteRepository.findByEmail("carlos.rodriguez@email.com"))
                .thenReturn(Mono.empty()); // El email no existe
        when(clienteRepository.findByDocumentoIdentidad("12345678"))
                .thenReturn(Mono.just(cliente)); // El documento ya existe
        
        // When & Then
        StepVerifier.create(clienteService.crear(nuevoClienteDTO))
                .expectErrorMatches(throwable -> 
                        throwable instanceof ClienteDuplicadoException &&
                        throwable.getMessage().contains("documento"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería manejar errores al obtener todos los clientes")
    void deberiaManejarErroresAlObtenerTodosLosClientes() {
        // Given
        when(clienteRepository.findAll())
                .thenReturn(Flux.error(new RuntimeException("Error de base de datos")));
        
        // When & Then
        StepVerifier.create(clienteService.obtenerTodos())
                .expectErrorMatches(throwable -> 
                        throwable instanceof RuntimeException &&
                        throwable.getMessage().contains("Error al obtener clientes"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería manejar errores al buscar clientes por nombre")
    void deberiaManejarErroresAlBuscarClientesPorNombre() {
        // Given
        when(clienteRepository.buscarPorNombre("Juan"))
                .thenReturn(Flux.error(new RuntimeException("Error de base de datos")));
        
        // When & Then
        StepVerifier.create(clienteService.buscarPorNombre("Juan"))
                .expectErrorMatches(throwable -> 
                        throwable instanceof RuntimeException &&
                        throwable.getMessage().contains("Error al buscar clientes por nombre"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería lanzar excepción cuando el nombre está vacío")
    void deberiaLanzarExcepcionCuandoElNombreEstaVacio() {
        // When & Then
        StepVerifier.create(clienteService.buscarPorNombre(""))
                .expectErrorMatches(throwable -> 
                        throwable instanceof IllegalArgumentException &&
                        throwable.getMessage().contains("no puede estar vacío"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería lanzar excepción cuando el nombre es null")
    void deberiaLanzarExcepcionCuandoElNombreEsNull() {
        // When & Then
        StepVerifier.create(clienteService.buscarPorNombre(null))
                .expectErrorMatches(throwable -> 
                        throwable instanceof IllegalArgumentException &&
                        throwable.getMessage().contains("no puede estar vacío"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería lanzar excepción cuando el nombre solo tiene espacios")
    void deberiaLanzarExcepcionCuandoElNombreSoloTieneEspacios() {
        // When & Then
        StepVerifier.create(clienteService.buscarPorNombre("   "))
                .expectErrorMatches(throwable -> 
                        throwable instanceof IllegalArgumentException &&
                        throwable.getMessage().contains("no puede estar vacío"))
                .verify();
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
                cliente.fechaCreacion(),
                true
        );
        
        Cliente clienteActualizado = new Cliente(
                1L,
                "Juan Carlos",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                cliente.fechaCreacion(),
                true
        );
        
        when(clienteRepository.findById(1L)).thenReturn(Mono.just(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(Mono.just(clienteActualizado));
        
        // When & Then
        StepVerifier.create(clienteService.actualizar(1L, clienteActualizadoDTO))
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.id()).isEqualTo(1L);
                    assertThat(dto.nombre()).isEqualTo("Juan Carlos");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería eliminar un cliente (soft delete)")
    void deberiaEliminarCliente() {
        // Given
        Cliente clienteInactivo = new Cliente(
                1L,
                cliente.nombre(),
                cliente.apellido(),
                cliente.email(),
                cliente.documentoIdentidad(),
                cliente.fechaCreacion(),
                false
        );
        
        when(clienteRepository.findById(1L)).thenReturn(Mono.just(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(Mono.just(clienteInactivo));
        
        // When & Then
        StepVerifier.create(clienteService.eliminar(1L))
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería buscar clientes por nombre")
    void deberiaBuscarClientesPorNombre() {
        // Given
        when(clienteRepository.buscarPorNombre("Juan"))
                .thenReturn(Flux.just(cliente));
        
        // When & Then
        StepVerifier.create(clienteService.buscarPorNombre("Juan"))
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.nombre()).contains("Juan");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería actualizar cliente con activo null preservando el valor existente")
    void deberiaActualizarClienteConActivoNullPreservandoValorExistente() {
        // Given
        ClienteDTO clienteActualizadoDTO = new ClienteDTO(
                1L,
                "Juan Carlos",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                cliente.fechaCreacion(),
                null // activo null
        );
        
        Cliente clienteActualizado = new Cliente(
                1L,
                "Juan Carlos",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                cliente.fechaCreacion(),
                true // Preserva el valor existente
        );
        
        when(clienteRepository.findById(1L)).thenReturn(Mono.just(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(Mono.just(clienteActualizado));
        
        // When & Then
        StepVerifier.create(clienteService.actualizar(1L, clienteActualizadoDTO))
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.nombre()).isEqualTo("Juan Carlos");
                })
                .verifyComplete();
    }
    
    @Test
    @DisplayName("Debería manejar errores al actualizar cliente")
    void deberiaManejarErroresAlActualizarCliente() {
        // Given
        ClienteDTO clienteActualizadoDTO = new ClienteDTO(
                1L,
                "Juan",
                "Pérez",
                "juan.perez@email.com",
                "12345678",
                LocalDateTime.now(),
                true
        );
        
        when(clienteRepository.findById(1L))
                .thenReturn(Mono.error(new RuntimeException("Error de base de datos")));
        
        // When & Then
        StepVerifier.create(clienteService.actualizar(1L, clienteActualizadoDTO))
                .expectErrorMatches(throwable -> 
                        throwable instanceof RuntimeException &&
                        throwable.getMessage().contains("Error al actualizar cliente"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería manejar errores al eliminar cliente")
    void deberiaManejarErroresAlEliminarCliente() {
        // Given
        when(clienteRepository.findById(1L))
                .thenReturn(Mono.error(new RuntimeException("Error de base de datos")));
        
        // When & Then
        StepVerifier.create(clienteService.eliminar(1L))
                .expectErrorMatches(throwable -> 
                        throwable instanceof RuntimeException &&
                        throwable.getMessage().contains("Error al eliminar cliente"))
                .verify();
    }
    
    @Test
    @DisplayName("Debería buscar múltiples clientes por nombre")
    void deberiaBuscarMultiplesClientesPorNombre() {
        // Given
        Cliente cliente2 = new Cliente(
                2L,
                "Juan",
                "García",
                "juan.garcia@email.com",
                "87654321",
                LocalDateTime.now(),
                true
        );
        
        when(clienteRepository.buscarPorNombre("Juan"))
                .thenReturn(Flux.just(cliente, cliente2));
        
        // When & Then
        StepVerifier.create(clienteService.buscarPorNombre("Juan"))
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.nombre()).isEqualTo("Juan");
                })
                .assertNext(dto -> {
                    assertThat(dto).isNotNull();
                    assertThat(dto.nombre()).isEqualTo("Juan");
                    assertThat(dto.apellido()).isEqualTo("García");
                })
                .verifyComplete();
    }
}

