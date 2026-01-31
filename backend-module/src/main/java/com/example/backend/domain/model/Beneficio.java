package com.example.backend.domain.model;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@EqualsAndHashCode(of = "id")
public class Beneficio {

    private final Long id;
    private final String nome;
    private final String descricao;
    private final BigDecimal valor;
    private final Boolean ativo;
    private final Long version;

    public Beneficio(Long id, String nome, String descricao, BigDecimal valor, Boolean ativo, Long version) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.ativo = ativo != null ? ativo : true;
        this.version = version;
        validate();
    }

    private void validate() {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        if (valor == null) {
            throw new IllegalArgumentException("Valor não pode ser nulo");
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo");
        }
    }

    public Beneficio transferirPara(Beneficio destino, BigDecimal valorTransferencia) {
        if (valorTransferencia == null || valorTransferencia.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor de transferência deve ser maior que zero");
        }
        if (this.valor.compareTo(valorTransferencia) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
        if (!this.ativo) {
            throw new IllegalStateException("Benefício de origem está inativo");
        }
        if (!destino.ativo) {
            throw new IllegalStateException("Benefício de destino está inativo");
        }
        return this.diminuirValor(valorTransferencia);
    }

    public Beneficio aumentarValor(BigDecimal valor) {
        return Beneficio.builder()
                .id(this.id)
                .nome(this.nome)
                .descricao(this.descricao)
                .valor(this.valor.add(valor))
                .ativo(this.ativo)
                .version(this.version)
                .build();
    }

    public Beneficio diminuirValor(BigDecimal valor) {
        return Beneficio.builder()
                .id(this.id)
                .nome(this.nome)
                .descricao(this.descricao)
                .valor(this.valor.subtract(valor))
                .ativo(this.ativo)
                .version(this.version)
                .build();
    }

    public Beneficio atualizar(String nome, String descricao, BigDecimal valor, Boolean ativo) {
        return Beneficio.builder()
                .id(this.id)
                .nome(nome != null ? nome : this.nome)
                .descricao(descricao != null ? descricao : this.descricao)
                .valor(valor != null ? valor : this.valor)
                .ativo(ativo != null ? ativo : this.ativo)
                .version(this.version)
                .build();
    }
}

