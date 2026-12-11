package app;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import domain.analise.AnalisadorDeDemanda;
import domain.analise.ResultadoAnalise;
import domain.comando.BotoeiraPavimento;
import domain.comando.CentralDeComando;
import domain.comando.ConfiguradorDePaineis;
import domain.comando.PainelCabine;
import domain.elevador.Direcao;
import domain.elevador.Elevador;
import domain.elevador.ParametrosElevador;
import domain.elevador.StatusElevador;
import domain.emergencia.ModuloIncendioAdapter;
import domain.escalonamento.Estrategias;
import domain.excecao.AnaliseIndisponivelException;
import domain.excecao.AndarInvalidoException;
import domain.excecao.BotaoInexistenteException;
import domain.excecao.CenarioInvalidoException;
import domain.excecao.ElevadorException;
import domain.observer.ColetorDeMetricas;
import externo.fabricantex.ModuloIncendioFabricanteX;
import infra.csv.AcaoCenario;
import infra.csv.Configuracao;
import ui.console.Console;
import ui.console.Painel;

/**
 * Executa as ações do cenário (E3). Monta um elevador novo a cada NOVO_ELEVADOR,
 * aperta botões como um usuário faria e mostra os erros sem interromper a simulação.
 * Não é um padrão: é o cliente da CentralDeComando.
 */
public class Simulador {

    private static final int LIMITE_ATE_PARAR = 500;

    private final Configuracao config;
    private final Console console;
    private Elevador elevador;
    private CentralDeComando central;
    private AnalisadorDeDemanda analisador;
    private PainelCabine painelCabine;
    private List<BotoeiraPavimento> botoeiras = List.of();
    private ModuloIncendioFabricanteX moduloIncendio;
    private ColetorDeMetricas metricas;
    private ResultadoAnalise recomendado;

    public Simulador(Configuracao config, Console console) {
        this.config = Objects.requireNonNull(config, "config");
        this.console = Objects.requireNonNull(console, "console");
    }

    public void executar(List<AcaoCenario> acoes) {
        for (AcaoCenario a : acoes) {
            try {
                aplicar(a);
            } catch (ElevadorException e) {
                console.exibir("  ✗ " + e.getMessage());
            }
        }
    }

    private void novoElevador() {
        ParametrosElevador p = config.parametros();
        moduloIncendio = new ModuloIncendioFabricanteX();
        elevador = new Elevador(p, Estrategias.porNome(config.estrategiaInicial()),
                new ModuloIncendioAdapter(moduloIncendio));
        metricas = new ColetorDeMetricas();
        elevador.assinar(new Painel(console));
        elevador.assinar(metricas);
        analisador = new AnalisadorDeDemanda(
                config.estrategiasAnalise().stream().map(Estrategias::porNome).toList());
        central = new CentralDeComando(elevador, analisador);
        recomendado = null;
        painelCabine = null;
        botoeiras = List.of();
        console.exibir("  Novo elevador: andares 0 a " + p.ultimoAndar()
                + ", estratégia " + config.estrategiaInicial().toUpperCase(Locale.ROOT)
                + ", " + elevador.getStatus().name().toLowerCase(Locale.ROOT)
                + " no andar " + elevador.getAndarAtual());
        ConfiguradorDePaineis configurador = new ConfiguradorDePaineis();
        painelCabine = configurador.criarPainelCabine(central, p.ultimoAndar());
        botoeiras = List.copyOf(configurador.criarBotoeiras(central, p.ultimoAndar()));
    }

