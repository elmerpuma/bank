package com.banco.cuenta.controller;

import com.banco.cuenta.exception.*;
import com.banco.cuenta.model.CuentaDTO;
import com.banco.cuenta.service.CuentaService;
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

import java.math.BigDecimal;
import java.util.function.Function;

/**
 * Controlador REST reactivo para Cuenta
 * Utiliza WebFlux para endpoints no bloqueantes
 */
@RestController
@RequestMapping("/api/v1/cuentas")
@Tag(name = "Cuentas", description = "API para gestión de cuentas bancarias")
public class CuentaController {
    
    private final CuentaService cuentaService;
    
    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }
    
    // Función funcional para manejo de errores
    private static final Function<Throwable, Mono<ResponseEntity<CuentaDTO>>> MANEJAR_ERROR = 
            error -> {
                if (error instanceof CuentaNotFoundException) {
                    return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
                }
                if (error instanceof ClienteNoEncontradoException) {
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
                }
                if (error instanceof CuentaDuplicadaException) {
                    return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).build());
                }
                if (error instanceof SaldoInsuficienteException) {
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
                }
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
            };
    
    /**
     * Obtiene todas las cuentas
     * Endpoint reactivo no bloqueante
     */
    @Operation(summary = "Obtener todas las cuentas", description = "Retorna una lista de todas las cuentas registradas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de cuentas obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class)))
    })
    @GetMapping
    public Mono<ResponseEntity<Flux<CuentaDTO>>> obtenerTodas() {
        return Mono.just(ResponseEntity.ok(cuentaService.obtenerTodas()));
    }
    
    /**
     * Obtiene una cuenta por ID
     */
    @Operation(summary = "Obtener cuenta por ID", description = "Retorna una cuenta específica por su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cuenta encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public Mono<ResponseEntity<CuentaDTO>> obtenerPorId(
            @Parameter(description = "ID de la cuenta", required = true, example = "1")
            @PathVariable Long id) {
        return cuentaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Obtiene cuentas por cliente ID
     */
    @Operation(summary = "Obtener cuentas por cliente", description = "Retorna todas las cuentas activas de un cliente específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de cuentas del cliente obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class)))
    })
    @GetMapping("/cliente/{clienteId}")
    public Mono<ResponseEntity<Flux<CuentaDTO>>> obtenerPorClienteId(
            @Parameter(description = "ID del cliente", required = true, example = "1")
            @PathVariable Long clienteId) {
        return Mono.just(ResponseEntity.ok(cuentaService.obtenerPorClienteId(clienteId)));
    }
    
    /**
     * Obtiene cuentas activas
     */
    @Operation(summary = "Obtener cuentas activas", description = "Retorna una lista de todas las cuentas activas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de cuentas activas obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class)))
    })
    @GetMapping("/activas")
    public Mono<ResponseEntity<Flux<CuentaDTO>>> obtenerActivas() {
        return Mono.just(ResponseEntity.ok(cuentaService.obtenerActivas()));
    }
    
    /**
     * Crea una nueva cuenta
     */
    @Operation(summary = "Crear nueva cuenta", description = "Crea una nueva cuenta bancaria. Valida que el cliente exista y esté activo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cuenta creada exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de validación inválidos o cliente no encontrado"),
            @ApiResponse(responseCode = "409", description = "Cuenta duplicada (número de cuenta ya existe)"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public Mono<ResponseEntity<CuentaDTO>> crear(
            @Parameter(description = "Datos de la cuenta a crear", required = true)
            @Valid @RequestBody CuentaDTO cuentaDTO) {
        return cuentaService.crear(cuentaDTO)
                .map(cuenta -> ResponseEntity.status(HttpStatus.CREATED).body(cuenta))
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Actualiza una cuenta existente
     */
    @Operation(summary = "Actualizar cuenta", description = "Actualiza los datos de una cuenta existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cuenta actualizada exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de validación inválidos"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public Mono<ResponseEntity<CuentaDTO>> actualizar(
            @Parameter(description = "ID de la cuenta a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos actualizados de la cuenta", required = true)
            @Valid @RequestBody CuentaDTO cuentaDTO) {
        return cuentaService.actualizar(id, cuentaDTO)
                .map(ResponseEntity::ok)
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Deposita dinero en una cuenta
     */
    @Operation(summary = "Depositar dinero", description = "Deposita una cantidad de dinero en una cuenta específica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Depósito realizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class))),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/depositar")
    public Mono<ResponseEntity<CuentaDTO>> depositar(
            @Parameter(description = "ID de la cuenta", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Monto a depositar", required = true, example = "500.00")
            @RequestParam BigDecimal monto) {
        return cuentaService.depositar(id, monto)
                .map(ResponseEntity::ok)
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Retira dinero de una cuenta
     */
    @Operation(summary = "Retirar dinero", description = "Retira una cantidad de dinero de una cuenta específica. Valida que haya saldo suficiente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Retiro realizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CuentaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Saldo insuficiente"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/retirar")
    public Mono<ResponseEntity<CuentaDTO>> retirar(
            @Parameter(description = "ID de la cuenta", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Monto a retirar", required = true, example = "300.00")
            @RequestParam BigDecimal monto) {
        return cuentaService.retirar(id, monto)
                .map(ResponseEntity::ok)
                .onErrorResume(MANEJAR_ERROR);
    }
    
    /**
     * Elimina una cuenta (soft delete)
     */
    @Operation(summary = "Eliminar cuenta", description = "Elimina una cuenta (soft delete - marca como inactiva)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cuenta eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(
            @Parameter(description = "ID de la cuenta a eliminar", required = true, example = "1")
            @PathVariable Long id) {
        return cuentaService.eliminar(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .onErrorResume(error -> {
                    if (error instanceof CuentaNotFoundException) {
                        return Mono.just(ResponseEntity.notFound().build());
                    }
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }
}

