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
 * Command — Receiver. Ponto de entrada único do sistema: os comandos dos botões
 * e o Simulador falam com a central, que só delega. Não orquestra transições
 * (isso é papel dos estados) nem escolhe destinos (papel da estratégia).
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

    /** Item n: troca o algoritmo em tempo de execução, sem alterar esta classe. */
    public void trocarEstrategia(EstrategiaEscalonamento e) {
        elevador.setEstrategia(e);
    }

    /** Item p: simula as estratégias sobre a demanda atual sem mover o elevador. */
    public List<ResultadoAnalise> analisarDemanda() {
        return analisador.analisar(elevador);
    }

    public void assinar(ElevadorObserver o) {
        elevador.assinar(o);
    }
}
