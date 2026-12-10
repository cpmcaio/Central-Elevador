# Central-Elevador
Repositório dedicado ao projeto final da disciplina de Padrões de Projeto


## Estrutura

```
Central-Elevador/
├── .vscode/settings.json        # configuração do VS Code
├── src/                         # código-fonte
│   ├── app/
│   │   └── Main
│   ├── domain/
│   │   └── elevador/
│   │       ├── StatusElevador   # SUBINDO, DESCENDO, PARADO
│   │       ├── StatusPorta      # ABERTA, FECHADA
│   │       ├── SituacaoElevador # record enviado aos observers
│   │       ├── state/           # padrão State
│   │       │   ├── ElevadorState
│   │       │   └── Parado, Subindo, Descendo
│   │       └── observer/        # padrão Observer
│   │           └── ElevadorObserver
│   └── ui/
│       └── console/
│           ├── Console          # exibir, limpar, pausar
│           └── Painel           # observer concreto
└── bin/                         # classes compiladas
```

## Como rodar

### Pelo terminal

Requer o JDK instalado.

```
javac -d bin -sourcepath src src/app/Main.java
java -cp bin app.Main
```

### VS Code

1. Instale o *Extension Pack for Java*.
2. Abra a pasta do projeto. O `.vscode/settings.json` já define `src` como código-fonte e `bin` como saída.
3. Abra `src/app/Main.java` e clique em **Run** acima do método `main`.

### Eclipse

1. `File > New > Java Project`.
2. Desmarque **Use default location** e selecione a pasta `Central-Elevador`.
3. O Eclipse reconhece `src` como source folder e `bin` como saída.
4. Clique com o botão direito em `Main.java` e escolha `Run As > Java Application`.

Os arquivos de configuração do Eclipse (`.project`, `.classpath`, `.settings/`) são gerados localmente e não são versionados.
