package infra.csv;

/** Converte os campos de uma linha de CSV em um objeto. Lança exceção com o número da linha. */
@FunctionalInterface
public interface ConversorDeLinha<T> {

    T converter(String[] campos, int linha);
}
