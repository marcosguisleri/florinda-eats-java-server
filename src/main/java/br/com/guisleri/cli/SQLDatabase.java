package br.com.guisleri.cli;

import br.com.guisleri.domain.Database;
import br.com.guisleri.domain.ItemCardapio;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLDatabase implements Database {

    private static final String URL = "jdbc:mysql://localhost:3306/cardapio";
    private static final String USER = "root";
    private static final String PASSWORD = "senha123";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private ItemCardapio mapResultSetToItem(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome");
        String descricao = rs.getString("descricao");
        String categoriaStr = rs.getString("categoria");
        BigDecimal preco = rs.getBigDecimal("preco");
        BigDecimal precoPromocional = rs.getBigDecimal("preco_promocional");

        return new ItemCardapio(
                id, nome, descricao,
                ItemCardapio.CategoriaCardapio.valueOf(categoriaStr),
                preco, precoPromocional
        );
    }

    @Override
    public List<ItemCardapio> listaItensCardapio() {
        String sql = "SELECT id, nome, descricao, categoria, preco, preco_promocional FROM item_cardapio";
        List<ItemCardapio> itens = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                itens.add(mapResultSetToItem(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return itens;
    }

    @Override
    public int totalItensCardapio() {
        String sql = "SELECT COUNT(*) FROM item_cardapio";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void adicionaItemCardapio(ItemCardapio item) {
        String sql = "INSERT INTO item_cardapio (id, nome, descricao, categoria, preco, preco_promocional) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, item.id());
            ps.setString(2, item.nome());
            ps.setString(3, item.descricao());
            ps.setString(4, item.categoria().name());
            ps.setBigDecimal(5, item.preco());
            ps.setBigDecimal(6, item.precoPromocional());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<ItemCardapio> findItemCardapioById(Long id) {
        String sql = "SELECT id, nome, descricao, categoria, preco, preco_promocional FROM item_cardapio WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty();
    }

    @Override
    public boolean removerItemCardapio(long id) {
        String sql = "DELETE FROM item_cardapio WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean alterarPreco(Long id, BigDecimal novoPreco) {
        String sql = "UPDATE item_cardapio SET preco = ? WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, novoPreco);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
