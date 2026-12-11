package infra.csv;

import java.util.List;
import java.util.Objects;

import domain.elevador.ParametrosElevador;
import domain.excecao.ConfiguracaoInvalidaException;

/** Conteúdo do config.csv. {@code estrategiasAnalise}: as estratégias que o ANALISAR simula. */
public record Configuracao(ParametrosElevador parametros, String estrategiaInicial,
        List<String> estrategiasAnalise) {

    public Configuracao {
        Objects.requireNonNull(parametros, "parametros");
        if (estrategiaInicial == null || estrategiaInicial.isBlank()) {
            throw new ConfiguracaoInvalidaException("estrategia não informada");
        }
        if (estrategiasAnalise == null || estrategiasAnalise.isEmpty()) {
            throw new ConfiguracaoInvalidaException("estrategiasAnalise não informada");
        }
        estrategiasAnalise = List.copyOf(estrategiasAnalise);
    }
}
