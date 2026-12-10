package infra.csv;

import java.util.Objects;

import domain.elevador.ParametrosElevador;
import domain.excecao.ConfiguracaoInvalidaException;

/** Conteúdo do config.csv. */
public record Configuracao(ParametrosElevador parametros, String estrategiaInicial) {

    public Configuracao {
        Objects.requireNonNull(parametros, "parametros");
        if (estrategiaInicial == null || estrategiaInicial.isBlank()) {
            throw new ConfiguracaoInvalidaException("estrategia não informada");
        }
    }
}
