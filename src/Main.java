
import servicos.LivroService;
import servicos.LeitorService;
import servicos.EmprestimoService;

import interfaces.MenuPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import persistencia.Conexao;
import java.sql.Connection;

public class Main {


    public static void main(String[] args) {

        // 1. Testar a ligação à base de dados
        Connection conexao = Conexao.conectar();

        if (conexao != null) {
            System.out.println("Ligação JDBC realizada com sucesso!");

            try {
                conexao.close();
            } catch (Exception e) {
                System.err.println(
                        "Erro ao fechar a ligação: " + e.getMessage()
                );
            }
        } else {
            System.err.println(
                    "Não foi possível estabelecer ligação com a base de dados."
            );

            System.err.println(
                    "A aplicação não será iniciada."
            );

            return;
        }
        

        // 2. Criar os serviços ligados aos DAOs
        LivroService livroService = new LivroService();

        LeitorService leitorService = new LeitorService();

        EmprestimoService emprestimoService =
                new EmprestimoService();

        // 3. Abrir a aplicação Swing
        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {
                System.out.println(
                        "Não foi possível aplicar o tema do sistema."
                );
            }

            MenuPrincipal menu = new MenuPrincipal(
                    livroService,
                    leitorService,
                    emprestimoService
            );

            menu.setVisible(true);
        });
    }
}
