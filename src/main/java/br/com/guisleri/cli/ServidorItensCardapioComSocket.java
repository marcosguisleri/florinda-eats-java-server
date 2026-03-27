package br.com.guisleri.cli;

import br.com.guisleri.domain.Database;
import br.com.guisleri.domain.ItemCardapio;
import br.com.guisleri.domain.PrecoRequest;
import com.google.gson.Gson;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServidorItensCardapioComSocket {

    private static final Logger logger = Logger.getLogger(ServidorItensCardapioComSocket.class.getName());
    public static final Database database = new SQLDatabase();
    public static final Gson gson = new Gson();

    static void main(String[] args) throws IOException {
        try (ExecutorService executorService = Executors.newFixedThreadPool(50)) {
            try (ServerSocket serverSocket = new ServerSocket(8000)) {
                logger.info("Servidor iniciado na porta 8000");

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    executorService.execute(() -> trataRequisicao(clientSocket));
                }
            }
        }
    }

    private static void trataRequisicao(Socket clientSocket) {
        try (clientSocket) {
            InputStream clientIS = clientSocket.getInputStream();

            StringBuilder requestBuilder = new StringBuilder();
            int data;
            do {
                data = clientIS.read();
                requestBuilder.append((char) data);
            } while (clientIS.available() > 0);

            String request = requestBuilder.toString();
            IO.println("----------------------------------------");
            logger.finest(request);
            logger.fine("\n\nChegou um novo request");

            String[] requestChunks = request.split("\r\n\r\n");
            String requestLineAndHeaders = requestChunks[0];
            String[] requestLineAndHeadersChunks = requestLineAndHeaders.split("\r\n");
            String requestLine = requestLineAndHeadersChunks[0];
            String[] requestLineChunks = requestLine.split(" ");

            String method = requestLineChunks[0];
            String uri = requestLineChunks[1];

            logger.finer(method);
            logger.finer(uri);

            OutputStream clientOS = clientSocket.getOutputStream();
            PrintStream clientOut = new PrintStream(clientOS);

            try {
                if (method.equals("GET") && uri.equals("/itenscardapio.json")) {
                    Path path = Path.of("ItensCardapio.json");
                    String json = Files.readString(path);

                    clientOut.println("HTTP/1.1 200 OK");
                    clientOut.println("Content-Type: application/json; charset=UTF-8");
                    clientOut.println();
                    clientOut.println(json);
                    clientOut.flush();

                } else if (method.equals("GET") && uri.equals("/itenscardapio")) {
                    List<ItemCardapio> itemCardapios = database.listaItensCardapio();

                    String mediaType = "application/json; charset=UTF-8";
                    for (int i = 1; i < requestLineAndHeadersChunks.length; i++) {
                        String header = requestLineAndHeadersChunks[i];
                        logger.finest(header);
                        if (header.contains("Accept")) {
                            mediaType = header.replace("Accept: ", "");
                            logger.info(mediaType);
                        }
                    }

                    byte[] body;

                    if ("application/x-java-serialized-object".equals(mediaType)) {
                        var bos = new ByteArrayOutputStream();
                        var oos = new ObjectOutputStream(bos);
                        oos.writeObject(itemCardapios);
                        body = bos.toByteArray();
                    } else {
                        String json = gson.toJson(itemCardapios);
                        body = json.getBytes(StandardCharsets.UTF_8);
                    }

                    clientOS.write("HTTP/1.1 200 OK\r\n".getBytes(StandardCharsets.UTF_8));
                    clientOS.write(("Content-Type: " + mediaType + "; charset=UTF-8\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    clientOS.write(body);

                } else if (method.equals("GET") && uri.equals("/itenscardapio/total")) {
                    List<ItemCardapio> itemCardapios = database.listaItensCardapio();

                    clientOut.println("HTTP/1.1 200 OK");
                    clientOut.println("Content-Type: application/json; charset=UTF-8");
                    clientOut.println();
                    clientOut.println("{\"total\":" + itemCardapios.size() + "}");
                    clientOut.flush();

                } else if (method.equals("POST") && uri.equals("/itens-cardapio")) {
                    if (requestChunks.length == 1) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"Corpo da requisição ausente\"}");
                        clientOut.flush();
                        return;
                    }

                    String body = requestChunks[1];
                    ItemCardapio itemCardapio = gson.fromJson(body, ItemCardapio.class);
                    database.adicionaItemCardapio(itemCardapio);

                    clientOut.println("HTTP/1.1 201 Created");
                    clientOut.println("Content-Type: application/json; charset=UTF-8");
                    clientOut.println();
                    clientOut.println(gson.toJson(itemCardapio));
                    clientOut.flush();

                } else if (method.equals("GET") && uri.startsWith("/itens-cardapio/")) {
                    String[] parts = uri.split("/");
                    if (parts.length < 3) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"ID inválido\"}");
                        clientOut.flush();
                        return;
                    }

                    try {
                        Long id = Long.parseLong(parts[2]);
                        Optional<ItemCardapio> itemCardapio = database.findItemCardapioById(id);

                        if (itemCardapio.isEmpty()) {
                            clientOut.println("HTTP/1.1 404 Not Found");
                            clientOut.println("Content-Type: application/json; charset=UTF-8");
                            clientOut.println();
                            clientOut.println("{\"error\":\"Item não encontrado\"}");
                            clientOut.flush();
                            return;
                        }

                        String json = gson.toJson(itemCardapio.get());

                        clientOut.println("HTTP/1.1 200 OK");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println(json);
                        clientOut.flush();

                    } catch (NumberFormatException e) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"ID deve ser numérico\"}");
                        clientOut.flush();
                    }

                } else if (method.equals("GET") && (uri.equals("/") || uri.startsWith("/en"))) {

                    List<ItemCardapio> ListaItensCardapios = database.listaItensCardapio();

                    Locale locale = "/en".equals(uri) ? Locale.US : Locale.of("pt", "BR");

                    NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance(locale);

                    ResourceBundle bundle = ResourceBundle.getBundle("mensagens", locale);

                    DateTimeFormatter formatadorData = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale);
                    DateTimeFormatter formatadorAno = DateTimeFormatter.ofPattern("MMMM/yyyy", locale);

                    StringBuilder htmlItens = new StringBuilder();
                    for (ItemCardapio item : ListaItensCardapios) {

                        String htmlPrecoItem;
                        if (item.precoPromocional() == null) {
                            htmlPrecoItem = "<strong> " + formatadorMoeda.format(item.preco()) + " </strong>";
                        } else {
                            htmlPrecoItem = "<mark> Em promoção </mark> <strong> " + formatadorMoeda.format(item.precoPromocional()) + " </strong> <s> " + formatadorMoeda.format(item.preco()) + " </s>";
                        }

                        String categoria = bundle.getString("categoria.cardapio." + item.categoria().name().toLowerCase());

                        String htmlItem = """
                                <article>
                                    <kbd>%s</kbd>
                                    <h3>%s</h3>
                                    <p>%s</p>
                                    <strong>%s</strong>
                                </article>
                                """.formatted(categoria, item.nome(), item.descricao(), htmlPrecoItem);
                        htmlItens.append(htmlItem);

                    }

                    String html = """
                            <!DOCTYPE html>
                            <html lang="pt=br">
                            <head>
                                <meta charset="UTF-8">
                                <title>Florinda Eats - Cardápio</title>
                                <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@picocss/pico@2.1.1/css/pico.min.css">
                            </head>
                            <body>
                            
                            <header class="container">
                                <hgroup>
                                    <h1>Florinda Eats</h1>
                                    <p>O sabor da Vila direto pra você</p>
                                </hgroup>
                            </header>
                            
                            <main class="container">
                                <h2>Cardápio</h2>
                            
                            %s
                            
                            </main>
                            
                            <footer class="container">
                                <p><small><em>Preços de acordo com %s</em></small></p>
                                <p><strong>Florinda Eats</strong> Todos os direitos reservados - %s</p>
                            </footer>
                            </body>
                            </html>
                            """.formatted(htmlItens.toString(), formatadorData.format(LocalDateTime.now()), formatadorAno.format(YearMonth.now()));

                    clientOut.print("HTTP/1.1 200 OK\r\n");
                    clientOut.print("Content-Type: text/html; charset=UTF-8\r\n\r\n");
                    clientOut.println(html);
                    clientOut.flush();


                } else if (method.equals("DELETE") && uri.startsWith("/itens-cardapio/")) {
                    IO.println("Removendo item do cardápio");

                    String[] parts = uri.split("/");
                    if (parts.length < 3) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"ID inválido\"}");
                        clientOut.flush();
                        return;
                    }

                    try {
                        Long id = Long.parseLong(parts[2]);
                        boolean removido = database.removerItemCardapio(id);

                        if (!removido) {
                            clientOut.println("HTTP/1.1 404 Not Found");
                            clientOut.println("Content-Type: application/json; charset=UTF-8");
                            clientOut.println();
                            clientOut.println("{\"error\":\"Item não encontrado\"}");
                            clientOut.flush();
                            return;
                        }

                        clientOut.println("HTTP/1.1 200 OK");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"message\":\"Item removido com sucesso\"}");
                        clientOut.flush();

                    } catch (NumberFormatException e) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"ID deve ser numérico\"}");
                        clientOut.flush();
                    }
                } else if (method.equals("PUT") && uri.startsWith("/itens-cardapio/")) {
                    IO.println("Alterando preço de item do cardápio");

                    String[] parts = uri.split("/");
                    if (parts.length < 3) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"ID inválido\"}");
                        clientOut.flush();
                        return;
                    }

                    try {
                        Long id = Long.parseLong(parts[2]);

                        if (requestChunks.length == 1) {
                            clientOut.println("HTTP/1.1 400 Bad Request");
                            clientOut.println("Content-Type: application/json; charset=UTF-8");
                            clientOut.println();
                            clientOut.println("{\"error\":\"Corpo da requisição ausente\"}");
                            clientOut.flush();
                            return;
                        }

                        String body = requestChunks[1];
                        Gson gson = new Gson();
                        PrecoRequest precoRequest = gson.fromJson(body, PrecoRequest.class);

                        boolean atualizado = database.alterarPreco(id, precoRequest.novoPreco);

                        if (!atualizado) {
                            clientOut.println("HTTP/1.1 404 Not Found");
                            clientOut.println("Content-Type: application/json; charset=UTF-8");
                            clientOut.println();
                            clientOut.println("{\"error\":\"Item não encontrado\"}");
                            clientOut.flush();
                            return;
                        }

                        clientOut.println("HTTP/1.1 200 OK");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"message\":\"Preço atualizado com sucesso\"}");
                        clientOut.flush();

                    } catch (NumberFormatException e) {
                        clientOut.println("HTTP/1.1 400 Bad Request");
                        clientOut.println("Content-Type: application/json; charset=UTF-8");
                        clientOut.println();
                        clientOut.println("{\"error\":\"ID deve ser numérico\"}");
                        clientOut.flush();
                    }
                } else {
                    clientOut.println("HTTP/1.1 404 Not Found");
                    clientOut.println("Content-Type: application/json; charset=UTF-8");
                    clientOut.println();
                    clientOut.println("{\"error\":\"URI não encontrada\"}");
                    clientOut.flush();
                }
            } catch (Exception ex) {
                logger.log(Level.SEVERE, ex, () -> "Erro ao tratar: " + method + " " + uri);
                clientOut.println("HTTP/1.1 500 Internal Server Error");
                clientOut.println();
                clientOut.println(ex.getMessage());
            }

        } catch (Exception e) {
            logger.log(java.util.logging.Level.SEVERE, "Erro no servidor!", e);
            throw new RuntimeException(e);
        }
    }
}
