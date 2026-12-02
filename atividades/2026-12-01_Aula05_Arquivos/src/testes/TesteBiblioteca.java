package testes;

import dados.ArquivoCsv;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import modelo.ItemBiblioteca;
import modelo.Leitor;
import modelo.Livro;
import modelo.Revista;
import regras.Biblioteca;
import regras.RegraException;

/**
 * Prática de 01/12/2026.
 * Testa as REGRAS e os DADOS sem tela nenhuma (cap. 13). Rode com Run File (Shift+F6).
 * Cada teste começa com uma biblioteca nova: um teste não atrapalha o outro.
 */
public class TesteBiblioteca {
    private static final LocalDate DIA = LocalDate.of(2026, 12, 1);

    public static void main(String[] args) throws IOException {
        // Regras de empréstimo (de 17/11)
        testeEmprestimoMarcaItem();
        testeLimiteDoLeitor();
        testeItemJaEmprestado();
        testeDevolverQuemNaoEsta();
        testeDevolucaoLiberaItem();
        // Acervo e histórico (novos)
        testeBuscaPorTrecho();
        testeRemoverDisponivel();
        testeRemoverEmprestado();
        testeHistorico();
        // Arquivos (novos)
        testePrimeiraVezVazia();
        testeGravarELer();
        Verificador.resumo();
    }

    private static Biblioteca novaBiblioteca() {
        Biblioteca b = new Biblioteca("Teste");
        b.adicionarItem(new Livro("Dom Casmurro", "Machado de Assis"));
        b.adicionarItem(new Livro("Vidas Secas", "Graciliano Ramos"));
        b.adicionarItem(new Revista("Revista do Campus", 1));
        return b;
    }

    // ---------------- Empréstimos (de 17/11) ----------------

    private static void testeEmprestimoMarcaItem() {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        b.emprestar(ana, b.buscarPorTitulo("Dom Casmurro"), DIA);
        Verificador.verificar(!b.buscarPorTitulo("Dom Casmurro").isDisponivel(), "emprestar marca o item como emprestado");
        Verificador.verificar(ana.quantidadeItens() == 1, "o leitor fica com o item");
        Verificador.verificar(b.emprestimosAtivos().size() == 1, "o empréstimo fica em aberto");
    }

    private static void testeLimiteDoLeitor() {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        b.emprestar(ana, b.buscarPorTitulo("Dom Casmurro"), DIA);
        b.emprestar(ana, b.buscarPorTitulo("Vidas Secas"), DIA);
        try {
            b.emprestar(ana, b.buscarPorTitulo("Revista do Campus"), DIA);
            Verificador.verificar(false, "o terceiro item é recusado (limite 2)");
        } catch (RegraException e) {
            Verificador.verificar(true, "o terceiro item é recusado (limite 2)");
        }
        Verificador.verificar(b.buscarPorTitulo("Revista do Campus").isDisponivel(), "item recusado continua disponível");
    }

    private static void testeItemJaEmprestado() {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        Leitor bruno = b.cadastrarLeitor("Bruno");
        b.emprestar(ana, b.buscarPorTitulo("Dom Casmurro"), DIA);
        try {
            b.emprestar(bruno, b.buscarPorTitulo("Dom Casmurro"), DIA);
            Verificador.verificar(false, "item emprestado não sai de novo");
        } catch (RegraException e) {
            Verificador.verificar(true, "item emprestado não sai de novo");
        }
        Verificador.verificar(bruno.quantidadeItens() == 0, "quem foi recusado fica sem o item");
    }

    private static void testeDevolverQuemNaoEsta() {
        Biblioteca b = novaBiblioteca();
        Leitor bruno = b.cadastrarLeitor("Bruno");
        try {
            b.devolver(bruno, b.buscarPorTitulo("Vidas Secas"));
            Verificador.verificar(false, "devolver o que não pegou é recusado");
        } catch (RegraException e) {
            Verificador.verificar(true, "devolver o que não pegou é recusado");
        }
    }

