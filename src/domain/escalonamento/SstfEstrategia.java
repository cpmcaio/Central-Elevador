// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/** Strategy — ConcreteStrategy. SSTF — vai à requisição mais próxima; empate: prefere o sentido atual (parado conta como subir). */
public class SstfEstrategia implements EstrategiaEscalonamento {

    @Override
    public String nome() {
        return "SSTF";
    }

    @Override
    public Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar,
            List<Requisicao> pendentes) {
        boolean preferirDescer = sentido == Direcao.DESCER;
        Integer melhor = null;
        for (Requisicao r : pendentes) {
            if (melhor == null || melhorQue(r.andar(), melhor, andarAtual, preferirDescer)) {
                melhor = r.andar();
            }
        }
        return Optional.ofNullable(melhor);
    }

    private boolean melhorQue(int candidato, int atual, int andarAtual, boolean preferirDescer) {
        int distCandidato = Math.abs(candidato - andarAtual);
        int distAtual = Math.abs(atual - andarAtual);
        if (distCandidato != distAtual) {
            return distCandidato < distAtual;
        }
        // mesma distância: só há dois andares possíveis (um acima, um abaixo)
        boolean candidatoDesce = candidato < andarAtual;
        return candidatoDesce == preferirDescer && candidato != atual;
    }
}
