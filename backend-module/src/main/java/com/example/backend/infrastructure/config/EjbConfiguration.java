package com.example.backend.infrastructure.config;

import com.example.ejb.BeneficioEjbService;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EjbConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(EjbConfiguration.class);

    @Bean
    public BeneficioEjbService beneficioEjbService(EntityManager entityManager) {
        logger.info("Configurando BeneficioEjbService como bean Spring");
        BeneficioEjbService ejbService = new BeneficioEjbService();

        try {
            java.lang.reflect.Field emField = BeneficioEjbService.class.getDeclaredField("em");
            emField.setAccessible(true);
            emField.set(ejbService, entityManager);
            logger.info("EntityManager injetado no EJB Service com sucesso");
        } catch (Exception e) {
            logger.error("Erro ao injetar EntityManager no EJB Service", e);
            throw new RuntimeException("Falha ao configurar EJB Service", e);
        }

        return ejbService;
    }
}

