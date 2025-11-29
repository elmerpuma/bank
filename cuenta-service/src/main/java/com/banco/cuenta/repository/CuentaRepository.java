package com.banco.cuenta.repository;

import com.banco.cuenta.model.Cuenta;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Repositorio reactivo para Cuenta
 * Utiliza R2DBC para acceso no bloqueante a la base de datos
 */
@Repository
public interface CuentaRepository extends ReactiveCrudRepository<Cuenta, Long> {
     // Busca cuentas por cliente ID usando programación reactiva
    @Query("SELECT * FROM cuentas WHERE cliente_id = :clienteId")
    Flux<Cuenta> findByClienteId(Long clienteId);
    //Busca cuenta por número de cuenta
    @Query("SELECT * FROM cuentas WHERE numero_cuenta = :numeroCuenta")
    Mono<Cuenta> findByNumeroCuenta(String numeroCuenta);
     // Busca cuentas activas usando Streams funcionales
    @Query("SELECT * FROM cuentas WHERE activa = true")
    Flux<Cuenta> findAllActivas();
    // Busca cuentas activas por cliente ID
    @Query("SELECT * FROM cuentas WHERE cliente_id = :clienteId AND activa = true")
    Flux<Cuenta> findActivasByClienteId(Long clienteId);
}

