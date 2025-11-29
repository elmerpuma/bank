package com.banco.cliente.service;

import com.banco.cliente.exception.ClienteNotFoundException;
import com.banco.cliente.exception.ClienteDuplicadoException;
import com.banco.cliente.model.Cliente;
import com.banco.cliente.model.ClienteDTO;
import com.banco.cliente.repository.ClienteRepository;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Servicio de Cliente con programación funcional y reactiva
 * Utiliza Optional, Streams, Lambdas y Programación Reactiva
 */
@Service
public class ClienteService {
    
    private final ClienteRepository clienteRepository;
    private final DatabaseClient databaseClient;
    
    public ClienteService(ClienteRepository clienteRepository, DatabaseClient databaseClient) {
        this.clienteRepository = clienteRepository;
        this.databaseClient = databaseClient;
    }
    
    // Predicados funcionales para validaciones
    private static final Predicate<Cliente> ES_CLIENTE_ACTIVO = Cliente::estaActivo;
    
    // Supplier para mensajes de error
    private static final Supplier<String> MENSAJE_CLIENTE_NO_ENCONTRADO = 
            () -> "Cliente no encontrado";
    

     // Obtiene todos los clientes
    public Flux<ClienteDTO> obtenerTodos() {
        return clienteRepository.findAll()
                .map(ClienteDTO::transforma)
                .onErrorResume(error -> {
                    // Manejo funcional de errores
                    return Flux.error(new RuntimeException("Error al obtener clientes", error));
                });
    }

     // Obtiene un cliente por ID
    public Mono<ClienteDTO> obtenerPorId(Long id) {
        return clienteRepository.findById(id)
                .map(ClienteDTO::transforma)
                .switchIfEmpty(Mono.error(new ClienteNotFoundException(
                        MENSAJE_CLIENTE_NO_ENCONTRADO.get() + " con ID: " + id)))
                .onErrorMap(error -> error instanceof ClienteNotFoundException 
                        ? error 
                        : new RuntimeException("Error al obtener cliente", error));
    }
    
    /**
     * Obtiene clientes activos
     */
    public Flux<ClienteDTO> obtenerActivos() {
        return clienteRepository.findAllActivos()
                .filter(ES_CLIENTE_ACTIVO)
                .map(ClienteDTO::transforma)
                .onErrorResume(error -> Flux.error(
                        new RuntimeException("Error al obtener clientes activos", error)));
    }
    

    // Busca clientes por nombre
    public Flux<ClienteDTO> buscarPorNombre(String nombre) {
        // Validar que el nombre no sea null o vacío antes de procesar
        if (nombre == null || nombre.trim().isEmpty()) {
            return Flux.error(new IllegalArgumentException("El nombre no puede estar vacío"));
        }
        
        return clienteRepository.buscarPorNombre(nombre)
                .map(ClienteDTO::transforma)
                .onErrorResume(error -> {
                    // Si es IllegalArgumentException, propagarlo directamente
                    if (error instanceof IllegalArgumentException) {
                        return Flux.error(error);
                    }
                    return Flux.error(new RuntimeException("Error al buscar clientes por nombre", error));
                });
    }

