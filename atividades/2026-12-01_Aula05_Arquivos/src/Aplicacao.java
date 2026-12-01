import dados.ArquivoCsv;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import modelo.Emprestimo;
import modelo.ItemBiblioteca;
import modelo.Leitor;
import modelo.Livro;
import modelo.Revista;
import regras.Biblioteca;
import regras.RegraException;

/**
 * Teste pronto da prática de 01/12/2026.
 * Não altere este arquivo. Complete os TODO 1 a 10 dos pacotes regras e dados.
 * Os TODO 11 e 12 ficam em testes/TesteBiblioteca.java.
 * Os arquivos são gravados na pasta dados_biblioteca, dentro da pasta do projeto.
 */
public class Aplicacao {
    public static void main(String[] args) throws IOException {
        LocalDate dia = LocalDate.of(2026, 12, 1);
        Biblioteca biblioteca = new Biblioteca("Biblioteca do Campus VG");
        Livro dom = new Livro("Dom Casmurro", "Machado de Assis", 1899);
        Livro vidas = new Livro("Vidas Secas", "Graciliano Ramos", 1938);
        Livro cortico = new Livro("O Cortiço", "Aluísio Azevedo", 1890);
        Revista revista = new Revista("Revista do Campus", 12);
        biblioteca.adicionarItem(dom);
        biblioteca.adicionarItem(vidas);
        biblioteca.adicionarItem(cortico);
        biblioteca.adicionarItem(revista);
        Leitor ana = biblioteca.cadastrarLeitor("Ana");
        Leitor bruno = biblioteca.cadastrarLeitor("Bruno");
        biblioteca.emprestar(ana, dom, dia);
        biblioteca.emprestar(bruno, revista, dia);
        biblioteca.devolver(bruno, revista);
        biblioteca.emprestar(bruno, vidas, dia);

        System.out.println("--- 1. Buscar e remover ---");
        for (ItemBiblioteca item : biblioteca.buscarPorTrecho("CAS")) {
            System.out.println(item);
        }
        // Esperado:
        // [emprestado] Livro: Dom Casmurro | Autor: Machado de Assis (1899)
        // [emprestado] Livro: Vidas Secas | Autor: Graciliano Ramos (1938)
        try {
            biblioteca.removerItem(dom);
            System.out.println("ERRO: removeu um item emprestado");
        } catch (RegraException e) {
            System.out.println("Recusado: " + e.getMessage());
        }
        // Esperado: Recusado: Não dá para remover um item emprestado
        biblioteca.removerItem(cortico);
        System.out.println("Itens no acervo: " + biblioteca.getAcervo().size());
        // Esperado: Itens no acervo: 3
        System.out.println("Empréstimos no histórico: " + biblioteca.getHistorico().size());
        // Esperado: Empréstimos no histórico: 3   (2 em aberto e 1 devolvido)

        System.out.println("--- 2. Gravar ---");
        Path pasta = Path.of("dados_biblioteca");
        ArquivoCsv arquivo = new ArquivoCsv(pasta);
        arquivo.salvar(biblioteca);
        mostrar(pasta, "acervo.csv");
        // Esperado:
        // == acervo.csv
        // LIVRO;Dom Casmurro;Machado de Assis;1899
        // LIVRO;Vidas Secas;Graciliano Ramos;1938
        // REVISTA;Revista do Campus;12
        mostrar(pasta, "leitores.csv");
        // Esperado:
        // == leitores.csv
        // 1;Ana
        // 2;Bruno
        mostrar(pasta, "emprestimos.csv");
        // Esperado:
        // == emprestimos.csv
        // 1;Dom Casmurro;2026-12-01
        // 2;Vidas Secas;2026-12-01

        System.out.println("--- 3. Ler de volta ---");
        Biblioteca lida = arquivo.carregar("Biblioteca do Campus VG");
        System.out.println(lida.relatorio());
        // Esperado:
        // Biblioteca do Campus VG
        // Itens: 3 | Disponíveis: 1 | Leitores: 2 | Empréstimos em aberto: 2
        System.out.println(lida.buscarLeitor(1));
        // Esperado: 1 - Ana (1/2)
        for (Emprestimo e : lida.emprestimosAtivos()) {
            System.out.println(e);
        }
        // Esperado:
        // 2026-12-01 | Ana | Dom Casmurro | em aberto
        // 2026-12-01 | Bruno | Vidas Secas | em aberto
        System.out.println("Histórico depois de ler: " + lida.getHistorico().size());
        // Esperado: Histórico depois de ler: 2   (o devolvido não foi gravado: veja o desafio)
        System.out.println(lida.cadastrarLeitor("Carla"));
        // Esperado: 3 - Carla (0/2)
    }

    /** Mostra o conteúdo de um arquivo da pasta, linha por linha. */
    private static void mostrar(Path pasta, String nome) throws IOException {
        System.out.println("== " + nome);
        for (String linha : Files.readAllLines(pasta.resolve(nome))) {
            System.out.println(linha);
        }
    }
}
