package com.banco.cuenta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicación principal del microservicio de Cuentas
 * Utiliza Spring WebFlux para programación reactiva
 */
@SpringBootApplication
public class CuentaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CuentaServiceApplication.class, args);
    }
}


