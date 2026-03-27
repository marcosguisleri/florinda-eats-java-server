package br.com.guisleri.cli;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;

public class ClienteItensCardapioComSocket {

    void main() throws IOException {

        try (Socket socket = new Socket("localhost", 8000)) {

            OutputStream clientOS = socket.getOutputStream();
            PrintStream clientOut = new PrintStream(clientOS);
            clientOut.println("GET /itenscardapio.json HTTP/1.1");
            clientOut.println("Host: localhost:8000");
            clientOut.println();

            InputStream clientIS = socket.getInputStream();
            Scanner scanner = new Scanner(clientIS);
            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();
                System.out.println(linha);
            }

        }

    }
}
