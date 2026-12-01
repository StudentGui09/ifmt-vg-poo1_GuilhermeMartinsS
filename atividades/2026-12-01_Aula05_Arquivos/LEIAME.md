# Prática: arquivos e o mapa do projeto (biblioteca, parte 5)

POO I • 3º INF • 01/12/2026 • aulas 1 a 4 • Apostila: cap. 11, 12 e 14

Continuação de 17/11. Até agora, tudo sumia quando o programa fechava. Hoje a biblioteca **ganha memória**: uma camada nova, `dados`, grava tudo em arquivos **CSV** e lê de volta. Antes disso, o acervo ganha três métodos que a janela vai usar na semana que vem: **remover**, **buscar por trecho** e o **histórico**.

| Pacote | Classes | O que você faz |
|---|---|---|
| `modelo` | `ItemBiblioteca`, `Livro`, `Revista`, `Leitor`, `Emprestimo` | nada: já vêm prontas |
| `regras` | `Biblioteca`, `RegraException` | TODO 1 a 4 |
| `dados` | **`ArquivoCsv`** (nova) | TODO 5 a 10 |
| `tela` | `MenuBiblioteca` | nada: o menu de 17/11, pronto |
| `testes` | `Verificador`, `TesteBiblioteca` | TODO 11 e 12 |
| (padrão) | `Aplicacao` | nada: é o teste, não altere |

> **Não precisa copiar nada da prática anterior.** O que vocês fizeram em 17/11 já vem corrigido.

## Como abrir

1. Copie esta pasta para o computador do laboratório.
2. No NetBeans: **File > Open Project** e selecione a pasta `2026-12-01_Aula05_Arquivos` (ícone de xícara).
3. Em Source Packages aparecem seis pacotes: `<default package>`, `dados`, `modelo`, `regras`, `tela` e `testes`.
4. **Rode antes de mexer:** botão direito em `Aplicacao.java` > **Run File** (Shift+F6). Repare: a busca não acha nada, o item emprestado é removido (`ERRO:`) e os arquivos saem vazios.
5. Complete os `TODO` **na ordem dos números**. Confira com os comentários `// Esperado:` do `main`.

## O mapa do projeto

```mermaid
flowchart TB
    T["🖥️ tela<br/>MenuBiblioteca"] --> R["⚖️ regras<br/>Biblioteca"]
    X["🧪 testes<br/>TesteBiblioteca"] --> R
    D["💾 dados (novo)<br/>ArquivoCsv"] --> R
    R --> M["📦 modelo<br/>Leitor, Livro, Revista, Emprestimo"]
    D --> M
```

**As setas só apontam para dentro.** A tela, os testes e os dados conhecem a `Biblioteca`; a `Biblioteca` conhece o modelo. O contrário não pode:

| Pode | Não pode |
|---|---|
| a tela chamar `biblioteca.emprestar(...)` | a `Biblioteca` escrever na tela (`println`) |
| os dados lerem `b.getAcervo()` | a `Biblioteca` abrir arquivo |
| a `Biblioteca` chamar `leitor.receber(item)` | o modelo conhecer a `Biblioteca` |

É por isso que dá para trocar a tela (semana que vem vira janela) ou o arquivo sem mexer nas regras: **acoplamento baixo**.

## Diagrama de classes (o que é novo)

```mermaid
classDiagram
direction LR
namespace regras {
    class Biblioteca {
        +removerItem(ItemBiblioteca item) void
        +buscarPorTrecho(String trecho) ArrayList~ItemBiblioteca~
        +getHistorico() ArrayList~Emprestimo~
        +adicionarLeitor(Leitor leitor) void
    }
}
namespace dados {
    class ArquivoCsv {
        -Path pasta
        +ArquivoCsv(Path pasta)
        +salvar(Biblioteca b) void
        +carregar(String nome) Biblioteca
        -ler(String arquivo) ArrayList~String~
    }
}
ArquivoCsv ..> Biblioteca : usa
ArquivoCsv ..> Livro : cria
ArquivoCsv ..> Leitor : cria
```

