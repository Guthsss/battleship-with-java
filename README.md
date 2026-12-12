# Batalha Naval com Java

Jogo de Batalha Naval para dois jogadores, executado no terminal. Cada jogador posiciona sua frota em um tabuleiro de 10 × 10 e, em seguida, os jogadores alternam turnos tentando localizar e afundar os navios adversários.

## Funcionalidades

- Posicionamento horizontal ou vertical dos navios, com validação de coordenadas, tamanho, sobreposição e proximidade entre embarcações.
- Frota composta por porta-aviões (5 células), encouraçado (4), submarino (3), cruzador (3) e contratorpedeiro (2).
- Registro de acertos e tiros na água, exibição do tabuleiro de combate e aviso quando um navio é afundado.
- Alternância de turnos entre os dois jogadores até que toda a frota de um deles seja afundada.

## Tecnologias

- Java (o projeto do curso especifica Java 11).
- Gradle Wrapper para compilar e executar as tarefas do projeto.

É necessário ter um JDK 17 ou superior instalado para executar a versão do Gradle incluída no wrapper.

## Compilar e testar

No Windows, na raiz do repositório, execute:

```powershell
.\gradlew.bat build
```

Em macOS ou Linux, use `./gradlew build`.

## Executar

Abra o projeto na IDE e execute a classe principal `battleship.Main`, localizada em `Battleship with Java/task/src/battleship/Main.java`. O jogo solicita as coordenadas dos navios e dos disparos pelo terminal.

## Projeto de origem

Este projeto foi desenvolvido como parte do curso [Battleship with Java](https://hyperskill.org/projects/383) da Hyperskill.