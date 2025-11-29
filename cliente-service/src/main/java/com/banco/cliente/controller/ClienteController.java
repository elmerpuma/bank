package com.banco.cliente.controller;

import com.banco.cliente.exception.ClienteDuplicadoException;
import com.banco.cliente.exception.ClienteNotFoundException;
import com.banco.cliente.model.ClienteDTO;
import com.banco.cliente.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.function.Function;

/**
 * Controlador REST reactivo para Cliente
 * Utiliza WebFlux para endpoints no bloqueantes
 */
@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "API para gestión de clientes bancarios")
public class ClienteController {
    
    private final ClienteService clienteService;
    
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }
    
    // Función funcional para manejo de errores
    private static final Function<Throwable, Mono<ResponseEntity<ClienteDTO>>> MANEJAR_ERROR = 
            error -> {
                if (error instanceof ClienteNotFoundException) {
                    return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .build());
                }
                if (error instanceof ClienteDuplicadoException) {
                    return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT)
                            .build());
                }
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .build());
            };
    
    /**
     * Obtiene todos los clientes
     * Endpoint reactivo no bloqueante
     */
    @Operation(summary = "Obtener todos los clientes", description = "Retorna una lista de todos los clientes registrados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class)))
    })
    @GetMapping
    public Mono<ResponseEntity<Flux<ClienteDTO>>> obtenerTodos() {
        return Mono.just(ResponseEntity.ok(clienteService.obtenerTodos()));
    }
    
    /**
     * Obtiene un cliente por ID
     */
    @Operation(summary = "Obtener cliente por ID", description = "Retorna un cliente específico por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ClienteDTO>> obtenerPorId(
            @Parameter(description = "ID del cliente", required = true, example = "1")
            @PathVariable Long id) {
        return clienteService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Obtiene clientes activos
     */
    @Operation(summary = "Obtener clientes activos", description = "Retorna una lista de todos los clientes activos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de clientes activos obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class)))
    })
    @GetMapping("/activos")
    public Mono<ResponseEntity<Flux<ClienteDTO>>> obtenerActivos() {
        return Mono.just(ResponseEntity.ok(clienteService.obtenerActivos()));
    }
    
    /**
     * Busca clientes por nombre
     */
    @Operation(summary = "Buscar clientes por nombre", description = "Busca clientes cuyo nombre o apellido coincida con el parámetro")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "El nombre no puede estar vacío")
    })
    @GetMapping("/buscar")
    public Mono<ResponseEntity<Flux<ClienteDTO>>> buscarPorNombre(
            @Parameter(description = "Nombre o apellido a buscar", required = true, example = "Juan")
            @RequestParam String nombre) {
        return Mono.just(ResponseEntity.ok(clienteService.buscarPorNombre(nombre)));
    }
    
    /**
     * Crea un nuevo cliente
     */
    @Operation(summary = "Crear nuevo cliente", description = "Crea un nuevo cliente en el sistema. El ID se genera automáticamente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de validación inválidos"),
            @ApiResponse(responseCode = "409", description = "Cliente duplicado (email o documento ya existe)"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public Mono<ResponseEntity<ClienteDTO>> crear(
            @Parameter(description = "Datos del cliente a crear", required = true)
            @Valid @RequestBody ClienteDTO clienteDTO) {
        return clienteService.crear(clienteDTO)
                .map(cliente -> ResponseEntity.status(HttpStatus.CREATED).body(cliente))
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Actualiza un cliente existente
     */
    @Operation(summary = "Actualizar cliente", description = "Actualiza los datos de un cliente existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ClienteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de validación inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public Mono<ResponseEntity<ClienteDTO>> actualizar(
            @Parameter(description = "ID del cliente a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos actualizados del cliente", required = true)
            @Valid @RequestBody ClienteDTO clienteDTO) {
        return clienteService.actualizar(id, clienteDTO)
                .map(ResponseEntity::ok)
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Elimina un cliente (soft delete)
     */
    @Operation(summary = "Eliminar cliente", description = "Elimina un cliente (soft delete - marca como inactivo)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cliente eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(
            @Parameter(description = "ID del cliente a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        return clienteService.eliminar(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .onErrorResume(error -> {
                    if (error instanceof ClienteNotFoundException) {
                        return Mono.just(ResponseEntity.notFound().build());
                    }
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }
}

