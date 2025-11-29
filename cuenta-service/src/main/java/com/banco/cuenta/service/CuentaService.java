package com.banco.cuenta.service;

import com.banco.cuenta.client.ClienteClient;
import com.banco.cuenta.exception.CuentaNotFoundException;
import com.banco.cuenta.exception.CuentaDuplicadaException;
import com.banco.cuenta.exception.ClienteNoEncontradoException;
import com.banco.cuenta.exception.SaldoInsuficienteException;
import com.banco.cuenta.model.Cuenta;
import com.banco.cuenta.model.CuentaDTO;
import com.banco.cuenta.repository.CuentaRepository;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Servicio de Cuenta con programación funcional y reactiva
 * Se comunica con el microservicio de Clientes usando WebClient
 */
@Service
public class CuentaService {
    
    private final CuentaRepository cuentaRepository;
    private final ClienteClient clienteClient;
    private final DatabaseClient databaseClient;
    
    public CuentaService(CuentaRepository cuentaRepository, ClienteClient clienteClient, DatabaseClient databaseClient) {
        this.cuentaRepository = cuentaRepository;
        this.clienteClient = clienteClient;
        this.databaseClient = databaseClient;
    }
    
    // Predicados funcionales para validaciones
    private static final Predicate<Cuenta> ES_CUENTA_ACTIVA = Cuenta::estaActiva;
    private static final Predicate<BigDecimal> ES_MONTO_VALIDO = 
            monto -> monto != null && monto.compareTo(BigDecimal.ZERO) > 0;
    
    // Supplier para mensajes de error
    private static final Supplier<String> MENSAJE_CUENTA_NO_ENCONTRADA = 
            () -> "Cuenta no encontrada";
    

     // Obtiene todas las cuentas usando programación reactiva
    public Flux<CuentaDTO> obtenerTodas() {
        return cuentaRepository.findAll()
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorResume(error -> Flux.error(
                        new RuntimeException("Error al obtener cuentas", error)));
    }

     // Obtiene una cuenta por ID usando Optional y programación reactiva

    public Mono<CuentaDTO> obtenerPorId(Long id) {
        return cuentaRepository.findById(id)
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .switchIfEmpty(Mono.error(new CuentaNotFoundException(
                        MENSAJE_CUENTA_NO_ENCONTRADA.get() + " con ID: " + id)))
                .onErrorMap(error -> error instanceof CuentaNotFoundException 
                        ? error 
                        : new RuntimeException("Error al obtener cuenta", error));
    }
    

    // Obtiene cuentas por cliente ID

    public Flux<CuentaDTO> obtenerPorClienteId(Long clienteId) {
        return cuentaRepository.findByClienteId(clienteId)
                .filter(ES_CUENTA_ACTIVA)
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorResume(error -> Flux.error(
                        new RuntimeException("Error al obtener cuentas del cliente", error)));
    }
    

     // Obtiene cuentas activas

    public Flux<CuentaDTO> obtenerActivas() {
        return cuentaRepository.findAllActivas()
                .filter(ES_CUENTA_ACTIVA)
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorResume(error -> Flux.error(
                        new RuntimeException("Error al obtener cuentas activas", error)));
    }
    

     // Crea una nueva cuenta con validaciones funcionales
    //Valida que el cliente exista en el microservicio de clientes

