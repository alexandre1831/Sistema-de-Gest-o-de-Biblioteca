
package servicos;

import estruturas.MinhaLista;
import modelos.Leitor;
import modelos.Emprestimo;
import persistencia.LeitorDAO;

import java.util.List;

public class LeitorService {

    private final LeitorDAO leitorDAO;
    private MinhaLista<Emprestimo> emprestimos;

    // Construtor principal: utiliza o MySQL
    public LeitorService() {
        this.leitorDAO = new LeitorDAO();
        this.emprestimos = new MinhaLista<>();
    }

    // Construtor de compatibilidade com o código antigo
    public LeitorService(
            MinhaLista<Leitor> leitores,
            MinhaLista<Emprestimo> emprestimos) {

        if (leitores == null || emprestimos == null) {
            throw new IllegalArgumentException(
                    "As listas de leitores e empréstimos são obrigatórias."
            );
        }

        this.leitorDAO = new LeitorDAO();
        this.emprestimos = emprestimos;
    }

    // 1. Cadastrar leitor
    public boolean cadastrarLeitor(
            String codigo,
            String nome,
            String telefone,
            String email,
            String endereco) {

        // Validar dados obrigatórios
        if (codigo == null || codigo.trim().isEmpty()
                || nome == null || nome.trim().isEmpty()
                || telefone == null || telefone.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || endereco == null || endereco.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Todos os campos são obrigatórios."
            );
        }

        // Verificar se o código já existe
        if (buscarPorCodigo(codigo) != null) {
            return false;
        }

        // Criar leitor
        Leitor novoLeitor = new Leitor(
                codigo.trim(),
                nome.trim(),
                telefone.trim(),
                email.trim(),
                endereco.trim()
        );

        // Guardar directamente na base de dados
        return leitorDAO.inserir(novoLeitor);
    }

    // 2. Buscar leitor pelo código
    public Leitor buscarPorCodigo(String codigo) {

        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }

        return leitorDAO.buscarPorCodigo(codigo.trim());
    }

    // 3. Buscar leitores pelo nome
    public MinhaLista<Leitor> buscarPorNome(String nome) {

        MinhaLista<Leitor> resultado = new MinhaLista<>();

        if (nome == null || nome.trim().isEmpty()) {
            return resultado;
        }

        String pesquisa = nome.trim().toLowerCase();

        List<Leitor> leitoresBD = leitorDAO.listarTodos();

        for (Leitor leitor : leitoresBD) {

            if (leitor.getNome().toLowerCase().contains(pesquisa)) {
                resultado.adicionarFim(leitor);
            }
        }

        return resultado;
    }

    // 4. Atualizar dados do leitor
    public boolean atualizarLeitor(
            String codigo,
            String novoNome,
            String novoTelefone,
            String novoEmail,
            String novoEndereco) {

        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "O código do leitor é obrigatório."
            );
        }

        if (novoNome == null || novoNome.trim().isEmpty()
                || novoTelefone == null || novoTelefone.trim().isEmpty()
                || novoEmail == null || novoEmail.trim().isEmpty()
                || novoEndereco == null || novoEndereco.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Os novos dados do leitor são obrigatórios."
            );
        }

        Leitor leitor = buscarPorCodigo(codigo);

        if (leitor == null) {
            return false;
        }

        leitor.setNome(novoNome.trim());
        leitor.setTelefone(novoTelefone.trim());
        leitor.setEmail(novoEmail.trim());
        leitor.setEndereco(novoEndereco.trim());

        // Actualizar no MySQL
        return leitorDAO.atualizar(leitor);
    }

    // 5. Remover leitor
    public boolean removerLeitor(String codigo) {

        Leitor leitor = buscarPorCodigo(codigo);

        if (leitor == null) {
            return false;
        }

        // Não permitir remover leitores com empréstimos activos
        if (temEmprestimoAtivo(leitor)) {
            return false;
        }

        // A chave estrangeira também impede apagar leitores
        // que tenham empréstimos no histórico.
        return leitorDAO.eliminar(codigo);
    }

    // 6. Verificar se o leitor tem empréstimos activos
    private boolean temEmprestimoAtivo(Leitor leitor) {

        if (emprestimos == null) {
            return false;
        }

        for (int i = 0; i < emprestimos.getTamanho(); i++) {

            Emprestimo emprestimo = emprestimos.consultar(i);

            if (emprestimo.isAtivo()
                    && emprestimo.getLeitor().getCodigo()
                    .equalsIgnoreCase(leitor.getCodigo())) {

                return true;
            }
        }

        return false;
    }

    // 7. Verificar se existe um leitor
    public boolean existeLeitor(String codigo) {
        return buscarPorCodigo(codigo) != null;
    }

    // 8. Listar todos os leitores
    public MinhaLista<Leitor> listarLeitores() {

        MinhaLista<Leitor> resultado = new MinhaLista<>();

        List<Leitor> leitoresBD = leitorDAO.listarTodos();

        for (Leitor leitor : leitoresBD) {
            resultado.adicionarFim(leitor);
        }

        return resultado;
    }

    // 9. Consultar quantidade de leitores
    public int getQuantidadeLeitores() {
        return leitorDAO.contarLeitores();
    }

    // 10. Verificar se a lista está vazia
    public boolean estaVazio() {
        return leitorDAO.listarTodos().isEmpty();
    }

    // 11. Mostrar todos os leitores
    public void mostrarLeitores() {

        List<Leitor> leitores = leitorDAO.listarTodos();

        if (leitores.isEmpty()) {
            System.out.println("Não existem leitores registados.");
            return;
        }

        System.out.println("===== LISTA DE LEITORES =====");

        for (Leitor leitor : leitores) {
            System.out.println(leitor);
        }
    }
}
