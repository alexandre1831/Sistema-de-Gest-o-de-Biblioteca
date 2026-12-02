
package persistencia;

import modelos.Leitor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO {

    // =====================================
    // 1. INSERIR LEITOR
    // =====================================

    public boolean inserir(Leitor leitor) {

        String sql = "INSERT INTO leitores " +
                "(codigo, nome, telefone, email, endereco) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, leitor.getCodigo());
            stmt.setString(2, leitor.getNome());
            stmt.setString(3, leitor.getTelefone());
            stmt.setString(4, leitor.getEmail());
            stmt.setString(5, leitor.getEndereco());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Erro ao inserir leitor: " + e.getMessage());
            return false;
        }
    }

    // =====================================
    // 2. ATUALIZAR LEITOR
    // =====================================

    public boolean atualizar(Leitor leitor) {

        String sql = "UPDATE leitores SET " +
                "nome=?, telefone=?, email=?, endereco=? " +
                "WHERE codigo=?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, leitor.getNome());
            stmt.setString(2, leitor.getTelefone());
            stmt.setString(3, leitor.getEmail());
            stmt.setString(4, leitor.getEndereco());
            stmt.setString(5, leitor.getCodigo());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Erro ao atualizar leitor: " + e.getMessage());
            return false;
        }
    }

    // =====================================
    // 3. ELIMINAR LEITOR
    // =====================================

    public boolean eliminar(String codigo) {

        String sql = "DELETE FROM leitores WHERE codigo=?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, codigo);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Erro ao eliminar leitor: " + e.getMessage());
            return false;
        }
    }

    // =====================================
    // 4. BUSCAR LEITOR POR CODIGO
    // =====================================

    public Leitor buscarPorCodigo(String codigo) {

        String sql = "SELECT * FROM leitores WHERE codigo=?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new Leitor(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getString("telefone"),
                            rs.getString("email"),
                            rs.getString("endereco")
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println("Erro ao buscar leitor: " + e.getMessage());
        }

        return null;
    }

    // =====================================
    // 5. LISTAR TODOS OS LEITORES
    // =====================================

    public List<Leitor> listarTodos() {

        List<Leitor> leitores = new ArrayList<>();

        String sql = "SELECT * FROM leitores ORDER BY nome";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Leitor leitor = new Leitor(
                        rs.getString("codigo"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("email"),
                        rs.getString("endereco")
                );

                leitores.add(leitor);
            }

        } catch (SQLException e) {

            System.out.println("Erro ao listar leitores: " + e.getMessage());
        }

        return leitores;
    }

    // =====================================
    // 6. CONTAR LEITORES
    // =====================================

    public int contarLeitores() {

        String sql = "SELECT COUNT(*) FROM leitores";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {

            System.out.println("Erro ao contar leitores: " + e.getMessage());
        }

        return 0;
    }
}
