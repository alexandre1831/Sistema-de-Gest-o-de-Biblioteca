
package servicos;

import estruturas.MinhaLista;
import modelos.Emprestimo;
import modelos.Livro;
import modelos.Leitor;

import persistencia.EmprestimoDAO;
import persistencia.LivroDAO;
import persistencia.LeitorDAO;

import java.time.LocalDate;
import java.util.List;

public class EmprestimoService {

    private final EmprestimoDAO emprestimoDAO;
    private final LivroDAO livroDAO;
    private final LeitorDAO leitorDAO;

    // Mantidos para compatibilidade com o código antigo
    private MinhaLista<Emprestimo> emprestimos;
    private MinhaLista<Livro> livros;
    private MinhaLista<Leitor> leitores;

    // Construtor principal: utiliza o MySQL
    public EmprestimoService() {

        this.emprestimoDAO = new EmprestimoDAO();
        this.livroDAO = new LivroDAO();
        this.leitorDAO = new LeitorDAO();

        this.emprestimos = new MinhaLista<>();
        this.livros = new MinhaLista<>();
        this.leitores = new MinhaLista<>();
    }

    // Construtor de compatibilidade com o código antigo
    public EmprestimoService(
            MinhaLista<Livro> livros,
            MinhaLista<Leitor> leitores,
            MinhaLista<Emprestimo> emprestimos) {

        if (livros == null || leitores == null || emprestimos == null) {
            throw new IllegalArgumentException(
                    "As listas não podem ser nulas."
            );
        }

        this.emprestimoDAO = new EmprestimoDAO();
        this.livroDAO = new LivroDAO();
        this.leitorDAO = new LeitorDAO();

        this.livros = livros;
        this.leitores = leitores;
        this.emprestimos = emprestimos;
    }

    // 1. Registar um empréstimo
    public Emprestimo registarEmprestimo(
            String codigoLivro,
            String codigoLeitor,
            int diasPrazo) {

        if (codigoLivro == null || codigoLivro.trim().isEmpty()
                || codigoLeitor == null
                || codigoLeitor.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Os códigos do livro e do leitor são obrigatórios."
            );
        }

        if (diasPrazo <= 0) {
            throw new IllegalArgumentException(
                    "O prazo de empréstimo deve ser maior que zero."
            );
        }

        // Procurar livro na base de dados
        Livro livro = buscarLivroPorCodigo(codigoLivro.trim());

        if (livro == null) {
            throw new IllegalArgumentException(
                    "Livro não encontrado."
            );
        }

        // Procurar leitor na base de dados
        Leitor leitor = buscarLeitorPorCodigo(codigoLeitor.trim());

        if (leitor == null) {
            throw new IllegalArgumentException(
                    "Leitor não encontrado."
            );
        }

        // Verificar disponibilidade
        if (!livro.isDisponivel()) {
            throw new IllegalStateException(
                    "Este livro não está disponível."
            );
        }

        // Gerar código com base nos registos existentes no MySQL
        String codigoEmprestimo = gerarProximoCodigo();

        // Definir datas
        LocalDate dataEmprestimo = LocalDate.now();

        LocalDate dataDevolucaoPrevista =
                dataEmprestimo.plusDays(diasPrazo);

        // Criar empréstimo
        Emprestimo novoEmprestimo = new Emprestimo(
                codigoEmprestimo,
                livro,
                leitor,
                dataEmprestimo,
                dataDevolucaoPrevista
        );

        // Guardar na base de dados.
        // O DAO também actualiza a disponibilidade do livro
        // dentro da mesma transacção.
        boolean registado = emprestimoDAO.inserir(novoEmprestimo);

        if (!registado) {
            throw new IllegalStateException(
                    "Não foi possível registar o empréstimo. "
                            + "Verifique se o livro continua disponível."
            );
        }

        // Actualizar também o objecto em memória
        livro.setDisponivel(false);