    private void aplicar(AcaoCenario a) {
        switch (a.tipo()) {
            case TITULO -> {
                console.exibir("");
                console.exibir("=== " + a.argumentos().get(0) + " ===");
            }
            case NOVO_ELEVADOR -> novoElevador();
            case CABINE -> painel(a).pressionarAndar(a.inteiro(0));
            case PAVIMENTO -> {
                BotoeiraPavimento b = botoeira(a, a.inteiro(0));
                if (a.direcao(1) == Direcao.SUBIR) {
                    b.pressionarSubir();
                } else {
                    b.pressionarDescer();
                }
            }
            case ABRIR -> painel(a).pressionarAbrir();
            case FECHAR -> painel(a).pressionarFechar();
            case PASSOS -> {
                int n = a.inteiro(0);
                for (int i = 0; i < n; i++) {
                    central(a).passo();
                }
            }
            case ATE_PARAR -> ateParar(a);
            case ESTRATEGIA -> central(a).trocarEstrategia(Estrategias.porNome(a.argumentos().get(0)));
            case ANALISAR -> analisar(a);
            case APLICAR_RECOMENDACAO -> {
                central(a);
                if (recomendado == null) {
                    throw new AnaliseIndisponivelException("Nenhuma recomendação: use ANALISAR antes");
                }
                central.trocarEstrategia(Estrategias.porNome(recomendado.estrategia()));
            }
            case ALARME -> alarme(a);
            case NORMALIZAR -> {
                central(a);
                moduloIncendio.escreverRegistrador(ModuloIncendioFabricanteX.REG_ZONAS, 0);
                moduloIncendio.escreverRegistrador(ModuloIncendioFabricanteX.REG_STATUS, 0);
                console.exibir("  Central de incêndio: alarme normalizado");
            }
            case METRICAS -> {
                central(a);
                console.exibir("  Métricas: " + metricas.getPavimentos() + " pavimentos percorridos, "
                        + metricas.getParadas() + " paradas");
                metricas.zerar();
            }
        }
    }

    private void ateParar(AcaoCenario a) {
        central(a);
        int passos = 0;
        while (elevador.temPendencias() || elevador.getStatus() != StatusElevador.PARADO) {
            if (passos++ >= LIMITE_ATE_PARAR) {
                throw new ElevadorException("ATE_PARAR: o elevador não parou em " + LIMITE_ATE_PARAR + " passos");
            }
            central.passo();
        }
    }

    private void analisar(AcaoCenario a) {
        List<ResultadoAnalise> resultados = central(a).analisarDemanda();
        for (ResultadoAnalise r : resultados) {
            console.exibir("  " + r.estrategia() + ": " + r.pavimentos() + " pavimentos, " + r.paradas() + " paradas");
        }
        recomendado = analisador.recomendar(resultados);
        console.exibir("  Recomendada: " + recomendado.estrategia());
    }

    /** ALARME;1|3 — escreve a máscara de zonas (bit i = andar i) e liga o status. */
    private void alarme(AcaoCenario a) {
        central(a);
        int ultimoAndar = config.parametros().ultimoAndar();
        int mascara = 0;
        List<Integer> andares = a.andares(0);
        for (int andar : andares) {
            if (andar < 0 || andar > ultimoAndar) {
                throw new AndarInvalidoException(
                        "Andar inválido no alarme: " + andar + " (o prédio vai de 0 a " + ultimoAndar + ")");
            }
            mascara |= 1 << andar;
        }
        moduloIncendio.escreverRegistrador(ModuloIncendioFabricanteX.REG_ZONAS, mascara);
        moduloIncendio.escreverRegistrador(ModuloIncendioFabricanteX.REG_STATUS, 1);
        console.exibir("  Central de incêndio: alarme nos andares " + andares);
    }

    // ------------------------------ auxiliares ------------------------------

    private CentralDeComando central(AcaoCenario a) {
        if (central == null) {
            throw new CenarioInvalidoException(a.tipo() + " antes de NOVO_ELEVADOR", a.linha());
        }
        return central;
    }

    private PainelCabine painel(AcaoCenario a) {
        central(a);
        return painelCabine;
    }

    /** As botoeiras vêm indexadas pelo andar (ver ConfiguradorDePaineis). */
    private BotoeiraPavimento botoeira(AcaoCenario a, int andar) {
        central(a);
        if (andar < 0 || andar >= botoeiras.size()) {
            throw new BotaoInexistenteException("Não existe botoeira no andar " + andar);
        }
        return botoeiras.get(andar);
    }
}
