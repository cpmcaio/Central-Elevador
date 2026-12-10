package infra.csv;

import java.util.List;
import java.util.Objects;

import domain.excecao.CenarioInvalidoException;

/** Uma linha de cenário: ação, argumentos e a linha do arquivo (para mensagens de erro). */
public record AcaoCenario(TipoAcao tipo, List<String> argumentos, int linha) {

    public AcaoCenario {
        Objects.requireNonNull(tipo, "tipo");
        argumentos = List.copyOf(argumentos);
        if (argumentos.size() != tipo.getArgumentos()) {
            throw new CenarioInvalidoException(tipo + " exige " + tipo.getArgumentos()
                    + " argumento(s), recebeu " + argumentos.size(), linha);
        }
    }
}
