package domain.elevador;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import domain.emergencia.SensorDeEmergencia;
import domain.escalonamento.EstrategiaEscalonamento;
import domain.excecao.AnaliseIndisponivelException;
import domain.excecao.AndarInvalidoException;
import domain.excecao.BotaoInexistenteException;
import domain.excecao.RequisicaoInvalidaException;
import domain.observer.ElevadorObserver;

/**
 * O elevador. Um único objeto com papéis em 4 padrões:
 * <ul>
 * <li>State — Context: delega o comportamento ao {@link ElevadorState} atual;</li>
 * <li>Strategy — Context: pergunta à {@link EstrategiaEscalonamento} o próximo destino;</li>
 * <li>Observer — Publisher: avisa os {@link ElevadorObserver} a cada mudança;</li>
 * <li>Memento — Originator: cria e restaura {@link Snapshot};</li>
 * <li>Adapter — Client: consulta o {@link SensorDeEmergencia}.</li>
 * </ul>
 * Os métodos sem modificador (~ no diagrama) são usados só pelos estados, no mesmo pacote.
 */
public class Elevador {

    private final ParametrosElevador parametros;
    private int andarAtual;
    private StatusPorta porta;
    private Direcao ultimoSentido;
    private ElevadorState estado;
    private EstrategiaEscalonamento estrategia;
    private final SensorDeEmergencia sensor;
    private final List<Requisicao> pendentes = new ArrayList<>();
    private final List<ElevadorObserver> observers = new ArrayList<>();

    /** Item a: começa parado no térreo, com a porta aberta (item e). */
    public Elevador(ParametrosElevador p, EstrategiaEscalonamento e, SensorDeEmergencia s) {
        this.parametros = Objects.requireNonNull(p, "parametros");
        this.estrategia = Objects.requireNonNull(e, "estrategia");
        this.sensor = Objects.requireNonNull(s, "sensor");
        this.andarAtual = 0;
        this.porta = StatusPorta.ABERTA;
        this.ultimoSentido = Direcao.SUBIR;
        this.estado = new Parado(this);
    }

    // ===================== Operação =====================

    /** Um tique: verifica o alarme e delega ao estado atual. */
    public void passo() {
        if (sensor.emAlarme() && getStatus() != StatusElevador.EMERGENCIA) {
            mudarEstado(new EmEmergencia(this));
        }
        estado.passo();
    }

    /**
     * @return true se a requisição entrou na lista; false se o estado recusou ou se ela já existia
     * @throws AndarInvalidoException se o andar está fora do prédio
     * @throws RequisicaoInvalidaException se a origem não combina com a direção
     * @throws BotaoInexistenteException para ↑ no último andar ou ↓ no térreo
     */
    public boolean registrarRequisicao(Requisicao r) {
        Objects.requireNonNull(r, "requisicao");
        int ultimoAndar = parametros.ultimoAndar();
        if (r.andar() < 0 || r.andar() > ultimoAndar) {
            throw new AndarInvalidoException(
                    "Andar inválido: " + r.andar() + " (o prédio vai de 0 a " + ultimoAndar + ")");
        }
        if ((r.origem() == Origem.CABINE) != (r.direcao() == Direcao.NENHUMA)) {
            throw new RequisicaoInvalidaException(
                    "Chamada da cabine não tem sentido; chamada de pavimento é SUBIR ou DESCER");
        }
        if (r.direcao() == Direcao.SUBIR && r.andar() == ultimoAndar) {
            throw new BotaoInexistenteException("Não existe botão ↑ no andar " + r.andar());
        }
        if (r.direcao() == Direcao.DESCER && r.andar() == 0) {
            throw new BotaoInexistenteException("Não existe botão ↓ no andar 0");
        }
        if (!estado.aceitarRequisicao(r) || pendentes.contains(r)) {
            return false;
        }
        pendentes.add(r);
        notificar(TipoEvento.REQUISICAO);
        return true;
    }

    public boolean abrirPorta() {
        return estado.abrirPorta();
    }

    public boolean fecharPorta() {
        return estado.fecharPorta();
    }

    public ParametrosElevador getParametros() {
        return parametros;
    }

    public StatusElevador getStatus() {
        return estado.obterStatus();
    }

    public int getAndarAtual() {
        return andarAtual;
    }

    public boolean temPendencias() {
        return !pendentes.isEmpty();
    }

    // ===================== Strategy =====================

    public void setEstrategia(EstrategiaEscalonamento e) {
        this.estrategia = Objects.requireNonNull(e, "estrategia");
        notificar(TipoEvento.ESTRATEGIA);
    }

