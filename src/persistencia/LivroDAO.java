
package persistencia;

import modelos.Livro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    // =====================================
    // 1. INSERIR LIVRO
    // =====================================

    public boolean inserir(Livro livro) {

        String sql = "INSERT INTO livros " +
                "(codigo, titulo, autor, editora, ano_publicacao, disponivel) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, livro.getCodigo());
            stmt.setString(2, livro.getTitulo());
            stmt.setString(3, livro.getAutor());
            stmt.setString(4, livro.getEditora());
            stmt.setInt(5, livro.getAnoPublicacao());
            stmt.setBoolean(6, livro.isDisponivel());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao inserir livro: " + e.getMessage());
            return false;
        }
    }

    // =====================================
    // 2. ATUALIZAR LIVRO
    // =====================================

    public boolean atualizar(Livro livro) {

        String sql = "UPDATE livros SET titulo=?, autor=?, " +
                "editora=?, ano_publicacao=?, disponivel=? " +
                "WHERE codigo=?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, livro.getTitulo());
            stmt.setString(2, livro.getAutor());
            stmt.setString(3, livro.getEditora());
            stmt.setInt(4, livro.getAnoPublicacao());
            stmt.setBoolean(5, livro.isDisponivel());
            stmt.setString(6, livro.getCodigo());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar livro: " + e.getMessage());
            return false;
        }
    }

    // =====================================
    // 3. ELIMINAR LIVRO
    // =====================================

    public boolean eliminar(String codigo) {

        String sql = "DELETE FROM livros WHERE codigo=?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, codigo);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao eliminar livro: " + e.getMessage());
            return false;
        }
    }

    // =====================================
    // 4. BUSCAR LIVRO POR CODIGO
    // =====================================

    public Livro buscarPorCodigo(String codigo) {

        String sql = "SELECT * FROM livros WHERE codigo=?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Livro livro = new Livro(
                            rs.getString("codigo"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("editora"),
                            rs.getInt("ano_publicacao")
                    );

                    livro.setDisponivel(rs.getBoolean("disponivel"));

                    return livro;
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar livro: " + e.getMessage());
        }

        return null;
    }

    // =====================================
    // 5. LISTAR TODOS OS LIVROS
    // =====================================

    public List<Livro> listarTodos() {

        List<Livro> livros = new ArrayList<>();

        String sql = "SELECT * FROM livros";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Livro livro = new Livro(
                        rs.getString("codigo"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("editora"),
                        rs.getInt("ano_publicacao")
                );

                livro.setDisponivel(rs.getBoolean("disponivel"));

                livros.add(livro);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar livros: " + e.getMessage());
        }

        return livros;
    }
}
