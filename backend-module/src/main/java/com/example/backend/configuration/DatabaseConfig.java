package com.example.backend.configuration;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.logging.Logger;

@Configuration
@EnableJpaAuditing // Enables automatic @CreatedDate and @LastModifiedDate support
public class DatabaseConfig {

    private static final Logger logger = Logger.getLogger(DatabaseConfig.class.getName());

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @PostConstruct
    public void logDatabaseConnection() {
        // This helps verify which DB you are connected to (Docker or Localhost)
        logger.info("=========================================");
        logger.info("DATABASE CONNECTION INITIALIZED");
        logger.info("Connected to URL: " + datasourceUrl);
        logger.info("=========================================");
    }
}