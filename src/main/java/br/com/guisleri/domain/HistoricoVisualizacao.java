package br.com.guisleri.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class HistoricoVisualizacao {

    private final Database database;
    private final Map<ItemCardapio, LocalDateTime> visualizacoes = new WeakHashMap<>();

    DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public HistoricoVisualizacao(Database database) {
        this.database = database;
    }

    public void registrarVisualizacao(Long itemId) {
        Optional<ItemCardapio> optionalItemCardapio = database.findItemCardapioById(itemId);
        if (optionalItemCardapio.isEmpty()) {
            IO.println("Item não encontrado: " + itemId);
            return;
        }

        ItemCardapio itemCardapio = optionalItemCardapio.get();
        LocalDateTime localDateTime = LocalDateTime.now();
        visualizacoes.put(itemCardapio, localDateTime);
        System.out.printf("'%s' visualizado em '%s'%n",
                itemCardapio.nome(),
                localDateTime.format(formatador));
    }

    public void totalVisualizacoes() {
        IO.println("Total de itens visualizados: " + visualizacoes.size());
    }

    public void listaVisualizacoes() {
        if (visualizacoes.isEmpty()) {
            IO.println("Nenhum item foi visualizado ainda.");
            return;
        }

        visualizacoes.forEach((itemCardapio, localDateTime) -> {
            System.out.printf("- %s em %s%n",
                    itemCardapio.nome(),
                    localDateTime.format(formatador));
        });
    }

}
