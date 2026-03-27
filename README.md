# 🍽️ Florinda Eats - Servidor HTTP em Java Puro

[![Java](https://img.shields.io/badge/Java-21+-orange.svg)](https://www.oracle.com/java/)
[![Gradle](https://img.shields.io/badge/Gradle-9.2-02303A.svg?logo=gradle)](https://gradle.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1.svg?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg?logo=docker&logoColor=white)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Status](https://img.shields.io/badge/Status-Concluído-brightgreen.svg)]()
[![Módulo](https://img.shields.io/badge/Módulo%202-100%25-success.svg)]()

Sistema de cardápio digital do **Restaurante da Dona Florinda**, reimaginado com foco em **comunicação em rede, persistência real e Java moderno**. Desenvolvido como projeto prático do **Módulo 2** do curso **Java Elite** da **UNIPDS**.

**✅ PROJETO CONCLUÍDO** — Do Socket ao banco de dados, sem nenhum framework!

---

## 📋 Sobre o Projeto

Enquanto o [Módulo 1](https://github.com/marcosguisleri/sistema-restaurante-poo-java) focou em POO e leitura de arquivos, este projeto parte para um território completamente diferente: **comunicação cliente-servidor, serialização de objetos e acesso a banco de dados relacional** — tudo implementado sem Spring, sem JPA, sem nada além da JDK e bibliotecas essenciais.

### 🎯 Destaques do Projeto

- ✅ **Servidor HTTP do zero:** `ServerSocket` respondendo GET, POST, PUT e DELETE — sem Tomcat, sem Spring
- ✅ **Múltiplos clientes simultâneos:** `ExecutorService` com thread pool de 50 conexões
- ✅ **Serialização de objetos Java:** persistência binária com `Serializable` e `serialVersionUID`
- ✅ **JDBC com MySQL:** `PreparedStatement`, `ResultSet`, `Connection` — SQL real
- ✅ **Interface `Database` polimórfica:** mesma interface, duas implementações (`InMemoryDatabase` e `SQLDatabase`)
- ✅ **Docker Compose:** infraestrutura do banco de dados como código
- ✅ **HttpClient moderno:** `java.net.http.HttpClient` consumindo a API ViaCEP
- ✅ **Internacionalização (i18n):** `ResourceBundle`, `Locale`, `NumberFormat`, `DateTimeFormatter`
- ✅ **Logging profissional:** `java.util.logging.Logger` com níveis (`FINE`, `FINER`, `FINEST`, `INFO`, `SEVERE`)
- ✅ **Coleções especializadas:** `ConcurrentSkipListMap`, `WeakHashMap`, `IdentityHashMap`
- ✅ **`Optional` e `BigDecimal`:** boas práticas de Java moderno

---

## 🏗️ Estrutura do Projeto

```
NewCardapioFlorinda/
├── src/main/
│   ├── java/br/com/guisleri/
│   │   ├── cli/                                    # 💻 Camada de interface e rede
│   │   │   ├── Main.java                           # 🎯 Ponto de entrada
│   │   │   ├── ServidorItensCardapioComSocket.java # 🌐 Servidor HTTP (GET/POST/PUT/DELETE)
│   │   │   ├── ClienteItensCardapioComSocket.java  # 📡 Cliente HTTP via Socket
│   │   │   ├── ClienteItensCardapioSerializado.java# 📦 Cliente com deserialização
│   │   │   ├── ClienteViaCEP.java                  # 🔌 HttpClient moderno → ViaCEP
│   │   │   ├── SerializerPix.java                  # 💾 Serialização binária de Pix
│   │   │   ├── DeserializerPix.java                # 📂 Deserialização binária de Pix
│   │   │   ├── GeradorItemCardapioJSON.java        # 📄 Gerador do ItensCardapio.json
│   │   │   └── SQLDatabase.java                    # 🗄️ Implementação JDBC/MySQL
│   │   └── domain/                                 # 🏛️ Modelo de domínio
│   │       ├── Database.java                       # 📋 Interface de repositório
│   │       ├── InMemoryDatabase.java               # 🧠 Implementação em memória
│   │       ├── ItemCardapio.java                   # 🍽️ Record com Serializable + Enum
│   │       ├── Pix.java                            # 💸 Entidade serializável
│   │       ├── PrecoRequest.java                   # 📨 DTO para atualização de preço
│   │       └── HistoricoVisualizacao.java          # 👁️ WeakHashMap em ação
│   └── resources/
│       ├── logging.properties                      # ⚙️ Configuração do Logger
│       ├── mensagens.properties                    # 🇧🇷 i18n Português
│       └── mensagens_en.properties                 # 🇺🇸 i18n Inglês
├── docker-compose.yml                              # 🐳 MySQL com volume persistente
├── ItensCardapio.json                              # 📊 Dados do cardápio
├── build.gradle                                    # 🔧 Build com Gradle
└── README.md
```

---

## 🌐 Servidor HTTP — O Coração do Projeto

O servidor implementado em `ServidorItensCardapioComSocket` é um servidor HTTP completo feito com `ServerSocket` puro. Ele suporta negociação de conteúdo (JSON ou objeto Java serializado), internacionalização e múltiplas rotas:

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/` | Cardápio em HTML com i18n (pt-BR) |
| `GET` | `/en` | Cardápio em HTML com i18n (en-US) |
| `GET` | `/itenscardapio` | Lista itens em JSON ou objeto serializado |
| `GET` | `/itenscardapio/total` | Total de itens em JSON |
| `GET` | `/itens-cardapio/{id}` | Busca item por ID |
| `POST` | `/itens-cardapio` | Adiciona novo item |
| `PUT` | `/itens-cardapio/{id}` | Atualiza preço de um item |
| `DELETE` | `/itens-cardapio/{id}` | Remove um item |

### Negociação de Conteúdo (Content Negotiation)

```http
# Resposta em JSON (padrão)
GET /itenscardapio HTTP/1.1
Accept: application/json

# Resposta como objeto Java serializado
GET /itenscardapio HTTP/1.1
Accept: application/x-java-serialized-object
```

---

## 🔑 Conceitos Técnicos Demonstrados

### 1. Servidor HTTP com ServerSocket

```java
// Thread pool para múltiplos clientes simultâneos
try (ExecutorService executorService = Executors.newFixedThreadPool(50)) {
    try (ServerSocket serverSocket = new ServerSocket(8000)) {
        while (true) {
            Socket clientSocket = serverSocket.accept();
            executorService.execute(() -> trataRequisicao(clientSocket));
        }
    }
}
```

### 2. Serialização de Objetos Java

```java
// Pix implementa Serializable com serialVersionUID
public class Pix implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    // ...
}

// Serializar (gravar .ser)
try (var fos = new FileOutputStream("pix.ser");
     var oos = new ObjectOutputStream(fos)) {
    oos.writeObject(pix);
}

// Deserializar (ler .ser)
try (var fis = new FileInputStream("pix.ser");
     var ois = new ObjectInputStream(fis)) {
    Pix pix = (Pix) ois.readObject();
}
```

### 3. JDBC com MySQL

```java
// PreparedStatement previne SQL Injection
String sql = "SELECT id, nome, descricao, categoria, preco, preco_promocional FROM item_cardapio";

try (Connection connection = getConnection();
     PreparedStatement ps = connection.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {

    while (rs.next()) {
        itens.add(mapResultSetToItem(rs));
    }
}
```

### 4. Interface Database — Polimorfismo Real

```java
// A mesma interface, comportamentos diferentes
public interface Database {
    List<ItemCardapio> listaItensCardapio();
    Optional<ItemCardapio> findItemCardapioById(Long id);
    boolean removerItemCardapio(long id);
    boolean alterarPreco(Long id, BigDecimal novoPreco);
    void adicionaItemCardapio(ItemCardapio item);
    int totalItensCardapio();
}

// Troca entre implementações sem mudar código cliente
Database database = new SQLDatabase();      // Produção: MySQL
Database database = new InMemoryDatabase(); // Testes: sem banco
```

### 5. HttpClient Moderno (Java 11+)

```java
URI uri = URI.create("https://viacep.com.br/ws/13609530/json/");

try (HttpClient client = HttpClient.newHttpClient()) {
    HttpRequest request = HttpRequest.newBuilder().uri(uri).build();
    HttpResponse<String> response = client.send(request,
            HttpResponse.BodyHandlers.ofString());
    System.out.println(response.body());
}
```

### 6. Internacionalização (i18n)

```java
// Detecta idioma pela URL: / = pt-BR, /en = en-US
Locale locale = "/en".equals(uri) ? Locale.US : Locale.of("pt", "BR");

NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance(locale);
DateTimeFormatter formatadorData = DateTimeFormatter
        .ofLocalizedDate(FormatStyle.LONG).withLocale(locale);
ResourceBundle bundle = ResourceBundle.getBundle("mensagens", locale);

// mensagens.properties (pt-BR)
// categoria.cardapio.bebidas = Bebidas
// mensagens_en.properties (en-US)
// categoria.cardapio.bebidas = Drinks
```

### 7. Coleções Especializadas

```java
// Thread-safe + ordenado automaticamente por chave
Map<Long, ItemCardapio> itensPorId = new ConcurrentSkipListMap<>();

// Chaves removidas automaticamente pelo GC quando o objeto não tem mais referências
Map<ItemCardapio, LocalDateTime> visualizacoes = new WeakHashMap<>();

// Igualdade por identidade (==), não por equals()
Map<ItemCardapio, BigDecimal> auditoriaPrecos = new IdentityHashMap<>();
```

---

## 🚀 Como Executar

### Pré-requisitos

- Java 21 ou superior
- Docker e Docker Compose
- IntelliJ IDEA (recomendado)

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/florinda-eats-java-server.git
cd florinda-eats-java-server
```

### 2. Suba o banco de dados com Docker

```bash
docker compose up -d
```

Isso sobe um MySQL 8.0 na porta `3306` com:
- Banco: `cardapio`
- Usuário: `root`
- Senha: `senha123`

### 3. Crie a tabela no banco

Conecte no MySQL (via DBeaver, MySQL Workbench ou terminal) e execute:

```sql
USE cardapio;

CREATE TABLE item_cardapio (
    id               BIGINT PRIMARY KEY,
    nome             VARCHAR(255) NOT NULL,
    descricao        TEXT,
    categoria        VARCHAR(50) NOT NULL,
    preco            DECIMAL(10,2) NOT NULL,
    preco_promocional DECIMAL(10,2)
);

INSERT INTO item_cardapio (id, nome, descricao, categoria, preco, preco_promocional) VALUES
(1, 'Refresco do Chaves', 'Suco de limão que parece de tamarindo.', 'BEBIDAS', 2.99, null),
(2, 'Sanduíche de Presunto do Chaves', 'Sanduíche simples, feito com muito amor.', 'PRATOS_PRINCIPAIS', 3.50, 2.99),
(5, 'Torta de Frango da Dona Florinda', 'Torta cremosa com massa crocante.', 'PRATOS_PRINCIPAIS', 12.99, 10.99);
```

### 4. Execute o Servidor

No IntelliJ IDEA, execute a classe:

```
br.com.guisleri.cli.ServidorItensCardapioComSocket
```

O servidor sobe na porta **8000**. Acesse no navegador:

- [http://localhost:8000/](http://localhost:8000/) — Cardápio em português
- [http://localhost:8000/en](http://localhost:8000/en) — Cardápio em inglês

### 5. Testando as rotas com curl

```bash
# Listar todos os itens
curl http://localhost:8000/itenscardapio

# Buscar item por ID
curl http://localhost:8000/itens-cardapio/1

# Adicionar item
curl -X POST http://localhost:8000/itens-cardapio \
  -H "Content-Type: application/json" \
  -d '{"id":10,"nome":"Bolinho da Chiquinha","descricao":"Doce recheado de goiabada","categoria":"SOBREMESAS","preco":5.99}'

# Atualizar preço
curl -X PUT http://localhost:8000/itens-cardapio/1 \
  -H "Content-Type: application/json" \
  -d '{"novoPreco": 3.49}'

# Remover item
curl -X DELETE http://localhost:8000/itens-cardapio/1
```

### 6. Serialização de Pix

Execute `SerializerPix` para gerar o arquivo `pix.ser`, depois execute `DeserializerPix` para lê-lo.

---

## 📊 Hierarquia e Arquitetura

```
Database (interface)
├── InMemoryDatabase   → ConcurrentSkipListMap<Long, ItemCardapio>
└── SQLDatabase        → JDBC → MySQL (Docker)

ItemCardapio (record + Serializable)
└── CategoriaCardapio  → enum interno (ENTRADAS, PRATOS_PRINCIPAIS, BEBIDAS, SOBREMESAS)

Pix (class + Serializable)
└── serialVersionUID = 1L
```

```
Requisição HTTP
     │
     ▼
ServerSocket (porta 8000)
     │
     ▼
ExecutorService (thread pool: 50 threads)
     │
     ▼
trataRequisicao(Socket)
     │
     ├── parse method + URI
     ├── negocia Content-Type (JSON vs Serialized)
     ├── chama Database (InMemory ou SQL)
     └── escreve resposta HTTP na stream
```

---

## 🛠️ Tecnologias

| Tecnologia | Uso |
|------------|-----|
| **Java 21** | Linguagem principal |
| **Gradle 9.2** | Build tool e gerenciamento de dependências |
| **MySQL 8.0** | Banco de dados relacional |
| **Docker Compose** | Infraestrutura do banco como código |
| **GSON 2.13.2** | Serialização/deserialização JSON |
| **MySQL Connector/J 9.6** | Driver JDBC |
| **java.net.ServerSocket** | Servidor HTTP sem framework |
| **java.net.http.HttpClient** | Cliente HTTP moderno (Java 11+) |
| **java.io.Serializable** | Serialização binária de objetos |
| **java.util.logging** | Sistema de logging profissional |
| **java.util.ResourceBundle** | Internacionalização (i18n) |
| **IntelliJ IDEA** | IDE |

---

## 📊 Estatísticas do Projeto

| Métrica | Valor |
|---------|-------|
| **Classes Java** | 13 |
| **Interfaces** | 1 (`Database`) |
| **Records** | 1 (`ItemCardapio`) |
| **Enums** | 1 (`CategoriaCardapio`) |
| **Pacotes** | 2 (`cli`, `domain`) |
| **Rotas HTTP** | 8 |
| **Implementações de `Database`** | 2 |
| **Tipos de Serialização** | 2 (JSON + binária) |
| **Idiomas suportados** | 2 (pt-BR, en-US) |
| **Dependências externas** | 2 (GSON, MySQL Connector) |

---

## 🎓 Sobre o Curso

**Curso:** Java Elite
**Instituição:** UNIPDS (Pós-Graduação)
**Módulo:** 02 — Java Avançado
**Status:** ✅ CONCLUÍDO
**Período:** 2026

### 🔗 Projeto Anterior

Este é o segundo projeto da série. O projeto do Módulo 1 — que cobre POO, Herança, Interfaces, Padrões de Design e leitura de CSV/JSON/XML — está disponível em:
👉 [sistema-restaurante-poo-java](https://github.com/marcosguisleri/sistema-restaurante-poo-java)

---

## 🚀 Evoluções Futuras

- [ ] Migrar para Spring Boot (Spring Web, Spring Data JPA)
- [ ] Testes com JUnit 5 + Mockito
- [ ] Containerizar a aplicação Java (Dockerfile)
- [ ] Autenticação JWT
- [ ] Documentação Swagger/OpenAPI

---

## 📝 Licença

MIT License — ver [LICENSE](LICENSE)

---

<div align="center">

# 🎉 MÓDULO 2 CONCLUÍDO! 🎉

**Servidor HTTP • JDBC • Serialização • Docker • i18n • Sem framework!**

Feito com ☕ e muito aprendizado!

</div>
