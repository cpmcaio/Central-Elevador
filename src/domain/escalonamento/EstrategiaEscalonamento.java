package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/**
 * Strategy — decide PARA ONDE o elevador vai (itens l, m, n).
 * Não guarda estado entre chamadas: o sentido de varredura vem do Elevador.
 */
public interface EstrategiaEscalonamento {

    String nome();

    /**
     * @param andarAtual  andar em que o elevador está
     * @param sentido     último sentido de deslocamento do elevador
     * @param ultimoAndar andar mais alto (o SCAN precisa do extremo)
     * @param pendentes   cópia imutável das requisições, em ordem de chegada
     * @return andar de destino, ou vazio se não há pendências
     */
    Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar, List<Requisicao> pendentes);
}
