# Prática: o sistema completo (biblioteca, parte 7)

POO I • 3º INF • 15/12/2026 • aulas 1 a 4 • Apostila: cap. 17 e 18

A última parte. A janela ganha a aba **Empréstimos**, e o **Principal** junta tudo: carrega os arquivos quando abre e salva quando fecha. No fim desta prática, cada camada que construímos desde outubro trabalha junta: **modelo, regras, dados, tela e testes**.

| Pacote | Classes | O que você faz |
|---|---|---|
| `modelo`, `regras`, `dados` | as de 01/12, já corrigidas | nada |
| `tela` | `JanelaBiblioteca`: a de 08/12 + a aba **Empréstimos** (já montada) | TODO 1 a 4 |
| `tela` | **`Principal`**: carrega, abre a janela e salva | TODO 5 e 6 |
| `tela` | `MenuBiblioteca` | nada |
| `testes` | `TesteBiblioteca`, `Verificador` | nada |
| (padrão) | `Aplicacao`: confere o carregar e o salvar do `Principal` | nada: é o teste, não altere |

> **Não precisa copiar nada da prática anterior.** O que vocês fizeram em 08/12 já vem corrigido.

## Como abrir

1. Copie esta pasta para o computador do laboratório.
2. No NetBeans: **File > Open Project** e selecione a pasta `2026-12-15_Aula07_Sistema` (ícone de xícara).
3. **Rode antes de mexer:** Run File (Shift+F6) em `Aplicacao.java`. Antes dos TODO, a biblioteca carregada vem vazia (`Itens: 0`) e nada é salvo.
4. Complete os `TODO` **na ordem dos números**. Os TODO 5 e 6 você confere com a `Aplicacao` (os `// Esperado:`). Os TODO 1 a 4, a aba Empréstimos, você confere **clicando**: rode `tela/Principal.java` e siga o roteiro abaixo.

## Como conferir a janela

Rode `tela/Principal.java`. O caminho da pasta dos dados aparece no Output. Na primeira vez a biblioteca abre vazia: cadastre na aba Acervo `Dom Casmurro`, `Vidas Secas` e `O Cortiço`, e na aba Leitores a `Ana`.

| # | Faça (aba Empréstimos) | Tem que aparecer |
|---|---|---|
| 1 | Leitor `Ana`, item `Dom Casmurro` → **Emprestar** | o livro na lista "Com o leitor escolhido" e no Histórico; ele some da caixa de itens |
| 2 | Empreste também `Vidas Secas` | a Ana com 2 itens |
| 3 | Tente emprestar `O Cortiço` | aviso `Ana já está com 2 itens` (quem recusou foi a Biblioteca) |
| 4 | Selecione `Dom Casmurro` na lista da Ana → **Devolver selecionado** | ele sai da lista da Ana e volta para a caixa de itens |
| 5 | **Devolver selecionado** sem selecionar nada | aviso `Selecione na lista o item a devolver.` |
| 6 | **Feche a janela** e rode o `Principal` de novo | tudo voltou: a Ana com `Vidas Secas` e o histórico de empréstimos em aberto |

## A vida de um clique

```mermaid
flowchart LR
    B["🖱️ botão Emprestar"] --> J["🖥️ tela<br/>JanelaBiblioteca.emprestar()"]
    J --> R["⚖️ regras<br/>Biblioteca.emprestar(...)"]
    R --> M["📦 modelo<br/>item emprestado,<br/>nasce o Emprestimo"]
    R -. "RegraException" .-> J
    J --> A["🖥️ atualizarTudo()<br/>a tela espelha"]
    F["❌ fechar a janela"] --> P["🚀 Principal"] --> D["💾 dados<br/>ArquivoCsv.salvar"]
```

O `Principal` é o **montador**: o único que conhece todas as camadas. Ele cria o `ArquivoCsv`, carrega a `Biblioteca`, entrega a `Biblioteca` para a janela e, quando a janela fecha, salva.

## O que cada TODO pede

