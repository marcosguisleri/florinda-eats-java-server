package br.com.guisleri.cli;

import br.com.guisleri.domain.ItemCardapio;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.util.List;

public class ClienteItensCardapioSerializado {

    static void main() throws Exception {

        URI uri = URI.create("http://localhost:8000/itenscardapio");

        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .header("Accept", "application/x-java-serialized-object")
                    .build();
            HttpResponse<byte[]> response = client.send(request,
                    HttpResponse.BodyHandlers.ofByteArray());

            int statusCode = response.statusCode();
            byte[] body = response.body();
            IO.println(statusCode);

            var bis = new ByteArrayInputStream(body);
            var ois = new ObjectInputStream(bis);
            List<ItemCardapio> itens = (List<ItemCardapio>) ois.readObject();
            itens.forEach(IO::println);

        }


        /*
            URL url = new URL("https://viacep.com.br/ws/13609530/json/");

            try (Scanner scanner = new Scanner(url.openStream())){
                while (scanner.hasNextLine()) {
                    String linha = scanner.nextLine();
                    System.out.println(linha);
                }
            }
         */

    }

}
