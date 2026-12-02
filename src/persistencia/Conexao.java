
package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String URL =
            "jdbc:mysql://localhost:3306/biblioteca_db";

    private static final String UTILIZADOR = "root";

    // Substitui pela palavra-passe que definiste no MySQL.
    private static final String SENHA = "@082331Cisco";

    public static Connection conectar() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conexao = DriverManager.getConnection(
                    URL,
                    UTILIZADOR,
                    SENHA
            );

            System.out.println("Ligação à base de dados estabelecida!");

            return conexao;

        } catch (ClassNotFoundException | SQLException e) {

            System.out.println("Erro ao conectar à base de dados:");
            e.printStackTrace();

            return null;
        }
    }
}
