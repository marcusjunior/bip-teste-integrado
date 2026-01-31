package com.example.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.util.List;

@Stateless
public class BeneficioEjbService {

    private static final Logger logger = LoggerFactory.getLogger(BeneficioEjbService.class);

    @PersistenceContext
    private EntityManager em;

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        logger.info("Iniciando transferência: origem={}, destino={}, valor={}", fromId, toId, amount);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Valor de transferência inválido: {}", amount);
            throw new IllegalArgumentException("O valor da transferência deve ser maior que zero");
        }

        if (fromId == null || toId == null) {
            logger.error("IDs inválidos: origem={}, destino={}", fromId, toId);
            throw new IllegalArgumentException("IDs de origem e destino não podem ser nulos");
        }

        if (fromId.equals(toId)) {
            logger.error("Tentativa de transferência para a mesma conta: {}", fromId);
            throw new IllegalArgumentException("Não é possível transferir para o mesmo benefício");
        }

        Beneficio from = em.find(Beneficio.class, fromId, LockModeType.PESSIMISTIC_WRITE);
        if (from == null) {
            logger.error("Benefício de origem não encontrado: {}", fromId);
            throw new IllegalArgumentException("Benefício de origem não encontrado");
        }

        Beneficio to = em.find(Beneficio.class, toId, LockModeType.PESSIMISTIC_WRITE);
        if (to == null) {
            logger.error("Benefício de destino não encontrado: {}", toId);
            throw new IllegalArgumentException("Benefício de destino não encontrado");
        }

        if (!from.getAtivo()) {
            logger.error("Benefício de origem inativo: {}", fromId);
            throw new IllegalArgumentException("Benefício de origem está inativo");
        }

        if (!to.getAtivo()) {
            logger.error("Benefício de destino inativo: {}", toId);
            throw new IllegalArgumentException("Benefício de destino está inativo");
        }

        if (from.getValor().compareTo(amount) < 0) {
            logger.error("Saldo insuficiente: disponível={}, requerido={}", from.getValor(), amount);
            throw new IllegalArgumentException("Saldo insuficiente para transferência");
        }

        BigDecimal valorAnteriorOrigem = from.getValor();
        BigDecimal valorAnteriorDestino = to.getValor();

        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        em.merge(from);
        em.merge(to);

        logger.info("Transferência realizada com sucesso: origem {} ({} -> {}), destino {} ({} -> {})",
                fromId, valorAnteriorOrigem, from.getValor(),
                toId, valorAnteriorDestino, to.getValor());
    }

    public Beneficio findById(Long id) {
        logger.debug("Buscando benefício por ID: {}", id);
        Beneficio beneficio = em.find(Beneficio.class, id);
        if (beneficio == null) {
            logger.warn("Benefício não encontrado: {}", id);
        }
        return beneficio;
    }

    public List<Beneficio> findAll() {
        logger.debug("Listando todos os benefícios");
        return em.createQuery("SELECT b FROM Beneficio b", Beneficio.class).getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Beneficio create(Beneficio beneficio) {
        logger.info("Criando novo benefício: {}", beneficio.getNome());

        if (beneficio.getValor() == null || beneficio.getValor().compareTo(BigDecimal.ZERO) < 0) {
            logger.error("Valor inválido para benefício: {}", beneficio.getValor());
            throw new IllegalArgumentException("Valor do benefício não pode ser negativo");
        }

        em.persist(beneficio);
        logger.info("Benefício criado com sucesso: ID={}", beneficio.getId());
        return beneficio;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Beneficio update(Long id, Beneficio beneficio) {
        logger.info("Atualizando benefício: ID={}", id);

        Beneficio existing = em.find(Beneficio.class, id, LockModeType.OPTIMISTIC);
        if (existing == null) {
            logger.error("Benefício não encontrado para atualização: {}", id);
            throw new IllegalArgumentException("Benefício não encontrado");
        }

        if (beneficio.getValor() != null && beneficio.getValor().compareTo(BigDecimal.ZERO) < 0) {
            logger.error("Valor inválido para atualização: {}", beneficio.getValor());
            throw new IllegalArgumentException("Valor do benefício não pode ser negativo");
        }

        if (beneficio.getNome() != null) {
            existing.setNome(beneficio.getNome());
        }
        if (beneficio.getDescricao() != null) {
            existing.setDescricao(beneficio.getDescricao());
        }
        if (beneficio.getValor() != null) {
            existing.setValor(beneficio.getValor());
        }
        if (beneficio.getAtivo() != null) {
            existing.setAtivo(beneficio.getAtivo());
        }

        Beneficio updated = em.merge(existing);
        logger.info("Benefício atualizado com sucesso: ID={}", id);
        return updated;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void delete(Long id) {
        logger.info("Removendo benefício: ID={}", id);

        Beneficio beneficio = em.find(Beneficio.class, id);
        if (beneficio == null) {
            logger.error("Benefício não encontrado para remoção: {}", id);
            throw new IllegalArgumentException("Benefício não encontrado");
        }

        em.remove(beneficio);
        logger.info("Benefício removido com sucesso: ID={}", id);
    }
}