     // Crea un nuevo cliente con validaciones funcionales
    // El ID se genera automáticamente por H2 usando AUTO_INCREMENT
    public Mono<ClienteDTO> crear(ClienteDTO clienteDTO) {
        return validarClienteNoExiste(clienteDTO.email(), clienteDTO.documentoIdentidad())
                .then(Mono.just(clienteDTO))
                .flatMap(dto -> {
                    // Usar DatabaseClient para insertar sin ID, luego obtener el ID generado
                    LocalDateTime fechaCreacion = dto.fechaCreacion() != null ? dto.fechaCreacion() : LocalDateTime.now();
                    Boolean activo = dto.activo() != null ? dto.activo() : true;
                    
                    return databaseClient.sql(
                            "INSERT INTO clientes (nombre, apellido, email, documento_identidad, fecha_creacion, activo) " +
                            "VALUES (:nombre, :apellido, :email, :documentoIdentidad, :fechaCreacion, :activo)")
                            .bind("nombre", dto.nombre())
                            .bind("apellido", dto.apellido())
                            .bind("email", dto.email())
                            .bind("documentoIdentidad", dto.documentoIdentidad())
                            .bind("fechaCreacion", fechaCreacion)
                            .bind("activo", activo)
                            .fetch()
                            .rowsUpdated()
                            .flatMap(rowsUpdated -> {
                                // Buscar el cliente recién insertado por email para obtener el ID generado
                                return clienteRepository.findByEmail(dto.email());
                            });
                })
                .map(ClienteDTO::transforma)
                .doOnError(error -> {
                    // Log para debugging
                    System.err.println("Error al crear cliente: " + error.getClass().getSimpleName() + " - " + error.getMessage());
                    if (error.getCause() != null) {
                        System.err.println("Causa: " + error.getCause().getMessage());
                    }
                })
                .onErrorMap(error -> {
                    if (error instanceof ClienteDuplicadoException) {
                        return error;
                    }
                    return new RuntimeException("Error al crear cliente: " + error.getMessage(), error);
                });
    }
    

   //Actualiza un cliente existente
    public Mono<ClienteDTO> actualizar(Long id, ClienteDTO clienteDTO) {
        return clienteRepository.findById(id)
                .switchIfEmpty(Mono.error(new ClienteNotFoundException(
                        MENSAJE_CLIENTE_NO_ENCONTRADO.get() + " con ID: " + id)))
                .flatMap(clienteExistente -> {
                    Cliente clienteActualizado = new Cliente(
                            id,
                            clienteDTO.nombre(),
                            clienteDTO.apellido(),
                            clienteDTO.email(),
                            clienteDTO.documentoIdentidad(),
                            clienteExistente.fechaCreacion(),
                            clienteDTO.activo() != null ? clienteDTO.activo() : clienteExistente.activo()
                    );
                    return clienteRepository.save(clienteActualizado);
                })
                .map(ClienteDTO::transforma)
                .onErrorMap(error -> error instanceof ClienteNotFoundException 
                        ? error 
                        : new RuntimeException("Error al actualizar cliente", error));
    }
    

     // Elimina un cliente (soft delete) usando programación reactiva
    public Mono<Void> eliminar(Long id) {
        return clienteRepository.findById(id)
                .switchIfEmpty(Mono.error(new ClienteNotFoundException(
                        MENSAJE_CLIENTE_NO_ENCONTRADO.get() + " con ID: " + id)))
                .flatMap(cliente -> {
                    Cliente clienteInactivo = new Cliente(
                            cliente.id(),
                            cliente.nombre(),
                            cliente.apellido(),
                            cliente.email(),
                            cliente.documentoIdentidad(),
                            cliente.fechaCreacion(),
                            false
                    );
                    return clienteRepository.save(clienteInactivo);
                })
                .then()
                .onErrorMap(error -> error instanceof ClienteNotFoundException 
                        ? error 
                        : new RuntimeException("Error al eliminar cliente", error));
    }
    

     // Valida que no exista un cliente con el mismo email o documento

    private Mono<Void> validarClienteNoExiste(String email, String documentoIdentidad) {
        return Mono.zip(
                clienteRepository.findByEmail(email)
                        .hasElement()
                        .onErrorReturn(false),
                clienteRepository.findByDocumentoIdentidad(documentoIdentidad)
                        .hasElement()
                        .onErrorReturn(false)
        )
        .flatMap(tuple -> {
            Boolean emailExiste = tuple.getT1();
            Boolean documentoExiste = tuple.getT2();
            
            if (Boolean.TRUE.equals(emailExiste)) {
                return Mono.error(new ClienteDuplicadoException(
                        "Ya existe un cliente con el email: " + email));
            }
            if (Boolean.TRUE.equals(documentoExiste)) {
                return Mono.error(new ClienteDuplicadoException(
                        "Ya existe un cliente con el documento: " + documentoIdentidad));
            }
            return Mono.empty();
        });
    }


}

