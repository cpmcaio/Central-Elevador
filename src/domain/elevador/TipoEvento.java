package domain.elevador;

/** Motivo de cada notificação do Elevador aos observers. */
public enum TipoEvento {
    REQUISICAO,
    PARTIDA,
    DESLOCAMENTO,
    CHEGADA,
    PORTA,
    ESTRATEGIA,
    EMERGENCIA
}
