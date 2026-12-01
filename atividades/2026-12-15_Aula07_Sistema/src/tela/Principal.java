package tela;

import dados.ArquivoCsv;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import regras.Biblioteca;

/**
 * Prática de 15/12/2026.
 * O ponto de partida do sistema: é o único lugar que conhece TODAS as camadas e junta as peças.
 * Carrega os dados, abre a janela e, quando ela fecha, salva tudo.
 * Os dados ficam na sua pasta de usuário (ex.: C:\Users\aluno\poo1_dados_biblioteca),
 * onde qualquer usuário pode gravar, mesmo sem ser administrador.
 * Rode com Run File (Shift+F6).
 */
public class Principal {
    public static void main(String[] args) {
        Path pasta = Path.of(System.getProperty("user.home"), "poo1_dados_biblioteca");
        System.out.println("Dados da biblioteca em: " + pasta.toAbsolutePath());
        ArquivoCsv arquivo = new ArquivoCsv(pasta);
        Biblioteca biblioteca = carregar(arquivo);

        SwingUtilities.invokeLater(() -> {
            JanelaBiblioteca janela = new JanelaBiblioteca(biblioteca);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);   // fecha a janela, sem encerrar ainda
            janela.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {   // quando a janela fechar...
                    salvar(arquivo, biblioteca);             // ...salva tudo...
                    System.exit(0);                          // ...e só então encerra
                }
            });
            janela.setVisible(true);
        });
    }

    /** Lê os dados da pasta. Se não conseguir, começa com a biblioteca vazia e avisa no Output. */
    public static Biblioteca carregar(ArquivoCsv arquivo) {
        // TODO 5: num try, devolver arquivo.carregar("Biblioteca do Campus VG").
        //         No catch (Exception e), mostrar "Não consegui ler os dados: " + e.getMessage()
        //         e devolver uma Biblioteca nova, vazia, com o mesmo nome.
        return new Biblioteca("Biblioteca do Campus VG");
    }

    /** Grava os dados na pasta. Se não conseguir, avisa no Output. */
    public static void salvar(ArquivoCsv arquivo, Biblioteca biblioteca) {
        // TODO 6: num try, arquivo.salvar(biblioteca) e mostrar "Dados salvos.".
        //         No catch (IOException e), mostrar "Não consegui salvar: " + e.getMessage().
    }
}
