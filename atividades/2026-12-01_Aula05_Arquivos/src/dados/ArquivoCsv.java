package dados;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import modelo.Emprestimo;
import modelo.ItemBiblioteca;
import modelo.Leitor;
import modelo.Livro;
import modelo.Revista;
import regras.Biblioteca;

/**
 * Prática de 01/12/2026.
 * Camada de DADOS: grava e lê a biblioteca em três arquivos CSV (separador ;).
 *   acervo.csv       LIVRO;titulo;autor;ano   ou   REVISTA;titulo;edicao
 *   leitores.csv     matricula;nome
 *   emprestimos.csv  matricula;titulo;data      (só os em aberto)
 * Esta camada não decide nada: quem confere as regras continua sendo a Biblioteca.
 */
public class ArquivoCsv {
    private Path pasta;

    public ArquivoCsv(Path pasta) {
        this.pasta = pasta;
    }

    // ---------------- Gravar ----------------

    public void salvar(Biblioteca b) throws IOException {
        Files.createDirectories(pasta);

        ArrayList<String> acervo = new ArrayList<>();
        for (ItemBiblioteca item : b.getAcervo()) {
            // TODO 5: se o item for um Livro (instanceof), guardar em "acervo" a linha
            //         LIVRO;titulo;autor;ano. Se for uma Revista: REVISTA;titulo;edicao.
            if (item instanceof Livro) {
                Livro l = (Livro)item;
                acervo.add("LIVRO;"+l.getTitulo()+";"+l.getAutor()+";"+Integer.toString(l.getAno()));
            } else {
             Revista r =(Revista)item;
             acervo.add("REVISTA;"+r.getTitulo()+";"+r.getEdicao());
            }
        }
        Files.write(pasta.resolve("acervo.csv"), acervo);

        ArrayList<String> leitores = new ArrayList<>();
        for (Leitor l : b.getLeitores()) {
            // TODO 6: guardar em "leitores" a linha matricula;nome
            leitores.add(l.getMatricula()+";"+l.getNome());
        }
        Files.write(pasta.resolve("leitores.csv"), leitores);

        ArrayList<String> emprestimos = new ArrayList<>();
        // TODO 7: percorrer só os empréstimos EM ABERTO (b.emprestimosAtivos()) e guardar
        //         em "emprestimos" a linha matricula;titulo;data
        for (Emprestimo emp: b.emprestimosAtivos()) {
            emprestimos.add(emp.getLeitor().getMatricula()+";"+emp.getItem().getTitulo()+";"+emp.getData());
            }
        Files.write(pasta.resolve("emprestimos.csv"), emprestimos);
    }

    // ---------------- Ler ----------------

    /** Lê os três arquivos e monta uma Biblioteca nova. Na primeira vez (sem arquivos), ela começa vazia. */
    public Biblioteca carregar(String nomeBiblioteca) throws IOException {
        Biblioteca b = new Biblioteca(nomeBiblioteca);

        for (String linha : ler("acervo.csv")) {
            String[] p = linha.split(";");
            // TODO 8: p[0] diz o tipo. LIVRO: new Livro(p[1], p[2], ano). REVISTA: new Revista(p[1], edicao).
            //         Os números chegam como texto: use Integer.parseInt. Depois, b.adicionarItem(...).
            if (p[0].equals("LIVRO")) {
               int ano = Integer.parseInt(p[3]);
               Livro l = new Livro(p[1],p[2],ano );
               b.adicionarItem(l);
            } else {
                int edicao = Integer.parseInt(p[2]);
                Revista r = new Revista(p[1],edicao);
                b.adicionarItem(r);
                }
        }
        for (String linha : ler("leitores.csv")) {
            String[] p = linha.split(";");
            // TODO 9: o leitor volta com a MESMA matrícula: new Leitor(matricula, nome)
            //         e b.adicionarLeitor(...).
            b.adicionarLeitor(new Leitor(Integer.parseInt(p[0]),p[1]));
        }
        for (String linha : ler("emprestimos.csv")) {
            String[] p = linha.split(";");
            // TODO 10: achar o leitor (buscarLeitor) e o item (buscarPorTitulo) e pedir
            //          b.emprestar(leitor, item, LocalDate.parse(p[2])). Nada de new Emprestimo aqui!
            b.emprestar(b.buscarLeitor(Integer.parseInt(p[0])), b.buscarPorTitulo(p[1]), LocalDate.parse(p[2]));
        }
        return b;
    }

    /** Pronto: as linhas do arquivo, sem as vazias. Se o arquivo ainda não existe, devolve a lista vazia. */
    private ArrayList<String> ler(String arquivo) throws IOException {
        Path caminho = pasta.resolve(arquivo);
        ArrayList<String> linhas = new ArrayList<>();
        if (!Files.exists(caminho)) {
            return linhas;
        }
        for (String linha : Files.readAllLines(caminho)) {
            if (!linha.isBlank()) {
                linhas.add(linha);
            }
        }
        return linhas;
    }
}
