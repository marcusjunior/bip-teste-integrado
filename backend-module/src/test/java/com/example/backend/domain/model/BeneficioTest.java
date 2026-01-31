package com.example.backend.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BeneficioTest {

    @Test
    void deveCriarBeneficioComSucesso() {
        Beneficio beneficio = Beneficio.builder()
                .id(1L)
                .nome("Vale Alimentação")
                .descricao("Benefício alimentação")
                .valor(new BigDecimal("500.00"))
                .ativo(true)
                .version(0L)
                .build();

        assertNotNull(beneficio);
        assertEquals("Vale Alimentação", beneficio.getNome());
        assertEquals(new BigDecimal("500.00"), beneficio.getValor());
    }

    @Test
    void deveLancarExcecaoQuandoNomeVazio() {
        assertThrows(IllegalArgumentException.class, () ->
                Beneficio.builder()
                        .nome("")
                        .valor(new BigDecimal("500.00"))
                        .build()
        );
    }

    @Test
    void deveLancarExcecaoQuandoValorNegativo() {
        assertThrows(IllegalArgumentException.class, () ->
                Beneficio.builder()
                        .nome("Vale")
                        .valor(new BigDecimal("-100.00"))
                        .build()
        );
    }

    @Test
    void deveAumentarValorCorretamente() {
        Beneficio beneficio = Beneficio.builder()
                .id(1L)
                .nome("Vale")
                .valor(new BigDecimal("500.00"))
                .ativo(true)
                .build();

        Beneficio resultado = beneficio.aumentarValor(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("600.00"), resultado.getValor());
    }

    @Test
    void deveDiminuirValorCorretamente() {
        Beneficio beneficio = Beneficio.builder()
                .id(1L)
                .nome("Vale")
                .valor(new BigDecimal("500.00"))
                .ativo(true)
                .build();

        Beneficio resultado = beneficio.diminuirValor(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("400.00"), resultado.getValor());
    }

    @Test
    void deveTransferirQuandoSaldoSuficiente() {
        Beneficio origem = Beneficio.builder()
                .id(1L)
                .nome("Vale A")
                .valor(new BigDecimal("1000.00"))
                .ativo(true)
                .build();

        Beneficio destino = Beneficio.builder()
                .id(2L)
                .nome("Vale B")
                .valor(new BigDecimal("500.00"))
                .ativo(true)
                .build();

        Beneficio resultado = origem.transferirPara(destino, new BigDecimal("200.00"));

        assertEquals(new BigDecimal("800.00"), resultado.getValor());
    }

    @Test
    void deveLancarExcecaoQuandoSaldoInsuficiente() {
        Beneficio origem = Beneficio.builder()
                .id(1L)
                .nome("Vale A")
                .valor(new BigDecimal("100.00"))
                .ativo(true)
                .build();

        Beneficio destino = Beneficio.builder()
                .id(2L)
                .nome("Vale B")
                .valor(new BigDecimal("500.00"))
                .ativo(true)
                .build();

        assertThrows(IllegalArgumentException.class, () ->
                origem.transferirPara(destino, new BigDecimal("200.00"))
        );
    }
}

