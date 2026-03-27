package br.com.guisleri.domain;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import com.google.gson.Gson;

public class GeradorItemCardapioJSON {

    void main() throws IOException {

        Database database = new Database();
        List<ItemCardapio> itens = database.listaItensCardapio();

        Gson gson = new Gson();
        String json = gson.toJson(itens);

        Path path = Path.of("ItensCardapio.json");
        Files.writeString(path, json);

    }
}
