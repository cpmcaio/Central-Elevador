package infra.csv;

/** Ações do cenário, com o número de argumentos que cada uma exige. */
public enum TipoAcao {
    TITULO(1),
    NOVO_ELEVADOR(0),
    CABINE(1),
    PAVIMENTO(2),
    ABRIR(0),
    FECHAR(0),
    PASSOS(1),
    ATE_PARAR(0),
    ESTRATEGIA(1),
    ANALISAR(0),
    APLICAR_RECOMENDACAO(0),
    ALARME(1),
    NORMALIZAR(0),
    METRICAS(0);

    private final int argumentos;

    TipoAcao(int argumentos) {
        this.argumentos = argumentos;
    }

    public int getArgumentos() {
        return argumentos;
    }
}
