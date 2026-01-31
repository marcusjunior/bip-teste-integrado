package com.example.backend.application.mapper;

import com.example.backend.application.dto.BeneficioRequest;
import com.example.backend.application.dto.BeneficioResponse;
import com.example.backend.domain.model.Beneficio;
import org.springframework.stereotype.Component;

@Component
public class BeneficioDtoMapper {

    public Beneficio toDomain(BeneficioRequest request) {
        if (request == null) {
            return null;
        }
        return Beneficio.builder()
                .nome(request.getNome())
                .descricao(request.getDescricao())
                .valor(request.getValor())
                .ativo(request.getAtivo() != null ? request.getAtivo() : true)
                .build();
    }

    public BeneficioResponse toResponse(Beneficio domain) {
        if (domain == null) {
            return null;
        }
        return BeneficioResponse.builder()
                .id(domain.getId())
                .nome(domain.getNome())
                .descricao(domain.getDescricao())
                .valor(domain.getValor())
                .ativo(domain.getAtivo())
                .version(domain.getVersion())
                .build();
    }
}

