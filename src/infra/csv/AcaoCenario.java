package infra.csv;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import domain.elevador.Direcao;
import domain.escalonamento.Estrategias;
import domain.excecao.CenarioInvalidoException;
import domain.excecao.ConfiguracaoInvalidaException;

/**
 * Uma linha de cenário: ação, argumentos e a linha do arquivo (para mensagens de erro).
 * O formato dos argumentos (número, direção, nome de estratégia) é validado já na leitura;
 * as regras do prédio (andar existe, botão existe) ficam para a simulação.
 */
public record AcaoCenario(TipoAcao tipo, List<String> argumentos, int linha) {

    public AcaoCenario {
        Objects.requireNonNull(tipo, "tipo");
        argumentos = List.copyOf(argumentos);
        if (argumentos.size() != tipo.getArgumentos()) {
            throw new CenarioInvalidoException(tipo + " exige " + tipo.getArgumentos()
                    + " argumento(s), recebeu " + argumentos.size(), linha);
        }
        validarFormato(tipo, argumentos, linha);
    }

    public int inteiro(int indice) {
        return inteiro(argumentos.get(indice), linha);
    }

    public Direcao direcao(int indice) {
        return direcao(argumentos.get(indice), linha);
    }

    /** Andares separados por '|' (ex.: {@code 1|3}). */
    public List<Integer> andares(int indice) {
        return andares(argumentos.get(indice), linha);
    }

    private static void validarFormato(TipoAcao tipo, List<String> argumentos, int linha) {
        switch (tipo) {
            case CABINE, PASSOS -> inteiro(argumentos.get(0), linha);
            case PAVIMENTO -> {
                inteiro(argumentos.get(0), linha);
                if (direcao(argumentos.get(1), linha) == Direcao.NENHUMA) {
                    throw new CenarioInvalidoException("use SUBIR ou DESCER", linha);
                }
            }
            case ALARME -> andares(argumentos.get(0), linha);
            case ESTRATEGIA -> {
                try {
                    Estrategias.porNome(argumentos.get(0));
                } catch (ConfiguracaoInvalidaException e) {
                    throw new CenarioInvalidoException(e.getMessage(), linha);
                }
            }
            default -> { }
        }
    }

    private static int inteiro(String texto, int linha) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new CenarioInvalidoException("número esperado: '" + texto + "'", linha);
        }
    }

    private static Direcao direcao(String texto, int linha) {
        try {
            return Direcao.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new CenarioInvalidoException("direção inválida: '" + texto + "' (use SUBIR ou DESCER)", linha);
        }
    }

    private static List<Integer> andares(String texto, int linha) {
        List<Integer> andares = new ArrayList<>();
        for (String parte : texto.split("\\|")) {
            andares.add(inteiro(parte, linha));
        }
        return andares;
    }
}