        return novoEmprestimo;
    }

    // 2. Registar devolução
    public boolean registarDevolucao(String codigoEmprestimo) {

        if (codigoEmprestimo == null
                || codigoEmprestimo.trim().isEmpty()) {
            return false;
        }

        Emprestimo emprestimo =
                buscarEmprestimoPorCodigo(codigoEmprestimo);

        if (emprestimo == null) {
            return false;
        }

        if (!emprestimo.isAtivo()) {
            return false;
        }

        // Registar devolução no MySQL.
        // O DAO actualiza também a disponibilidade do livro.
        boolean devolvido = emprestimoDAO.registarDevolucao(
                codigoEmprestimo.trim(),
                LocalDate.now()
        );

        if (!devolvido) {
            return false;
        }

        // Actualizar o objecto em memória
        emprestimo.registarDevolucao(LocalDate.now());

        return true;
    }

    // 3. Buscar livro pelo código
    private Livro buscarLivroPorCodigo(String codigo) {

        return livroDAO.buscarPorCodigo(codigo);
    }

    // 4. Buscar leitor pelo código
    private Leitor buscarLeitorPorCodigo(String codigo) {

        return leitorDAO.buscarPorCodigo(codigo);
    }

    // 5. Buscar empréstimo pelo código
    public Emprestimo buscarEmprestimoPorCodigo(String codigo) {

        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }

        Emprestimo emprestimo =
                emprestimoDAO.buscarPorCodigo(codigo.trim());

        if (emprestimo == null) {
            return null;
        }

        return completarDadosEmprestimo(emprestimo);
    }

    // 6. Consultar todos os empréstimos
    public MinhaLista<Emprestimo> getEmprestimos() {

        MinhaLista<Emprestimo> resultado = new MinhaLista<>();

        List<Emprestimo> listaBD = emprestimoDAO.listarTodos();

        for (Emprestimo emprestimo : listaBD) {

            resultado.adicionarFim(
                    completarDadosEmprestimo(emprestimo)
            );
        }

        return resultado;
    }

    // 7. Consultar quantidade de empréstimos
    public int getQuantidadeEmprestimos() {

        return emprestimoDAO.listarTodos().size();
    }

    // 8. Contar empréstimos activos
    public int contarEmprestimosAtivos() {

        return emprestimoDAO.contarAtivos();
    }

    // 9. Verificar se existem empréstimos
    public boolean estaVazio() {

        return emprestimoDAO.listarTodos().isEmpty();
    }

    // 10. Mostrar empréstimos
    public void mostrarEmprestimos() {

        MinhaLista<Emprestimo> lista = getEmprestimos();

        if (lista.estaVazia()) {
            System.out.println(
                    "Não existem empréstimos registados."
            );
            return;
        }

        System.out.println("===== LISTA DE EMPRÉSTIMOS =====");

        for (int i = 0; i < lista.getTamanho(); i++) {

            System.out.println(lista.consultar(i));
        }
    }

    // 11. Gerar o próximo código de empréstimo
    private String gerarProximoCodigo() {

        int maiorNumero = 0;

        List<Emprestimo> lista = emprestimoDAO.listarTodos();

        for (Emprestimo emprestimo : lista) {

            String codigo = emprestimo.getCodigo();

            if (codigo != null && codigo.matches("E\\d+")) {

                try {
                    int numero = Integer.parseInt(
                            codigo.substring(1)
                    );

                    if (numero > maiorNumero) {
                        maiorNumero = numero;
                    }

                } catch (NumberFormatException e) {
                    // Ignorar códigos que não possam ser convertidos
                }
            }
        }

        return String.format("E%03d", maiorNumero + 1);
    }

    // 12. Completar os dados do empréstimo
    private Emprestimo completarDadosEmprestimo(
            Emprestimo emprestimoBD) {

        // Recuperar livro completo
        Livro livro = livroDAO.buscarPorCodigo(
                emprestimoBD.getLivro().getCodigo()
        );

        // Recuperar leitor completo
        Leitor leitor = leitorDAO.buscarPorCodigo(
                emprestimoBD.getLeitor().getCodigo()
        );

        // Se os registos relacionados já não existirem,
        // devolver null para não criar um empréstimo incompleto.
        if (livro == null || leitor == null) {
            return null;
        }

        // Reconstruir o empréstimo com os dados completos
        Emprestimo emprestimoCompleto = new Emprestimo(
                emprestimoBD.getCodigo(),
                livro,
                leitor,
                emprestimoBD.getDataEmprestimo(),
                emprestimoBD.getDataDevolucaoPrevista()
        );

        // Recuperar o estado da devolução
        if (!emprestimoBD.isAtivo()
                && emprestimoBD.getDataDevolucaoReal() != null) {

            emprestimoCompleto.registarDevolucao(
                    emprestimoBD.getDataDevolucaoReal()
            );
        }

        return emprestimoCompleto;
    }
}
