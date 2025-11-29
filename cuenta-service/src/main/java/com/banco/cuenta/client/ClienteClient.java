package com.banco.cuenta.client;

import com.banco.cuenta.model.ClienteDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.function.Function;

/**
 * Cliente HTTP reactivo para comunicarse con el microservicio de Clientes
 * Utiliza WebClient en lugar de RestTemplate para programación reactiva
 */
@Component
public class ClienteClient {
    
    private static final Logger log = LoggerFactory.getLogger(ClienteClient.class);
    private final WebClient webClient;
    
    // Función funcional para manejo de errores
    private static final Function<Throwable, Mono<ClienteDTO>> MANEJAR_ERROR_CLIENTE = 
            error -> {
                log.error("Error al obtener cliente: {}", error.getMessage(), error);
                return Mono.error(new RuntimeException("Error al comunicarse con el servicio de clientes", error));
            };
    
    public ClienteClient(
            WebClient.Builder webClientBuilder,
            @Value("${cliente.service.url:http://localhost:8081}") String clienteServiceUrl) {
        this.webClient = webClientBuilder
                .baseUrl(clienteServiceUrl)
                .build();
    }
    
    /**
     * Obtiene un cliente por ID usando WebClient reactivo
     */
    public Mono<ClienteDTO> obtenerClientePorId(Long clienteId) {
        return webClient.get()
                .uri("/api/clientes/{id}", clienteId)
                .retrieve()
                .bodyToMono(ClienteDTO.class)
                .timeout(Duration.ofSeconds(5))
                .onErrorResume(MANEJAR_ERROR_CLIENTE)
                .doOnError(error -> log.error("Error al obtener cliente con ID: {}", clienteId, error));
    }
    
    /**
     * Verifica si un cliente existe usando programación reactiva
     */
    public Mono<Boolean> existeCliente(Long clienteId) {
        return obtenerClientePorId(clienteId)
                .map(cliente -> cliente.activo() != null && cliente.activo())
                .onErrorResume(error -> {
                    // Si es un error 404 (cliente no encontrado), retornar false
                    if (error instanceof org.springframework.web.reactive.function.client.WebClientResponseException.NotFound) {
                        log.debug("Cliente con ID {} no encontrado", clienteId);
                        return Mono.just(false);
                    }
                    // Para otros errores (servicio no disponible, timeout, etc.), propagar el error
                    log.error("Error al verificar existencia del cliente {}: {}", clienteId, error.getMessage());
                    return Mono.error(new RuntimeException("Error al comunicarse con el servicio de clientes: " + error.getMessage(), error));
                });
    }
}

