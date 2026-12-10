package ui.console;

import java.io.PrintStream;
import java.util.Objects;

/** Única saída de texto do sistema. O PrintStream é injetado pelo Main. */
public class Console {

    private final PrintStream saida;

    public Console(PrintStream saida) {
        this.saida = Objects.requireNonNull(saida, "saida");
    }

    public void exibir(String texto) {
        saida.println(texto);
    }
}
