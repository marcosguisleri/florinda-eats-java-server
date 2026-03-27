package br.com.guisleri.domain;

import java.io.Serializable;
import java.math.BigDecimal;

public record ItemCardapio(Long id, String nome, String descricao, CategoriaCardapio categoria,
                           BigDecimal preco, BigDecimal precoPromocional) implements Serializable {

    public enum CategoriaCardapio {
        ENTRADAS, PRATOS_PRINCIPAIS, BEBIDAS, SOBREMESAS
    }
}