## Os arquivos

O `ArquivoCsv` grava três arquivos na pasta `dados_biblioteca`, dentro da pasta do projeto. Abra no Bloco de Notas para ver:

```
acervo.csv        LIVRO;Dom Casmurro;Machado de Assis;1899
                  REVISTA;Revista do Campus;12
leitores.csv      1;Ana
emprestimos.csv   1;Dom Casmurro;2026-12-01      (só os em aberto)
```

## Regras que o código precisa cumprir

**Biblioteca** (TODO 1 a 4)
- `removerItem(item)`: item emprestado é recusado com `RegraException("Não dá para remover um item emprestado")`; senão, sai do acervo.
- `buscarPorTrecho("CAS")` acha `Dom Casmurro` e `Vidas Secas`: compare os dois textos em minúsculas (`toLowerCase` e `contains`).
- `getHistorico()` devolve **uma cópia** da lista de empréstimos (como o `getAcervo` faz), com os em aberto e os devolvidos.

**ArquivoCsv.salvar** (TODO 5 a 7)
- Cada item vira uma linha. Use `instanceof` para saber se é `Livro` ou `Revista` e o cast `(Livro) item` para chegar ao `getAutor()`.
- Leitor: `matricula;nome`. Empréstimo **em aberto**: `matricula;titulo;data`.

**ArquivoCsv.carregar** (TODO 8 a 10): **nesta ordem**
1. Acervo: `p[0]` diz o tipo; números chegam como texto (`Integer.parseInt`).
2. Leitores: `new Leitor(matricula, nome)`, para voltar com a **mesma** matrícula, e `b.adicionarLeitor(...)`.
3. Empréstimos: ache o leitor e o item e peça `b.emprestar(leitor, item, LocalDate.parse(p[2]))`. **Nada de `new Emprestimo` aqui:** só a Biblioteca cria empréstimo, e assim as regras valem também na leitura.

**TesteBiblioteca** (TODO 11 e 12)
- Escreva os dois testes que faltam, no mesmo formato dos outros. A última linha deve ser `19 passaram, 0 falharam.`
- Os testes de arquivo usam `Files.createTempDirectory`: uma pasta nova e vazia, que não mexe nos seus arquivos.

## IOException

Mexer em disco pode dar errado por motivos fora do programa (pasta sem permissão, disco cheio). Por isso `Files.write` e `Files.readAllLines` lançam `IOException`, e o Java **obriga** a tratar com `try/catch` ou a avisar com `throws IOException` na assinatura, como fazem `salvar` e `carregar`. A nossa `RegraException` é diferente: estende `RuntimeException`, e o Java não obriga.

## Desafio extra (para quem terminar)

1. **O histórico some.** A `Aplicacao` mostra `Histórico depois de ler: 2`: o empréstimo devolvido não foi gravado. Grave todos os empréstimos com a situação (`matricula;titulo;data;ativo`) e, na leitura, encerre os devolvidos. Cuidado: um item devolvido pode ter sido emprestado de novo.
2. **Título com `;`.** O que acontece se alguém cadastrar o livro `Café; com leite`? Faça a `Biblioteca` recusar títulos com `;` e escreva um teste para isso.
3. **Arquivo estragado.** Escreva à mão uma linha `LIVRO;Sem ano` no `acervo.csv` e rode. Faça o `carregar` pular só a linha ruim e continuar.

## Plano B, sem o NetBeans

No terminal, dentro desta pasta:

```powershell
New-Item -ItemType Directory -Force -Path build\classes | Out-Null
javac -encoding UTF-8 -d build\classes -sourcepath src src\Aplicacao.java src\tela\MenuBiblioteca.java src\testes\TesteBiblioteca.java
java -cp build\classes Aplicacao
java -cp build\classes testes.TesteBiblioteca
```

O molde compila e roda antes dos `TODO`; a saída só fica certa depois que você implementar.
