package br.com.guisleri.cli;

import br.com.guisleri.domain.Database;
import br.com.guisleri.domain.InMemoryDatabase;
import br.com.guisleri.domain.ItemCardapio;

import java.math.BigDecimal;

public class Main {

    void main() throws InterruptedException {

        Database Database = new SQLDatabase();

        IO.println("Lista de itens: ");
        Database.listaItensCardapio().forEach(System.out::println);

        int total = Database.totalItensCardapio();
        IO.println("\nTotal de itens: " + total);

        ItemCardapio itemCardapioNovo = new ItemCardapio(10L, "Bolinhos da Chiquinha", "Bolinhos doces com recheio de goiabada, preparados com carinho pela Chiquinha.",
                ItemCardapio.CategoriaCardapio.SOBREMESAS, BigDecimal.valueOf(5.99), BigDecimal.valueOf(4.50));

        Database.adicionaItemCardapio(itemCardapioNovo);
    }

}
