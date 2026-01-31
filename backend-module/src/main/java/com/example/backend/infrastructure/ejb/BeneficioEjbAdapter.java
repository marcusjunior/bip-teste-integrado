package com.example.backend.infrastructure.ejb;

import com.example.backend.domain.model.Beneficio;
import com.example.backend.domain.port.out.BeneficioRepositoryPort;
import com.example.ejb.BeneficioEjbService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class BeneficioEjbAdapter implements BeneficioRepositoryPort {

    private static final Logger logger = LoggerFactory.getLogger(BeneficioEjbAdapter.class);

    private final BeneficioEjbService ejbService;

    public BeneficioEjbAdapter(BeneficioEjbService ejbService) {
        this.ejbService = ejbService;
        logger.info("BeneficioEjbAdapter inicializado - usando EJB para persistência");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Beneficio> findAll() {
        logger.debug("Delegando findAll para EJB");
        return ejbService.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Beneficio> findById(Long id) {
        logger.debug("Delegando findById para EJB: {}", id);
        com.example.ejb.Beneficio entity = ejbService.findById(id);
        return Optional.ofNullable(entity).map(this::toDomain);
    }

    @Override
    public Optional<Beneficio> findByIdWithLock(Long id) {
        logger.debug("Delegando findById com lock para EJB: {}", id);
        com.example.ejb.Beneficio entity = ejbService.findById(id);
        return Optional.ofNullable(entity).map(this::toDomain);
    }

    @Override
    @Transactional
    public Beneficio save(Beneficio beneficio) {
        logger.debug("Delegando save para EJB: {}", beneficio.getNome());
        com.example.ejb.Beneficio entity = toEntity(beneficio);

        com.example.ejb.Beneficio saved;
        if (beneficio.getId() == null) {
            saved = ejbService.create(entity);
        } else {
            saved = ejbService.update(beneficio.getId(), entity);
        }

        return toDomain(saved);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        logger.debug("Delegando deleteById para EJB: {}", id);
        ejbService.delete(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        logger.debug("Verificando existência no EJB: {}", id);
        return ejbService.findById(id) != null;
    }

    @Transactional
    public void transferir(Long origemId, Long destinoId, BigDecimal valor) {
        logger.info("Delegando transferência para EJB: origem={}, destino={}, valor={}",
                    origemId, destinoId, valor);
        ejbService.transfer(origemId, destinoId, valor);
    }

    private Beneficio toDomain(com.example.ejb.Beneficio entity) {
        return new Beneficio(
                entity.getId(),
                entity.getNome(),
                entity.getDescricao(),
                entity.getValor(),
                entity.getAtivo(),
                entity.getVersion()
        );
    }

    private com.example.ejb.Beneficio toEntity(Beneficio domain) {
        return new com.example.ejb.Beneficio(
                domain.getId(),
                domain.getNome(),
                domain.getDescricao(),
                domain.getValor(),
                domain.getAtivo(),
                domain.getVersion()
        );
    }
}

