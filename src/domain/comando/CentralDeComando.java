package domain.comando;

import java.util.List;
import java.util.Objects;

import domain.analise.AnalisadorDeDemanda;
import domain.analise.ResultadoAnalise;
import domain.elevador.Elevador;
import domain.elevador.Requisicao;
import domain.escalonamento.EstrategiaEscalonamento;
import domain.observer.ElevadorObserver;

/**
 * Command — Receiver. Executa o que os comandos pedem, repassando ao {@link Elevador}
 * e ao {@link AnalisadorDeDemanda}. Não conhece os comandos concretos.
 */
public class CentralDeComando {

    private final Elevador elevador;
    private final AnalisadorDeDemanda analisador;

    public CentralDeComando(Elevador elevador, AnalisadorDeDemanda analisador) {
        this.elevador = Objects.requireNonNull(elevador, "elevador");
        this.analisador = Objects.requireNonNull(analisador, "analisador");
    }

    public boolean registrarRequisicao(Requisicao r) {
        return elevador.registrarRequisicao(r);
    }

    public boolean abrirPorta() {
        return elevador.abrirPorta();
    }

    public boolean fecharPorta() {
        return elevador.fecharPorta();
    }

    public void passo() {
        elevador.passo();
    }

    public void trocarEstrategia(EstrategiaEscalonamento e) {
        elevador.setEstrategia(e);
    }

    public List<ResultadoAnalise> analisarDemanda() {
        return analisador.analisar(elevador);
    }

    public void assinar(ElevadorObserver o) {
        elevador.assinar(o);
    }
}
