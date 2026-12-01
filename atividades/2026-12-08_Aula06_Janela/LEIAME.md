# Prática: a janela da biblioteca (biblioteca, parte 6)

POO I • 3º INF • 08/12/2026 • aulas 1 a 4 • Apostila: cap. 15 e 16

Continuação de 01/12. Até agora, a biblioteca conversava pelo terminal. Hoje ela ganha uma **janela** de verdade, em Swing, com as abas **Acervo** e **Leitores**. A lição mais importante não é sobre botões: é ver que a **tela muda inteira e as regras não mudam uma linha**.

| Pacote | Classes | O que você faz |
|---|---|---|
| `modelo`, `regras`, `dados` | as de 01/12, já corrigidas | nada |
| `tela` | **`JanelaBiblioteca`** (nova) | TODO 1 a 8 |
| `tela` | **`Principal`** (novo): abre a janela para você usar | nada |
| `tela` | `MenuBiblioteca`: a tela no terminal, que continua funcionando | nada |
| `testes` | `TesteBiblioteca`, `Verificador` | nada |

> **Não precisa copiar nada da prática anterior.** O que vocês fizeram em 01/12 já vem corrigido.

## Como abrir

1. Copie esta pasta para o computador do laboratório.
2. No NetBeans: **File > Open Project** e selecione a pasta `2026-12-08_Aula06_Janela` (ícone de xícara).
3. **Rode antes de mexer:** botão direito em `tela/Principal.java` > **Run File** (Shift+F6). Antes dos TODO, a janela abre com as listas vazias e os botões não fazem nada.
4. Complete os `TODO` **na ordem dos números**, rode o `Principal` de novo e confira com o roteiro de cliques abaixo.

## Como conferir a janela

Testar uma janela é clicar. Rode `tela/Principal.java` (Shift+F6) e siga este roteiro. A biblioteca de exemplo começa com Dom Casmurro, Vidas Secas, Revista do Campus e a leitora Ana.

| # | Faça | Tem que aparecer |
|---|---|---|
| 1 | Só abra a janela | 3 itens na lista; no rodapé, `Itens: 3 \| Disponíveis: 3 \| Leitores: 1` |
| 2 | Livro `O Cortiço`, autor `Aluísio Azevedo`, ano `1890` → **Adicionar** | o livro no fim da lista, os campos limpos, `Itens: 4` |
| 3 | Revista `Ciência Hoje`, edição `abc` → **Adicionar** | aviso `Ano/Edição precisa ser um número inteiro.` |
| 4 | Livro `dom casmurro` → **Adicionar** | aviso `Já existe um item com o título "dom casmurro"` (quem recusou foi a Biblioteca) |
| 5 | Buscar `cas` → **Buscar** | só Dom Casmurro e Vidas Secas; **Mostrar todos** volta a lista inteira |
| 6 | Selecione `Vidas Secas` → **Remover selecionado** | o item some, `Itens:` diminui |
| 7 | **Remover selecionado** sem selecionar nada | aviso `Selecione um item na lista.` |
| 8 | Aba Leitores: nome `Bruno` → **Cadastrar** | aviso `Cadastrado: 2 - Bruno (0/2)` e o Bruno na lista |
| 9 | **Cadastrar** com o nome vazio | aviso `Nome obrigatório` |

E as regras continuam conferidas sem tela: Run File em `testes/TesteBiblioteca.java` → `19 passaram, 0 falharam.` Se o teste das regras passa e a janela falha, o problema está na tela.

## Diagrama da tela

```mermaid
classDiagram
direction LR
class JFrame
class JanelaBiblioteca {
    -Biblioteca biblioteca
    -DefaultListModel~ItemBiblioteca~ modeloAcervo
    -DefaultListModel~Leitor~ modeloLeitores
    -JLabel rotuloResumo
    +JanelaBiblioteca(Biblioteca b)
    -criarAbaAcervo() JPanel
    -criarAbaLeitores() JPanel
    -adicionarItem() void
    -buscar() void
    -removerItem() void
    -cadastrarLeitor() void
    +atualizarTudo() void
}
JFrame <|-- JanelaBiblioteca
JanelaBiblioteca --> Biblioteca : só conhece ela
class MenuBiblioteca
MenuBiblioteca --> Biblioteca
```

