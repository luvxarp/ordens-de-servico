# Sistema de Ordens de Serviço

Programa em Java (Swing) pra controlar os consertos de uma loja de informática:
celular, notebook, computador. Substitui o controle em caderno/de memória.

Interface escura, minimalista, inspirada no design do Spotify: menu lateral
com filtros por status, busca no topo, lista de ordens em cards e um pop-up
(modal) pra cadastrar/editar — sem formulário fixo ocupando a tela.

## O que ele faz

- Lista todas as ordens de serviço numa tela limpa (cliente, aparelho, status
  em "badge" colorido, valor e data de entrada)
- Menu lateral filtra por status (Em análise, Em conserto, Aguardando peça,
  Pronto, Entregue), com contador de quantas ordens tem em cada um
- Busca por cliente, aparelho ou status, em tempo real
- Clicar em qualquer linha abre um pop-up com todos os detalhes pra editar
- Botão "+ Nova ordem" abre o mesmo pop-up em branco pra cadastrar
- Excluir uma ordem é feito de dentro do pop-up de edição, com confirmação
- Data de entrada automática ao cadastrar, e data de saída automática quando
  o status vira "Entregue"
- Banco de dados SQLite local (`ordens.db`) — não precisa instalar nada
  separado, nem internet pra usar o programa no dia a dia

## Dados de exemplo já no banco

Na primeira vez que o programa roda (banco vazio), ele já vem com **12 ordens
de exemplo** cadastradas — aparelhos, defeitos, peças e valores variados, pra
já mostrar o sistema funcionando de verdade e com todos os status usados.

Só que **cliente e telefone ficam propositalmente em branco**. Clique em cada
linha e preencha com nomes e números reais de clientes da loja — assim, ao
tirar o print pra usar como evidência do trabalho, os dados de nome/telefone
são de verdade, e o resto (aparelho, defeito, valor) fica plausível.

Se quiser recomeçar do zero sem os exemplos, é só apagar o arquivo `ordens.db`
antes de abrir o programa (ele semeia de novo só quando o banco está vazio).

## Pré-requisitos pra compilar

- Java 17 ou mais novo (JDK, não só o JRE)
- Maven

No WSL/Ubuntu, se não tiver:
```
sudo apt install openjdk-21-jdk-headless maven
```

## Como compilar e rodar

```
mvn clean package
java -jar target/ordens-servico.jar
```

O comando `mvn clean package` baixa o driver do SQLite automaticamente (precisa
de internet só nessa parte). Depois disso, o `.jar` gerado já roda sozinho,
sem precisar de internet nem de instalar mais nada.

## Onde fica o banco de dados

O arquivo `ordens.db` é criado automaticamente na primeira vez que o programa
roda, na mesma pasta de onde você executa o `java -jar`. Pra levar o histórico
de ordens pra outro PC, basta copiar esse arquivo junto com o `.jar`.

## Estrutura do projeto

```
src/main/java/ordemservico/
├── Main.java                          -> ponto de entrada: prepara banco, aplica tema, abre a tela
├── modelo/
│   └── OrdemServico.java              -> representa uma ordem de serviço
├── dao/
│   ├── ConexaoBD.java                 -> conexão com o SQLite + criação da tabela
│   ├── OrdemServicoDAO.java           -> inserir, listar, atualizar, excluir, buscar
│   └── Semeador.java                  -> popula o banco com exemplos na primeira vez
└── ui/
    ├── Tema.java                      -> cores, fontes e estilo global (tema escuro)
    ├── JanelaPrincipal.java           -> tela principal (sidebar + busca + lista)
    ├── DialogOrdem.java               -> pop-up de cadastro/edição/exclusão
    └── componentes/
        ├── BotaoArredondado.java      -> botão com cantos arredondados (cheio ou contorno)
        ├── CampoTexto.java            -> campo de texto arredondado com destaque no foco
        ├── AreaTextoArredondada.java  -> versão multi-linha do campo de texto
        ├── ItemNavegacao.java         -> item clicável do menu lateral
        └── ScrollBarEscuro.java       -> barra de rolagem fina e escura
```

## Personalizando

- Cores e fontes ficam todas centralizadas em `ui/Tema.java` — pra mudar a cor
  de destaque (hoje um verde estilo Spotify), é só trocar `Tema.ACCENT`.
- As opções de status ficam no array `STATUS_LISTA`, em `JanelaPrincipal` e
  `STATUS_OPCOES` em `DialogOrdem` (mantenha os dois iguais).
- O nome do "logo" na sidebar (`OS` + "Ordens") fica no método `criarLogo()`
  em `JanelaPrincipal`.

## Pra usar como evidência do trabalho de extensão

Depois de preencher alguns clientes reais, um print da tela principal (com a
lista de ordens) e um print do pop-up de edição servem como evidência de que
a atividade foi implementada e testada com o negócio de verdade.
