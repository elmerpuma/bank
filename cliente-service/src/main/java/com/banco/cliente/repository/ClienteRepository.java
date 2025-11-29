package com.banco.cliente.repository;

import com.banco.cliente.model.Cliente;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Repositorio reactivo para Cliente
 * Utiliza R2DBC para acceso no bloqueante a la base de datos
 */
@Repository
public interface ClienteRepository extends ReactiveCrudRepository<Cliente, Long> {
     // Busca clientes por email usando programación reactiva
    @Query("SELECT * FROM clientes WHERE email = :email")
    Mono<Cliente> findByEmail(String email);
     // Busca clientes por documento de identidad
    @Query("SELECT * FROM clientes WHERE documento_identidad = :documentoIdentidad")
    Mono<Cliente> findByDocumentoIdentidad(String documentoIdentidad);
     // Busca clientes activos usando Streams funcionales
    @Query("SELECT * FROM clientes WHERE activo = true")
    Flux<Cliente> findAllActivos();
     // Busca clientes por nombre usando LIKE
    @Query("SELECT * FROM clientes WHERE nombre LIKE :nombre OR apellido LIKE :nombre")
    Flux<Cliente> buscarPorNombre(String nombre);
}

