package com.example.backend.infrastructure.config;

import com.example.backend.domain.port.in.BeneficioUseCase;
import com.example.backend.domain.port.out.BeneficioRepositoryPort;
import com.example.backend.domain.service.BeneficioDomainService;
import com.example.backend.infrastructure.ejb.BeneficioEjbAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public BeneficioUseCase beneficioUseCase(BeneficioRepositoryPort repositoryPort, BeneficioEjbAdapter ejbAdapter) {
        return new BeneficioDomainService(repositoryPort, ejbAdapter);
    }
}