A `JanelaBiblioteca` **é uma** janela (herda de `JFrame`) e só conhece a `Biblioteca`. O `MenuBiblioteca` também. Duas telas, as mesmas regras.

## O que cada TODO pede

**Montar a aba Leitores (cap. 15)**
- **TODO 1:** no painel `cadastro`, nesta ordem: `new JLabel("Nome:")`, o `campoNomeLeitor` e o `botaoCadastrar`.
- **TODO 2:** `botaoCadastrar.addActionListener(e -> cadastrarLeitor());`. Leia: "quando clicar, chame `cadastrarLeitor()`".

**A tela mostra o modelo (cap. 16)**
- **TODO 3:** `atualizarTudo()` enche as duas listas a partir da `Biblioteca` (use o `preencher`) e coloca no rodapé o `relatorio()` com a quebra de linha trocada por `"  —  "`.

**O roteiro de todo botão: ler, chamar, atualizar, avisar**
- **TODO 4:** no `adicionarItem`, criar um `Livro` (combo no índice 0; ano vazio vale 0) ou uma `Revista`. A variável `novo` é um `ItemBiblioteca`: cabem os dois (herança).
- **TODO 5:** `biblioteca.adicionarItem(novo)`, limpar os três campos e `atualizarTudo()`. Os `catch` já estão prontos e servem de modelo.
- **TODO 6:** `buscar()` limpa o `modeloAcervo` e coloca só o que `buscarPorTrecho` achar.
- **TODO 7:** `removerItem()` pede à `Biblioteca` dentro de um `try`; no `catch (RegraException e)`, `avisar(e.getMessage())`.
- **TODO 8:** `cadastrarLeitor()` cadastra pela `Biblioteca`, limpa, atualiza e avisa `"Cadastrado: " + novo`; no `catch (IllegalArgumentException e)`, avisa a mensagem (nome vazio).

## Armadilhas

- **Regra na tela.** `if (...)` de regra dentro da janela funciona na janela, mas o menu, os testes e o arquivo não têm a regra. A tela só **pede** à `Biblioteca`.
- **Guardar só na lista da tela** (`modeloAcervo.addElement(novo)`) e esquecer a `Biblioteca`: aparece na janela, mas a regra do título repetido não roda.
- **Esquecer o `atualizarTudo()`**: a ação funciona, mas a tela mostra o estado antigo.
- **`modelo.Livro@1b6d3586` na lista:** faltou o `toString()` (o nosso já existe).
- **A ordem dos `catch`:** `NumberFormatException` é uma `IllegalArgumentException`, por isso vem primeiro.

## Desafio extra (para quem terminar)

1. **Ver itens.** Na aba Leitores, um botão `Ver itens` que mostra num `JOptionPane` o que o leitor selecionado (`listaLeitores.getSelectedValue()`) está levando.
2. **Buscar com Enter.** `campoBusca.addActionListener(e -> buscar());`: o que muda?
3. **Contador na aba.** Mude o título da aba para `Acervo (4)` sempre que a lista mudar. Dica: `abas.setTitleAt(0, ...)` dentro do `atualizarTudo()` (o `abas` precisa virar atributo).

## Plano B, sem o NetBeans

No terminal, dentro desta pasta:

```powershell
New-Item -ItemType Directory -Force -Path build\classes | Out-Null
javac -encoding UTF-8 -d build\classes -sourcepath src src\tela\Principal.java src\tela\MenuBiblioteca.java src\testes\TesteBiblioteca.java
java -cp build\classes testes.TesteBiblioteca
java -cp build\classes tela.Principal
```

O molde compila e roda antes dos `TODO`; a janela só fica certa depois que você implementar.
