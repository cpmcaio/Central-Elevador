package ui.console;

public class Console {

    public void exibir(String texto) {
        System.out.println(texto);
    }

    public void limpar() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public void pausar(long milissegundos) {
        try {
            Thread.sleep(milissegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // restaura o sinal de interrupção
        }
    }
}
