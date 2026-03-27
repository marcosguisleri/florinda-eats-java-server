package br.com.guisleri.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface Database {
    List<ItemCardapio> listaItensCardapio();

    Optional<ItemCardapio> findItemCardapioById(Long id);

    boolean removerItemCardapio(long id);

    boolean alterarPreco(Long id, BigDecimal novoPreco);

    void adicionaItemCardapio(ItemCardapio item);

    int totalItensCardapio();

}