    private static void testeDevolucaoLiberaItem() {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        b.emprestar(ana, b.buscarPorTitulo("Dom Casmurro"), DIA);
        b.devolver(ana, b.buscarPorTitulo("Dom Casmurro"));
        Verificador.verificar(b.buscarPorTitulo("Dom Casmurro").isDisponivel(), "devolver libera o item");
        Verificador.verificar(b.emprestimosAtivos().isEmpty(), "devolver encerra o empréstimo");
    }

    // ---------------- Acervo e histórico ----------------

    private static void testeBuscaPorTrecho() {
        Biblioteca b = novaBiblioteca();
        Verificador.verificar(b.buscarPorTrecho("SECAS").size() == 1, "busca por trecho ignora maiúsculas");
        Verificador.verificar(b.buscarPorTrecho("xyz").isEmpty(), "busca sem resultado devolve lista vazia");
    }

    private static void testeRemoverDisponivel() {
        Biblioteca b = novaBiblioteca();
        b.removerItem(b.buscarPorTitulo("Vidas Secas"));
        Verificador.verificar(b.buscarPorTitulo("Vidas Secas") == null, "remover tira o item do acervo");
    }

    private static void testeRemoverEmprestado() {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        ItemBiblioteca dom = b.buscarPorTitulo("Dom Casmurro");
        b.emprestar(ana, dom, DIA);
        // TODO 11: tentar remover o dom dentro de um try. Se passar, verificar(false, ...);
        //          no catch (RegraException e), verificar(true, ...). Use a descrição
        //          "item emprestado não é removido". Depois, confira que ele continua no acervo.
        try {
            b.removerItem(dom);
            Verificador.verificar(false, "item emprestado não é removido");
        } catch (RegraException e) {
            Verificador.verificar(true, "item emprestado não é removido");
        }
        Verificador.verificar(b.buscarPorTitulo("Dom Casmurro")!= null, "o item recusado continua no acervo");
    }

    private static void testeHistorico() {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        b.emprestar(ana, b.buscarPorTitulo("Dom Casmurro"), DIA);
        b.devolver(ana, b.buscarPorTitulo("Dom Casmurro"));
        Verificador.verificar(b.getHistorico().size() == 1, "o histórico guarda o empréstimo devolvido");
    }

    // ---------------- Arquivos ----------------

    private static void testePrimeiraVezVazia() throws IOException {
        Path pasta = Files.createTempDirectory("biblioteca");   // uma pasta nova, vazia
        Biblioteca lida = new ArquivoCsv(pasta).carregar("Teste");
        Verificador.verificar(lida.getAcervo().isEmpty(), "primeira vez, sem arquivos: começa vazia");
    }
    //**Teste para ver se isso aparece como descrição no método
    private static void testeGravarELer() throws IOException {
        Biblioteca b = novaBiblioteca();
        Leitor ana = b.cadastrarLeitor("Ana");
        b.emprestar(ana, b.buscarPorTitulo("Dom Casmurro"), DIA);
        Path pasta = Files.createTempDirectory("biblioteca");
        ArquivoCsv arquivo = new ArquivoCsv(pasta);
        arquivo.salvar(b);
        // TODO 12: ler de volta (arquivo.carregar("Teste")) e verificar duas coisas:
        //          o relatório da lida é igual ao de b (equals): "ler de volta mantém o relatório";
        //          o Dom Casmurro da lida NÃO está disponível: "o item continua emprestado depois de ler".
        Biblioteca lida = arquivo.carregar("Teste");
        Verificador.verificar(lida.relatorio().equals(b.relatorio()), "ler de volta mantem o relatorio");
        Verificador.verificar(!lida.buscarPorTitulo("Dom Casmurro").isDisponivel(), "o item continua emprestado depois de ler");
        
    }
}
