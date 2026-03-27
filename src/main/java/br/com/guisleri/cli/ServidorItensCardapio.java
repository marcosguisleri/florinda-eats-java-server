package br.com.guisleri.cli;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

public class ServidorItensCardapio {

    void main() throws IOException {

        InetSocketAddress endereco = new InetSocketAddress(8000);
        HttpServer httpServer = HttpServer.create(endereco, 0);

        httpServer.createContext("/itenscardapio.json", exchange -> {
            Path path = Path.of("ItensCardapio.json");
            String json = Files.readString(path);
            byte[] bytes = json.getBytes();

            Headers responseHeaders = exchange.getResponseHeaders();
            responseHeaders.add("Content-Type", "application/json; charset=UTF-8");

            exchange.sendResponseHeaders(200, bytes.length);

            OutputStream responseBody = exchange.getResponseBody();
            responseBody.write(bytes);
            responseBody.close();
        });

        IO.println("Servidor iniciado em http://localhost:8000/itenscardapio.json");
        httpServer.start();

    }

}