    // Crea una nueva cuenta con validaciones funcionales
    // El ID se genera automáticamente por H2 usando AUTO_INCREMENT
    public Mono<CuentaDTO> crear(CuentaDTO cuentaDTO) {
        return validarClienteExiste(cuentaDTO.clienteId())
                .then(validarCuentaNoExiste(cuentaDTO.numeroCuenta()))
                .then(Mono.just(cuentaDTO))
                .flatMap(dto -> {
                    // Usar DatabaseClient para insertar sin ID, luego obtener el ID generado
                    BigDecimal saldo = dto.saldo() != null ? dto.saldo() : BigDecimal.ZERO;
                    LocalDateTime fechaCreacion = dto.fechaCreacion() != null ? dto.fechaCreacion() : LocalDateTime.now();
                    Boolean activa = dto.activa() != null ? dto.activa() : true;
                    
                    return databaseClient.sql(
                            "INSERT INTO cuentas (cliente_id, numero_cuenta, tipo_cuenta, saldo, fecha_creacion, activa) " +
                            "VALUES (:clienteId, :numeroCuenta, :tipoCuenta, :saldo, :fechaCreacion, :activa)")
                            .bind("clienteId", dto.clienteId())
                            .bind("numeroCuenta", dto.numeroCuenta())
                            .bind("tipoCuenta", dto.tipoCuenta().name())
                            .bind("saldo", saldo)
                            .bind("fechaCreacion", fechaCreacion)
                            .bind("activa", activa)
                            .fetch()
                            .rowsUpdated()
                            .flatMap(rowsUpdated -> {
                                // Buscar la cuenta recién insertada por número de cuenta para obtener el ID generado
                                return cuentaRepository.findByNumeroCuenta(dto.numeroCuenta());
                            });
                })
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorMap(error -> {
                    if (error instanceof ClienteNoEncontradoException 
                            || error instanceof CuentaDuplicadaException) {
                        return error;
                    }
                    return new RuntimeException("Error al crear cuenta", error);
                });
    }
    

     // Actualiza una cuenta existente

    public Mono<CuentaDTO> actualizar(Long id, CuentaDTO cuentaDTO) {
        return cuentaRepository.findById(id)
                .switchIfEmpty(Mono.error(new CuentaNotFoundException(
                        MENSAJE_CUENTA_NO_ENCONTRADA.get() + " con ID: " + id)))
                .flatMap(cuentaExistente -> {
                    Cuenta cuentaActualizada = new Cuenta(
                            id,
                            cuentaDTO.clienteId() != null ? cuentaDTO.clienteId() : cuentaExistente.clienteId(),
                            cuentaDTO.numeroCuenta() != null ? cuentaDTO.numeroCuenta() : cuentaExistente.numeroCuenta(),
                            cuentaDTO.tipoCuenta() != null ? cuentaDTO.tipoCuenta() : cuentaExistente.tipoCuenta(),
                            cuentaDTO.saldo() != null ? cuentaDTO.saldo() : cuentaExistente.saldo(),
                            cuentaExistente.fechaCreacion(),
                            cuentaDTO.activa() != null ? cuentaDTO.activa() : cuentaExistente.activa()
                    );
                    return cuentaRepository.save(cuentaActualizada);
                })
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorMap(error -> error instanceof CuentaNotFoundException 
                        ? error 
                        : new RuntimeException("Error al actualizar cuenta", error));
    }
    

     // Deposita dinero en una cuenta

