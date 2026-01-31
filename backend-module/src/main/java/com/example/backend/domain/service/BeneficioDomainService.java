package com.example.backend.domain.service;

import com.example.backend.domain.exception.BeneficioNaoEncontradoException;
import com.example.backend.domain.exception.TransferenciaNegadaException;
import com.example.backend.domain.model.Beneficio;
import com.example.backend.domain.port.in.BeneficioUseCase;
import com.example.backend.domain.port.out.BeneficioRepositoryPort;
import com.example.backend.infrastructure.ejb.BeneficioEjbAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

public class BeneficioDomainService implements BeneficioUseCase {

    private static final Logger logger = LoggerFactory.getLogger(BeneficioDomainService.class);

    private final BeneficioRepositoryPort repositoryPort;
    private final BeneficioEjbAdapter ejbAdapter;

    public BeneficioDomainService(BeneficioRepositoryPort repositoryPort, BeneficioEjbAdapter ejbAdapter) {
        this.repositoryPort = repositoryPort;
        this.ejbAdapter = ejbAdapter;
    }

    @Override
    public List<Beneficio> listarTodos() {
        logger.info("Listando todos os benefícios");
        return repositoryPort.findAll();
    }

    @Override
    public Beneficio buscarPorId(Long id) {
        logger.info("Buscando benefício por ID: {}", id);
        return repositoryPort.findById(id)
                .orElseThrow(() -> {
                    logger.error("Benefício não encontrado: {}", id);
                    return new BeneficioNaoEncontradoException("Benefício não encontrado com ID: " + id);
                });
    }

    @Override
    public Beneficio criar(Beneficio beneficio) {
        logger.info("Criando novo benefício: {}", beneficio.getNome());
        Beneficio salvo = repositoryPort.save(beneficio);
        logger.info("Benefício criado com sucesso: ID={}", salvo.getId());
        return salvo;
    }

    @Override
    public Beneficio atualizar(Long id, Beneficio beneficio) {
        logger.info("Atualizando benefício: ID={}", id);

        Beneficio existente = repositoryPort.findById(id)
                .orElseThrow(() -> {
                    logger.error("Benefício não encontrado para atualização: {}", id);
                    return new BeneficioNaoEncontradoException("Benefício não encontrado com ID: " + id);
                });

        Beneficio atualizado = existente.atualizar(
                beneficio.getNome(),
                beneficio.getDescricao(),
                beneficio.getValor(),
                beneficio.getAtivo()
        );

        Beneficio salvo = repositoryPort.save(atualizado);
        logger.info("Benefício atualizado com sucesso: ID={}", id);
        return salvo;
    }

    @Override
    public void remover(Long id) {
        logger.info("Removendo benefício: ID={}", id);

        if (!repositoryPort.existsById(id)) {
            logger.error("Benefício não encontrado para remoção: {}", id);
            throw new BeneficioNaoEncontradoException("Benefício não encontrado com ID: " + id);
        }

        repositoryPort.deleteById(id);
        logger.info("Benefício removido com sucesso: ID={}", id);
    }

    @Override
    public void transferir(Long origemId, Long destinoId, BigDecimal valor) {
        logger.info("Delegando transferência para EJB: origem={}, destino={}, valor={}", origemId, destinoId, valor);

        try {
            ejbAdapter.transferir(origemId, destinoId, valor);
            logger.info("Transferência concluída com sucesso via EJB");
        } catch (IllegalArgumentException e) {
            logger.error("Erro na transferência: {}", e.getMessage());
            throw new TransferenciaNegadaException(e.getMessage());
        } catch (Exception e) {
            logger.error("Erro inesperado na transferência", e);
            throw new TransferenciaNegadaException("Erro ao realizar transferência: " + e.getMessage());
        }
    }
}

