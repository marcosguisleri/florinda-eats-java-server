package br.com.guisleri.cli;

import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class ClienteViaCEP {

    static void main() throws Exception {

        URI uri = URI.create("https://viacep.com.br/ws/13609530/json/");

        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .build();
            HttpResponse<String> response = client.send(request,
                    HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            System.out.println(statusCode);
            System.out.println(response.body());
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
