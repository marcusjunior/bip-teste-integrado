package com.example.backend.domain.port.in;

import com.example.backend.domain.model.Beneficio;

import java.math.BigDecimal;
import java.util.List;

public interface BeneficioUseCase {

    List<Beneficio> listarTodos();

    Beneficio buscarPorId(Long id);

    Beneficio criar(Beneficio beneficio);

    Beneficio atualizar(Long id, Beneficio beneficio);

    void remover(Long id);

    void transferir(Long origemId, Long destinoId, BigDecimal valor);
}