    public Mono<CuentaDTO> depositar(Long cuentaId, BigDecimal monto) {
        return Mono.just(monto)
                .filter(ES_MONTO_VALIDO)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("El monto debe ser mayor a cero")))
                .flatMap(m -> cuentaRepository.findById(cuentaId))
                .switchIfEmpty(Mono.error(new CuentaNotFoundException(
                        MENSAJE_CUENTA_NO_ENCONTRADA.get() + " con ID: " + cuentaId)))
                .filter(ES_CUENTA_ACTIVA)
                .switchIfEmpty(Mono.error(new IllegalStateException("La cuenta no está activa")))
                .map(cuenta -> {
                    BigDecimal nuevoSaldo = cuenta.saldo().add(monto);
                    return new Cuenta(
                            cuenta.id(),
                            cuenta.clienteId(),
                            cuenta.numeroCuenta(),
                            cuenta.tipoCuenta(),
                            nuevoSaldo,
                            cuenta.fechaCreacion(),
                            cuenta.activa()
                    );
                })
                .flatMap(cuentaRepository::save)
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorMap(error -> {
                    if (error instanceof CuentaNotFoundException) {
                        return error;
                    }
                    return new RuntimeException("Error al depositar", error);
                });
    }
    

      // Retira dinero de una cuenta

    public Mono<CuentaDTO> retirar(Long cuentaId, BigDecimal monto) {
        return Mono.just(monto)
                .filter(ES_MONTO_VALIDO)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("El monto debe ser mayor a cero")))
                .flatMap(m -> cuentaRepository.findById(cuentaId))
                .switchIfEmpty(Mono.error(new CuentaNotFoundException(
                        MENSAJE_CUENTA_NO_ENCONTRADA.get() + " con ID: " + cuentaId)))
                .filter(ES_CUENTA_ACTIVA)
                .switchIfEmpty(Mono.error(new IllegalStateException("La cuenta no está activa")))
                .filter(cuenta -> cuenta.tieneSaldoSuficiente(monto))
                .switchIfEmpty(Mono.error(new SaldoInsuficienteException(
                        "Saldo insuficiente para realizar el retiro")))
                .map(cuenta -> {
                    BigDecimal nuevoSaldo = cuenta.saldo().subtract(monto);
                    return new Cuenta(
                            cuenta.id(),
                            cuenta.clienteId(),
                            cuenta.numeroCuenta(),
                            cuenta.tipoCuenta(),
                            nuevoSaldo,
                            cuenta.fechaCreacion(),
                            cuenta.activa()
                    );
                })
                .flatMap(cuentaRepository::save)
                .map(CuentaDTO::transformar)
                .flatMap(this::enriquecerConInfoCliente)
                .onErrorMap(error -> {
                    if (error instanceof CuentaNotFoundException 
                            || error instanceof SaldoInsuficienteException) {
                        return error;
                    }
                    return new RuntimeException("Error al retirar", error);
                });
    }
    

     // Elimina una cuenta (soft delete)

    public Mono<Void> eliminar(Long id) {
        return cuentaRepository.findById(id)
                .switchIfEmpty(Mono.error(new CuentaNotFoundException(
                        MENSAJE_CUENTA_NO_ENCONTRADA.get() + " con ID: " + id)))
                .flatMap(cuenta -> {
                    Cuenta cuentaInactiva = new Cuenta(
                            cuenta.id(),
                            cuenta.clienteId(),
                            cuenta.numeroCuenta(),
                            cuenta.tipoCuenta(),
                            cuenta.saldo(),
                            cuenta.fechaCreacion(),
                            false
                    );
                    return cuentaRepository.save(cuentaInactiva);
                })
                .then()
                .onErrorMap(error -> error instanceof CuentaNotFoundException 
                        ? error 
                        : new RuntimeException("Error al eliminar cuenta", error));
    }
    
    /**
     * Enriquece el DTO de cuenta con información del cliente
     * Usa programación reactiva para obtener datos del microservicio de clientes
     */
    private Mono<CuentaDTO> enriquecerConInfoCliente(CuentaDTO cuentaDTO) {
        return clienteClient.obtenerClientePorId(cuentaDTO.clienteId())
                .map(cliente -> {
                    CuentaDTO.ClienteInfo clienteInfo = new CuentaDTO.ClienteInfo(
                            cliente.id(),
                            cliente.nombre(),
                            cliente.apellido(),
                            cliente.email()
                    );
                    return new CuentaDTO(
                            cuentaDTO.id(),
                            cuentaDTO.clienteId(),
                            cuentaDTO.numeroCuenta(),
                            cuentaDTO.tipoCuenta(),
                            cuentaDTO.saldo(),
                            cuentaDTO.fechaCreacion(),
                            cuentaDTO.activa(),
                            clienteInfo
                    );
                })
                .onErrorResume(error -> {
                    // Si hay error al obtener el cliente, retornar cuenta sin info del cliente
                    return Mono.just(cuentaDTO);
                });
    }
    

     // Valida que el cliente exista en el microservicio de clientes

    private Mono<Void> validarClienteExiste(Long clienteId) {
        return clienteClient.existeCliente(clienteId)
                .flatMap(existe -> {
                    if (!existe) {
                        return Mono.error(new ClienteNoEncontradoException(
                                "Cliente no encontrado con ID: " + clienteId));
                    }
                    return Mono.empty();
                });
    }
    

     // Valida que no exista una cuenta con el mismo número

    private Mono<Void> validarCuentaNoExiste(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .hasElement()
                .flatMap(existe -> {
                    if (existe) {
                        return Mono.error(new CuentaDuplicadaException(
                                "Ya existe una cuenta con el número: " + numeroCuenta));
                    }
                    return Mono.empty();
                });
    }
}