    Optional<Integer> proximoDestino() {
        return estrategia.proximoDestino(andarAtual, ultimoSentido, parametros.ultimoAndar(), List.copyOf(pendentes));
    }

    // ===================== Observer =====================

    public void assinar(ElevadorObserver o) {
        observers.add(Objects.requireNonNull(o, "observer"));
    }

    public void cancelar(ElevadorObserver o) {
        observers.remove(o);
    }

    private void notificar(TipoEvento t) {
        SituacaoElevador s = new SituacaoElevador(t, getStatus(), andarAtual, porta, pendentes);
        for (ElevadorObserver o : List.copyOf(observers)) {
            o.atualizar(s);
        }
    }

    // ===================== Memento =====================

    /**
     * @throws AnaliseIndisponivelException durante uma emergência
     */
    public Snapshot salvar() {
        if (getStatus() == StatusElevador.EMERGENCIA) {
            throw new AnaliseIndisponivelException("Análise indisponível: elevador em emergência");
        }
        return new Snapshot(andarAtual, getStatus(), porta, ultimoSentido, pendentes);
    }

    /**
     * Volta ao momento salvo. O objeto de estado é recriado apontando para ESTE elevador;
     * aoEntrar() não é chamado e nada é notificado.
     */
    public void restaurar(Snapshot s) {
        Objects.requireNonNull(s, "snapshot");
        this.andarAtual = s.andar;
        this.porta = s.porta;
        this.ultimoSentido = s.ultimoSentido;
        this.pendentes.clear();
        this.pendentes.addAll(s.pendentes);
        this.estado = switch (s.status) {
            case PARADO -> new Parado(this);
            case SUBINDO -> new Subindo(this);
            case DESCENDO -> new Descendo(this);
            case EMERGENCIA -> throw new AnaliseIndisponivelException("Snapshot em emergência não pode ser restaurado");
        };
    }

    // ============ usados só pelos estados (package-private) ============

    /**
     * Troca de estado: o novo passa a valer antes de aoSair() e aoEntrar(), para que nenhum
     * observador veja o status antigo com a porta já alterada (ex.: PARADO com porta fechada).
     */
    void mudarEstado(ElevadorState novo) {
        Objects.requireNonNull(novo, "estado");
        ElevadorState anterior = estado;
        estado = novo;
        anterior.aoSair();
        estado.aoEntrar();
        notificar(novo.eventoDeEntrada());
    }

    void moverUmAndar(Direcao d) {
        int delta = switch (d) {
            case SUBIR -> 1;
            case DESCER -> -1;
            case NENHUMA -> throw new IllegalArgumentException("moverUmAndar exige SUBIR ou DESCER");
        };
        int destino = andarAtual + delta;
        if (destino < 0 || destino > parametros.ultimoAndar()) {
            throw new IllegalStateException("Movimento para fora do prédio: andar " + destino);
        }
        andarAtual = destino;
        ultimoSentido = d;
        notificar(TipoEvento.DESLOCAMENTO);
    }

    void abrirPortaInterna() {
        if (porta == StatusPorta.ABERTA) {
            return;
        }
        porta = StatusPorta.ABERTA;
        notificar(TipoEvento.PORTA);
    }

    void fecharPortaInterna() {
        if (porta == StatusPorta.FECHADA) {
            return;
        }
        porta = StatusPorta.FECHADA;
        notificar(TipoEvento.PORTA);
    }

    boolean temRequisicaoNoAndarAtual() {
        return pendentes.stream().anyMatch(r -> r.andar() == andarAtual);
    }

    /** Remove todas as requisições do andar atual, de qualquer origem ou sentido. */
    void atenderAndarAtual() {
        pendentes.removeIf(r -> r.andar() == andarAtual);
    }

    void cancelarRequisicoes() {
        pendentes.clear();
    }

    boolean sensorEmAlarme() {
        return sensor.emAlarme();
    }

    Set<Integer> andaresAfetados() {
        return sensor.andaresAfetados();
    }

    /**
     * Memento. Só o Elevador lê os campos: o Caretaker (AnalisadorDeDemanda)
     * guarda e devolve o objeto sem conhecer o conteúdo. Não guarda estratégia,
     * observers nem a contagem de porta do Parado.
     */
    public static final class Snapshot {

        private final int andar;
        private final StatusElevador status;
        private final StatusPorta porta;
        private final Direcao ultimoSentido;
        private final List<Requisicao> pendentes;

        private Snapshot(int andar, StatusElevador status, StatusPorta porta, Direcao ultimoSentido,
                List<Requisicao> pendentes) {
            this.andar = andar;
            this.status = status;
            this.porta = porta;
            this.ultimoSentido = ultimoSentido;
            this.pendentes = List.copyOf(pendentes);
        }
    }
}
