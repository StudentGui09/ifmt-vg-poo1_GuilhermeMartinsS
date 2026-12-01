package tela;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import modelo.ItemBiblioteca;
import modelo.Leitor;
import modelo.Livro;
import modelo.Revista;
import regras.Biblioteca;
import regras.RegraException;

/**
 * Prática de 08/12/2026.
 * Camada de TELA, agora com janela (Swing). Duas abas: Acervo e Leitores.
 * Regra de ouro: esta classe NÃO decide nada. Ela lê os campos, chama a
 * Biblioteca e mostra o resultado (ou a mensagem da exceção).
 */
public class JanelaBiblioteca extends JFrame {
    private Biblioteca biblioteca;

    // ----- Aba Acervo
    private JComboBox<String> comboTipo = new JComboBox<>(new String[] {"Livro", "Revista"});
    private JTextField campoTitulo = new JTextField(16);
    private JTextField campoAutor = new JTextField(12);
    private JTextField campoNumero = new JTextField(5);
    private JTextField campoBusca = new JTextField(14);
    private DefaultListModel<ItemBiblioteca> modeloAcervo = new DefaultListModel<>();
    private JList<ItemBiblioteca> listaAcervo = new JList<>(modeloAcervo);

    // ----- Aba Leitores
    private JTextField campoNomeLeitor = new JTextField(16);
    private DefaultListModel<Leitor> modeloLeitores = new DefaultListModel<>();
    private JList<Leitor> listaLeitores = new JList<>(modeloLeitores);

    // ----- Rodapé
    private JLabel rotuloResumo = new JLabel(" ");

    public JanelaBiblioteca(Biblioteca biblioteca) {
        super(biblioteca.getNome());
        this.biblioteca = biblioteca;

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Acervo", criarAbaAcervo());
        abas.addTab("Leitores", criarAbaLeitores());
        add(abas, BorderLayout.CENTER);

        rotuloResumo.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(rotuloResumo, BorderLayout.SOUTH);

        setSize(760, 460);
        setLocationRelativeTo(null);
        atualizarTudo();
    }

    // =====================================================================
    // Montagem das abas (cap. 15): componentes, layout e eventos
    // =====================================================================

    private JPanel criarAbaAcervo() {
        JPanel cadastro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cadastro.setBorder(BorderFactory.createTitledBorder("Novo item"));
        cadastro.add(comboTipo);
        cadastro.add(new JLabel("Título:"));
        cadastro.add(campoTitulo);
        cadastro.add(new JLabel("Autor:"));
        cadastro.add(campoAutor);
        cadastro.add(new JLabel("Ano/Edição:"));
        cadastro.add(campoNumero);
        JButton botaoAdicionar = new JButton("Adicionar");
        cadastro.add(botaoAdicionar);

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar título:"));
        busca.add(campoBusca);
        JButton botaoBuscar = new JButton("Buscar");
        JButton botaoTodos = new JButton("Mostrar todos");
        JButton botaoRemover = new JButton("Remover selecionado");
        busca.add(botaoBuscar);
        busca.add(botaoTodos);
        busca.add(botaoRemover);

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(cadastro);
        topo.add(busca);

        JPanel aba = new JPanel(new BorderLayout());
        aba.add(topo, BorderLayout.NORTH);
        aba.add(new JScrollPane(listaAcervo), BorderLayout.CENTER);

        // Cada botão chama um método desta classe: "quando clicar, chame ...".
        botaoAdicionar.addActionListener(e -> adicionarItem());
        botaoBuscar.addActionListener(e -> buscar());
        botaoTodos.addActionListener(e -> atualizarTudo());
        botaoRemover.addActionListener(e -> removerItem());
        comboTipo.addActionListener(e -> campoAutor.setEnabled(comboTipo.getSelectedIndex() == 0));
        return aba;
    }

    private JPanel criarAbaLeitores() {
        JPanel cadastro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cadastro.setBorder(BorderFactory.createTitledBorder("Novo leitor"));
        JButton botaoCadastrar = new JButton("Cadastrar");
        // TODO 1: colocar no painel "cadastro", nesta ordem: um JLabel "Nome:",
        //         o campoNomeLeitor e o botaoCadastrar (é um FlowLayout: um ao lado do outro).

        JPanel aba = new JPanel(new BorderLayout());
        aba.add(cadastro, BorderLayout.NORTH);
        aba.add(new JScrollPane(listaLeitores), BorderLayout.CENTER);

        // TODO 2: ligar o botaoCadastrar ao método cadastrarLeitor(),
        //         do mesmo jeito que os botões da aba Acervo.
        return aba;
    }

    // =====================================================================
    // Ações dos botões (cap. 16): ler, chamar, atualizar, avisar
    // =====================================================================

    private void adicionarItem() {
        try {
            String titulo = campoTitulo.getText();
            String numero = campoNumero.getText().trim();
            ItemBiblioteca novo;
            // TODO 4: se o comboTipo está em "Livro" (índice 0), novo é um Livro com o título,
            //         o autor (campoAutor) e o ano (vazio vale 0). Senão, novo é uma Revista
            //         com o título e a edição. O número chega como texto: Integer.parseInt.
            novo = null;
            // TODO 5: pedir à biblioteca para adicionar o novo item, limpar os três campos
            //         (limpar(campoTitulo, campoAutor, campoNumero)) e chamar atualizarTudo().
        } catch (NumberFormatException e) {
            avisar("Ano/Edição precisa ser um número inteiro.");
        } catch (IllegalArgumentException | RegraException e) {
            avisar(e.getMessage());
        }
    }

    private void buscar() {
        // TODO 6: limpar o modeloAcervo e colocar nele (addElement) só os itens que a
        //         biblioteca acha com buscarPorTrecho(texto do campoBusca).
    }

    private void removerItem() {
        ItemBiblioteca item = listaAcervo.getSelectedValue();
        if (item == null) {
            avisar("Selecione um item na lista.");
            return;
        }
        // TODO 7: num try, pedir à biblioteca para remover o item e chamar atualizarTudo().
        //         No catch (RegraException e), avisar(e.getMessage()).
    }

    private void cadastrarLeitor() {
        // TODO 8: num try, cadastrar o leitor com o texto do campoNomeLeitor, limpar o campo,
        //         chamar atualizarTudo() e avisar("Cadastrado: " + o leitor novo).
        //         No catch (IllegalArgumentException e), avisar(e.getMessage()).
    }

    // =====================================================================
    // A tela mostra o modelo
    // =====================================================================

    /** Recarrega tudo que a tela mostra a partir da Biblioteca. */
    public void atualizarTudo() {
        // TODO 3: preencher o modeloAcervo com biblioteca.getAcervo() e o modeloLeitores com
        //         biblioteca.getLeitores() (use o preencher). No rotuloResumo, mostrar o
        //         relatorio() com a quebra de linha trocada por "  —  " (replace).
    }

    private <T> void preencher(DefaultListModel<T> modelo, ArrayList<T> dados) {
        modelo.clear();
        for (T d : dados) {
            modelo.addElement(d);
        }
    }

    private void limpar(JTextField... campos) {
        for (JTextField c : campos) {
            c.setText("");
        }
    }

    private void avisar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}
