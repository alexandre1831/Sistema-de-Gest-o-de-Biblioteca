
package persistencia;

import modelos.Emprestimo;
import modelos.Livro;
import modelos.Leitor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    // =========================================
    // 1. INSERIR EMPRESTIMO
    // =========================================

    public boolean inserir(Emprestimo emprestimo) {

        String sqlLivro =
                "SELECT disponivel FROM livros " +
                        "WHERE codigo = ? FOR UPDATE";

        String sqlEmprestimo =
                "INSERT INTO emprestimos " +
                        "(codigo, livro_codigo, leitor_codigo, " +
                        "data_emprestimo, data_devolucao_prevista, " +
                        "data_devolucao_real, ativo) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String sqlAtualizarLivro =
                "UPDATE livros SET disponivel = FALSE " +
                        "WHERE codigo = ?";

        try (Connection conexao = Conexao.conectar()) {

            if (conexao == null) {
                return false;
            }

            conexao.setAutoCommit(false);

            try {

                // Verificar disponibilidade do livro
                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlLivro)) {

                    stmt.setString(1, emprestimo.getLivro().getCodigo());

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next() || !rs.getBoolean("disponivel")) {
                            conexao.rollback();
                            System.out.println(
                                    "Livro inexistente ou indisponível."
                            );
                            return false;
                        }
                    }
                }

                // Inserir empréstimo
                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlEmprestimo)) {

                    stmt.setString(1, emprestimo.getCodigo());

                    stmt.setString(
                            2, emprestimo.getLivro().getCodigo()
                    );

                    stmt.setString(
                            3, emprestimo.getLeitor().getCodigo()
                    );

                    stmt.setDate(
                            4, Date.valueOf(
                                    emprestimo.getDataEmprestimo()
                            )
                    );

                    stmt.setDate(
                            5, Date.valueOf(
                                    emprestimo.getDataDevolucaoPrevista()
                            )
                    );

                    if (emprestimo.getDataDevolucaoReal() != null) {
                        stmt.setDate(
                                6, Date.valueOf(
                                        emprestimo.getDataDevolucaoReal()
                                )
                        );
                    } else {
                        stmt.setNull(6, java.sql.Types.DATE);
                    }

                    stmt.setBoolean(7, emprestimo.isAtivo());

                    stmt.executeUpdate();
                }

                // Marcar livro como indisponível
                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlAtualizarLivro)) {

                    stmt.setString(
                            1, emprestimo.getLivro().getCodigo()
                    );

                    stmt.executeUpdate();
                }

                conexao.commit();

                System.out.println("Empréstimo registado com sucesso!");
                return true;

            } catch (SQLException e) {

                conexao.rollback();
                System.out.println(
                        "Erro ao inserir empréstimo: " + e.getMessage()
                );
                return false;

            } finally {
                conexao.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Erro na ligação: " + e.getMessage()
            );
            return false;
        }
    }


    // =========================================
    // 2. REGISTAR DEVOLUCAO
    // =========================================

    public boolean registarDevolucao(
            String codigoEmprestimo,
            LocalDate dataDevolucao
    ) {

        String sqlBuscar =
                "SELECT livro_codigo, ativo FROM emprestimos " +
                        "WHERE codigo = ? FOR UPDATE";

        String sqlDevolucao =
                "UPDATE emprestimos SET " +
                        "data_devolucao_real = ?, ativo = FALSE " +
                        "WHERE codigo = ?";

        String sqlLivro =
                "UPDATE livros SET disponivel = TRUE " +
                        "WHERE codigo = ?";

        try (Connection conexao = Conexao.conectar()) {

            if (conexao == null) {
                return false;
            }

            conexao.setAutoCommit(false);

            try {

                String codigoLivro;

                // Procurar empréstimo
                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlBuscar)) {

                    stmt.setString(1, codigoEmprestimo);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            conexao.rollback();
                            System.out.println(
                                    "Empréstimo não encontrado."
                            );
                            return false;
                        }

                        if (!rs.getBoolean("ativo")) {
                            conexao.rollback();
                            System.out.println(
                                    "Este empréstimo já foi devolvido."
                            );
                            return false;
                        }

                        codigoLivro = rs.getString("livro_codigo");
                    }
                }

                // Atualizar empréstimo
                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlDevolucao)) {

                    stmt.setDate(1, Date.valueOf(dataDevolucao));
                    stmt.setString(2, codigoEmprestimo);

                    stmt.executeUpdate();
                }

                // Tornar livro disponível novamente
                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlLivro)) {

                    stmt.setString(1, codigoLivro);
                    stmt.executeUpdate();
                }

                conexao.commit();

                System.out.println("Devolução registada com sucesso!");
                return true;

            } catch (SQLException e) {

                conexao.rollback();

                System.out.println(
                        "Erro ao registar devolução: " + e.getMessage()
                );

                return false;

            } finally {
                conexao.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Erro na ligação: " + e.getMessage()
            );

            return false;
        }
    }


    // =========================================
    // 3. BUSCAR EMPRESTIMO POR CODIGO
    // =========================================

    public Emprestimo buscarPorCodigo(String codigo) {

        String sql = "SELECT * FROM emprestimos WHERE codigo = ?";

        try (Connection conexao = Conexao.conectar()) {

            if (conexao == null) {
                return null;
            }

            try (PreparedStatement stmt =
                         conexao.prepareStatement(sql)) {

                stmt.setString(1, codigo);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {
                        return converterEmprestimo(rs);
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Erro ao buscar empréstimo: " + e.getMessage()
            );
        }

        return null;
    }


    // =========================================
    // 4. LISTAR TODOS OS EMPRESTIMOS
    // =========================================

    public List<Emprestimo> listarTodos() {

        String sql =
                "SELECT * FROM emprestimos ORDER BY data_emprestimo DESC";

        return executarConsulta(sql);
    }


    // =========================================
    // 5. LISTAR EMPRESTIMOS ATIVOS
    // =========================================

    public List<Emprestimo> listarAtivos() {

        String sql =
                "SELECT * FROM emprestimos " +
                        "WHERE ativo = TRUE " +
                        "ORDER BY data_emprestimo DESC";

        return executarConsulta(sql);
    }


    // =========================================
    // 6. LISTAR HISTORICO DE EMPRESTIMOS
    // =========================================

    public List<Emprestimo> listarHistorico() {

        String sql =
                "SELECT * FROM emprestimos " +
                        "WHERE ativo = FALSE " +
                        "ORDER BY data_devolucao_real DESC";

        return executarConsulta(sql);
    }


    // =========================================
    // 7. CONTAR EMPRESTIMOS ATIVOS
    // =========================================

    public int contarAtivos() {

        String sql =
                "SELECT COUNT(*) FROM emprestimos WHERE ativo = TRUE";

        try (Connection conexao = Conexao.conectar()) {

            if (conexao == null) {
                return 0;
            }

            try (Statement stmt = conexao.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Erro ao contar empréstimos: " + e.getMessage()
            );
        }

        return 0;
    }


    // =========================================
    // 8. EXECUTAR CONSULTAS
    // =========================================

    private List<Emprestimo> executarConsulta(String sql) {

        List<Emprestimo> emprestimos = new ArrayList<>();

        try (Connection conexao = Conexao.conectar()) {

            if (conexao == null) {
                return emprestimos;
            }

            try (PreparedStatement stmt =
                         conexao.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    emprestimos.add(converterEmprestimo(rs));
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Erro ao consultar empréstimos: " + e.getMessage()
            );
        }

        return emprestimos;
    }


    // =========================================
    // 9. CONVERTER REGISTO EM OBJETO EMPRESTIMO
    // =========================================

    private Emprestimo converterEmprestimo(ResultSet rs)
            throws SQLException {

        // Recuperar livro
        Livro livro = new Livro(
                rs.getString("livro_codigo"),
                "",
                "",
                "",
                0
        );

        // Recuperar leitor
        Leitor leitor = new Leitor(
                rs.getString("leitor_codigo"),
                "",
                "",
                "",
                ""
        );

        // Recuperar datas
        LocalDate dataEmprestimo =
                rs.getDate("data_emprestimo").toLocalDate();

        LocalDate dataPrevista =
                rs.getDate("data_devolucao_prevista").toLocalDate();

        // Criar empréstimo
        Emprestimo emprestimo = new Emprestimo(
                rs.getString("codigo"),
                livro,
                leitor,
                dataEmprestimo,
                dataPrevista
        );

        // Recuperar estado
        if (!rs.getBoolean("ativo")) {

            Date dataReal = rs.getDate("data_devolucao_real");

            if (dataReal != null) {
                emprestimo.registarDevolucao(dataReal.toLocalDate());
            }
        }

        return emprestimo;
    }

}
