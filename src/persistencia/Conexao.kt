package persistencia

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

object Conexao {
    private const val URL = "jdbc:mysql://localhost:3306/biblioteca_db"

    private const val UTILIZADOR = "root"

    // Substitui pela palavra-passe que definiste no MySQL.
    private const val SENHA = "@082331Cisco"

    fun conectar(): Connection? {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver")

            val conexao = DriverManager.getConnection(
                URL,
                UTILIZADOR,
                SENHA
            )

            println("Ligação à base de dados estabelecida!")

            return conexao
        } catch (e: ClassNotFoundException) {
            println("Erro ao conectar à base de dados:")
            e.printStackTrace()

            return null
        } catch (e: SQLException) {
            println("Erro ao conectar à base de dados:")
            e.printStackTrace()

            return null
        }
    }
}