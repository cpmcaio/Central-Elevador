package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

public interface EstrategiaEscalonamento {

    String nome();
    Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar, List<Requisicao> pendentes);
}