**Aba Empréstimos (`JanelaBiblioteca`)**: o mesmo roteiro de todo botão (ler, chamar, atualizar, avisar)
- **TODO 1:** `emprestar()`: dentro de um `try`, `biblioteca.emprestar(leitor, item)` e `atualizarTudo()`; no `catch (RegraException e)`, `avisar(e.getMessage())`. **A janela não confere limite nenhum:** quem decide é a `Biblioteca`.
- **TODO 2:** `devolver()`: igual, com `biblioteca.devolver(leitor, item)`.
- **TODO 3:** no `atualizarTudo()`, a caixa de itens recebe só os `itensDisponiveis()` e o histórico recebe o `getHistorico()`.
- **TODO 4:** `mostrarItensDoLeitor()`: pegue o leitor da caixa com o cast `(Leitor) comboLeitor.getSelectedItem()` e, se não for `null`, coloque cada item de `leitor.getItens()` no `modeloDoLeitor`.

**Principal**
- **TODO 5:** `carregar(arquivo)`: dentro de um `try`, devolva `arquivo.carregar("Biblioteca do Campus VG")`. No `catch (Exception e)`, mostre `Não consegui ler os dados: ` + a mensagem e devolva uma `Biblioteca` nova, vazia. **Arquivo estragado não pode travar o sistema.**
- **TODO 6:** `salvar(arquivo, biblioteca)`: dentro de um `try`, `arquivo.salvar(biblioteca)` e mostre `Dados salvos.`. No `catch (IOException e)`, mostre `Não consegui salvar: ` + a mensagem.

## Por que `DISPOSE_ON_CLOSE`?

Com `EXIT_ON_CLOSE` (da semana passada), fechar a janela encerra o programa **na hora**, sem tempo de salvar. Com `DISPOSE_ON_CLOSE`, a janela fecha, o `WindowListener` do `Principal` salva e só então chama `System.exit(0)`.

## Entrega final

Pelo **formulário do Moodle** (link do Google Drive ou do GitHub), no prazo que estiver no Moodle:

1. **Este projeto** com os 6 TODO funcionando: a `Aplicacao` confere com os `// Esperado:`, o roteiro de cliques da janela funciona e o `TesteBiblioteca` termina com `0 falharam`.
2. **Uma melhoria do cap. 18**, à sua escolha:

   | Melhoria | O que envolve |
   |---|---|
   | **Remover leitor** | só se não estiver com nenhum item; regra na `Biblioteca`, botão na aba Leitores |
   | **Busca por autor** | trecho do nome do autor, só livros (`instanceof`); campo e botão na aba Acervo |
   | **DVD** | nova subclasse `Dvd` (título, duração); entra no acervo, no empréstimo e no CSV |

   Outras do cap. 18 (prazo e atraso, reserva, os 3 mais emprestados) valem se combinadas antes com o professor.
3. **Um teste novo** no `TesteBiblioteca` para a regra da sua melhoria: o caminho certo e o que deve ser recusado.
4. **O diagrama atualizado** com a sua melhoria (foto do papel ou Mermaid no `LEIAME`).

**O caminho de toda mudança:** desenhe a mudança no diagrama → escreva a regra (em `regras` ou `modelo`) e o teste → só então mexa na tela → rode os testes, use a janela, feche e abra de novo.

**O que é avaliado** (cap. 18): a melhoria funciona na janela e sobrevive a fechar e abrir; a regra nova está em `modelo`/`regras`, não na tela; os testes cobrem o caminho certo e o recusado; o diagrama bate com o código.

## Armadilhas

- **Regra na janela:** `if (leitor.quantidadeItens() < 2)` dentro do `emprestar()` da tela. Funciona na janela, mas o menu, os testes e o arquivo não têm a regra.
- **Chamar `leitor.receber(item)` direto da tela.** Isso pula as regras. A tela só conversa com a `Biblioteca`.
- **Esquecer o `atualizarTudo()`:** a ação funciona, mas a tela continua mostrando o estado antigo.
- **Apagar a pasta `poo1_dados_biblioteca`** (na sua pasta de usuário) sem querer: o sistema começa vazio, e isso não é erro.

## Plano B, sem o NetBeans

No terminal, dentro desta pasta:

```powershell
New-Item -ItemType Directory -Force -Path build\classes | Out-Null
javac -encoding UTF-8 -d build\classes -sourcepath src src\Aplicacao.java src\tela\Principal.java src\tela\MenuBiblioteca.java src\testes\TesteBiblioteca.java
java -cp build\classes Aplicacao
java -cp build\classes testes.TesteBiblioteca
java -cp build\classes tela.Principal
```
