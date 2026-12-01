package tela;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import modelo.Livro;
import modelo.Revista;
import regras.Biblioteca;

/**
 * Pronta. Abre a janela da biblioteca com alguns itens de exemplo.
 * Por enquanto, os dados ficam só na memória: na prática de 15/12, o Principal
 * passa a carregar e salvar os arquivos da camada de dados.
 * Rode com Run File (Shift+F6).
 */
public class Principal {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca("Biblioteca do Campus VG");
        biblioteca.adicionarItem(new Livro("Dom Casmurro", "Machado de Assis", 1899));
        biblioteca.adicionarItem(new Livro("Vidas Secas", "Graciliano Ramos", 1938));
        biblioteca.adicionarItem(new Revista("Revista do Campus", 12));
        biblioteca.cadastrarLeitor("Ana");

        // A janela é criada na "fila" do Swing, que é quem cuida dos cliques.
        SwingUtilities.invokeLater(() -> {
            JanelaBiblioteca janela = new JanelaBiblioteca(biblioteca);
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // fechar a janela encerra o programa
            janela.setVisible(true);
        });
    }
}
