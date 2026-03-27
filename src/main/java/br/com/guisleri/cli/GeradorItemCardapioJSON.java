package br.com.guisleri.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import br.com.guisleri.domain.Database;
import br.com.guisleri.domain.InMemoryDatabase;
import br.com.guisleri.domain.ItemCardapio;
import com.google.gson.Gson;

public class GeradorItemCardapioJSON {

    void main() throws IOException {

        Database database = new InMemoryDatabase();
        List<ItemCardapio> itens = database.listaItensCardapio();

        Gson gson = new Gson();
        String json = gson.toJson(itens);

        Path path = Path.of("ItensCardapio.json");
        Files.writeString(path, json);

    }
}
