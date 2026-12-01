import dados.ArquivoCsv;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import modelo.Emprestimo;
import modelo.Leitor;
import modelo.Livro;
import modelo.Revista;
import regras.Biblioteca;
import tela.Principal;

/**
 * Teste pronto da prática de 15/12/2026. Não altere este arquivo.
 * Confere os TODO 5 e 6 de tela/Principal.java: carregar ao abrir e salvar ao fechar.
 * Os TODO 1 a 4 (a aba Empréstimos) você confere usando a janela: rode tela/Principal.java
 * e siga o roteiro "Como conferir a janela" do LEIAME.
 */
public class Aplicacao {
    public static void main(String[] args) throws IOException {
        // A biblioteca "de ontem", gravada na pasta dados_biblioteca do projeto
        ArquivoCsv arquivo = new ArquivoCsv(Path.of("dados_biblioteca"));
        Biblioteca ontem = new Biblioteca("Biblioteca do Campus VG");
        ontem.adicionarItem(new Livro("Dom Casmurro", "Machado de Assis", 1899));
        ontem.adicionarItem(new Livro("Vidas Secas", "Graciliano Ramos", 1938));
        ontem.adicionarItem(new Livro("O Cortiço", "Aluísio Azevedo", 1890));
        ontem.adicionarItem(new Revista("Revista do Campus", 12));
        ontem.cadastrarLeitor("Ana");
        Leitor bruno = ontem.cadastrarLeitor("Bruno");
        ontem.emprestar(bruno, ontem.buscarPorTitulo("Vidas Secas"), LocalDate.of(2026, 12, 14));
        arquivo.salvar(ontem);

        System.out.println("--- 1. Abrir: carregar os arquivos ---");
        Biblioteca biblioteca = Principal.carregar(arquivo);
        System.out.println(biblioteca.relatorio());
        // Esperado:
        // Biblioteca do Campus VG
        // Itens: 4 | Disponíveis: 3 | Leitores: 2 | Empréstimos em aberto: 1

        System.out.println("--- 2. Usar: o mesmo que o botão Emprestar faz ---");
        Leitor ana = biblioteca.buscarLeitor(1);
        if (ana == null) {
            System.out.println("(a biblioteca veio vazia: falta o TODO 5)");
        } else {
            biblioteca.emprestar(ana, biblioteca.buscarPorTitulo("Dom Casmurro"));
            System.out.println(ana);
        }
        // Esperado: 1 - Ana (1/2)

        System.out.println("--- 3. Fechar: salvar ---");
        Principal.salvar(arquivo, biblioteca);
        // Esperado: Dados salvos.

        System.out.println("--- 4. Abrir de novo ---");
        Biblioteca reaberta = Principal.carregar(arquivo);
        for (Emprestimo e : reaberta.emprestimosAtivos()) {
            System.out.println(e.getLeitor().getNome() + " está com " + e.getItem().getTitulo());
        }
        // Esperado:
        // Bruno está com Vidas Secas
        // Ana está com Dom Casmurro

        System.out.println("--- 5. Arquivo estragado ---");
        Path estragada = Files.createTempDirectory("biblioteca");
        Files.write(estragada.resolve("acervo.csv"), List.of("LIVRO;Livro sem autor nem ano"));
        Biblioteca vazia = Principal.carregar(new ArquivoCsv(estragada));
        System.out.println("Itens depois do arquivo estragado: " + vazia.getAcervo().size());
        // Esperado: Itens depois do arquivo estragado: 0   (o sistema abre vazio, em vez de travar)
    }
}
