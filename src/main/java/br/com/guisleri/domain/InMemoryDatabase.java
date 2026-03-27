package br.com.guisleri.domain;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

public class InMemoryDatabase implements Database {

    Map<Long, ItemCardapio> itensPorId = new ConcurrentSkipListMap<>();
    private final Map<ItemCardapio, BigDecimal> auditoriaPrecos = new IdentityHashMap<>();

    public InMemoryDatabase() {

//        var refrescoDoChaves = new ItemCardapio(1L, "Refresco do Chaves",
//                "Suco de limão que parece de tamarindo e tem gosto de groselha.",
//                BEBIDAS, new BigDecimal("2.99"), null);
//        itensPorId.put(1L, refrescoDoChaves);
//
//        var sanduicheDoChaves = new ItemCardapio(2L, "Sanduíche de Presunto do Chaves",
//                "Sanduíche de presunto simples, mas feito com muito amor.",
//                PRATOS_PRINCIPAIS, new BigDecimal("3.50"), new BigDecimal("2.99"));
//        itensPorId.put(2L, sanduicheDoChaves);
//
//        var tortaDaDonaFlorinda = new ItemCardapio(5L, "Torta de Frango da Dona Florinda",
//                "Torta de frango com recheio cremoso e massa crocante.",
//                PRATOS_PRINCIPAIS, new BigDecimal("12.99"), new BigDecimal("10.99"));
//        itensPorId.put(5L, tortaDaDonaFlorinda);
//
//        var pipocaDoQuico = new ItemCardapio(6L, "Pipoca do Quico",
//                "Balde de pipoca preparado com carinho pelo Quico.",
//                PRATOS_PRINCIPAIS, new BigDecimal("4.99"), new BigDecimal("3.99"));
//        itensPorId.put(6L, pipocaDoQuico);
//
//        var aguaDeJamaica = new ItemCardapio(7L, "Água de Jamaica",
//                "Água aromatizada com hibisco e toque de açúcar.",
//                BEBIDAS, new BigDecimal("2.50"), new BigDecimal("2.00"));
//        itensPorId.put(7L, aguaDeJamaica);
//
//        var churrosDoChaves = new ItemCardapio(9L, "Churros do Chaves",
//                "Churros recheados com doce de leite, clássicos e irresistíveis.",
//                SOBREMESA, new BigDecimal("4.99"), new BigDecimal("3.99"));
//        itensPorId.put(9L, churrosDoChaves);

    }

    @Override
    public List<ItemCardapio> listaItensCardapio() {
        return new ArrayList<>(itensPorId.values());
    }

    @Override
    public Optional<ItemCardapio> findItemCardapioById(Long id) {
        return Optional.ofNullable(itensPorId.get(id));
    }

    @Override
    public boolean removerItemCardapio(long id) {
        return itensPorId.remove(id) != null;
    }

    @Override
    public boolean alterarPreco(Long id, BigDecimal novoPreco) {
        itensPorId.computeIfPresent(id, (key, item) ->
                new ItemCardapio(key, item.nome(), item.descricao(), item.categoria(), novoPreco, item.precoPromocional()));
        return true;
    }

    public void rastroAuditoriaPrecos() {
        System.out.println("\nAuditoria de preços:");
        auditoriaPrecos.forEach((item, preco) ->
                System.out.printf(" - %s: %s => %s\n", item.nome(), item.preco(), preco));
        System.out.println();
    }

    @Override
    public void adicionaItemCardapio(ItemCardapio item) {
        itensPorId.put(item.id(), item);
    }

    @Override
    public int totalItensCardapio() {
        return itensPorId.size();
    }
}
