package com.banco.cliente.config;

import io.r2dbc.h2.H2ConnectionFactory;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.core.DatabaseClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias para DatabaseConfig
 * Utiliza JUnit 5
 */
@DisplayName("Pruebas de Configuración de Base de Datos")
class DatabaseConfigTest {
    
    private DatabaseConfig databaseConfig;
    
    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        databaseConfig = new DatabaseConfig();
    }
    
    @Test
    @DisplayName("Debería crear ConnectionFactoryInitializer")
    void deberiaCrearConnectionFactoryInitializer() {
        // Given
        ConnectionFactory connectionFactory = H2ConnectionFactory.inMemory("testdb");
        
        // When
        ConnectionFactoryInitializer initializer = databaseConfig.initializer(connectionFactory);
        
        // Then
        assertThat(initializer).isNotNull();
    }
    
    @Test
    @DisplayName("Debería crear DatabaseClient")
    void deberiaCrearDatabaseClient() {
        // Given
        ConnectionFactory connectionFactory = H2ConnectionFactory.inMemory("testdb2");
        
        // When
        DatabaseClient databaseClient = databaseConfig.databaseClient(connectionFactory);
        
        // Then
        assertThat(databaseClient).isNotNull();
    }
}

