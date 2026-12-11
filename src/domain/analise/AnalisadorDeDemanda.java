// RESPONSÁVEL: Igor — Memento
package domain.analise;

import java.util.ArrayList;
import java.util.List;

import domain.elevador.Elevador;
import domain.elevador.Elevador.Snapshot;
import domain.elevador.StatusElevador;
import domain.emergencia.SensorDeEmergencia;
import domain.escalonamento.EstrategiaEscalonamento;
import domain.excecao.AnaliseIndisponivelException;
import domain.observer.ColetorDeMetricas;

/**
 * Memento — Caretaker (item p). Salva o elevador real, restaura um gêmeo a partir
 * do mesmo Snapshot para cada estratégia e mede o percurso com um ColetorDeMetricas,
 * sem mover o elevador real. Guarda o Snapshot sem ler o conteúdo.
 */
public class AnalisadorDeDemanda {

    private static final int LIMITE_PASSOS = 1000;

    private final List<EstrategiaEscalonamento> estrategias;
    /** Mede o gêmeo; é assinado em cada gêmeo novo e zerado antes de cada simulação. */
    private final ColetorDeMetricas coletor = new ColetorDeMetricas();

    public AnalisadorDeDemanda(List<EstrategiaEscalonamento> estrategias) {
        if (estrategias == null) {
            throw new IllegalArgumentException("A lista de estratégias não pode ser nula");
        }
        this.estrategias = new ArrayList<>(estrategias);
    }

    /** Simula cada estratégia sobre a demanda atual do elevador real, sem movê-lo. */
    public List<ResultadoAnalise> analisar(Elevador real) {
        if (real == null) {
            throw new IllegalArgumentException("O elevador não pode ser nulo");
        }
        if (real.getStatus() == StatusElevador.EMERGENCIA) {
            throw new AnaliseIndisponivelException("Análise indisponível: elevador em emergência");
        }
        if (estrategias.isEmpty()) {
            throw new AnaliseIndisponivelException("Nenhuma estratégia para analisar");
        }

        Snapshot s = real.salvar();

        // Um único gêmeo, com sensor inativo e sem Painel: nada aparece na tela e o real não é tocado.
        Elevador gemeo = new Elevador(real.getParametros(), estrategias.get(0), SensorDeEmergencia.inativo());
        gemeo.assinar(coletor);

        List<ResultadoAnalise> resultados = new ArrayList<>();
        for (EstrategiaEscalonamento e : estrategias) {
            resultados.add(simular(gemeo, s, e));
        }
        return resultados;
    }

    /** Menor número de pavimentos; empate → menos paradas; persistindo, a primeira da lista. */
    public ResultadoAnalise recomendar(List<ResultadoAnalise> r) {
        if (r == null || r.isEmpty()) {
            throw new AnaliseIndisponivelException("Nenhum resultado para recomendar");
        }
        ResultadoAnalise melhor = r.get(0);
        for (ResultadoAnalise atual : r) {
            boolean menosPavimentos = atual.pavimentos() < melhor.pavimentos();
            boolean empateComMenosParadas = atual.pavimentos() == melhor.pavimentos()
                    && atual.paradas() < melhor.paradas();
            if (menosPavimentos || empateComMenosParadas) {
                melhor = atual;
            }
        }
        return melhor;
    }

    /** Volta o gêmeo ao Snapshot, troca a estratégia e roda até esvaziar a lista. */
    private ResultadoAnalise simular(Elevador gemeo, Snapshot s, EstrategiaEscalonamento e) {
        gemeo.restaurar(s);
        gemeo.setEstrategia(e);
        coletor.zerar();

        int passos = 0;
        while (gemeo.temPendencias() || gemeo.getStatus() != StatusElevador.PARADO) {
            if (passos == LIMITE_PASSOS) {
                throw new AnaliseIndisponivelException(
                        "A estratégia " + e.nome() + " não terminou em " + LIMITE_PASSOS + " passos");
            }
            gemeo.passo();
            passos++;
        }
        return new ResultadoAnalise(e.nome(), coletor.getPavimentos(), coletor.getParadas());
    }
}
