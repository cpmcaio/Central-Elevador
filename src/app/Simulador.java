package app;

import java.util.ArrayList;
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
import domain.escalonamento.EstrategiaEscalonamento;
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
    /**
     * Pausa entre as partes e a cada andar percorrido, para dar tempo de ler o painel.
     * Padrão: 1 s. Para rodar sem pausa: java -Dpausa=0 -cp bin app.Main
     */
    private static final int SEGUNDOS_DE_PAUSA = Math.max(0, Integer.getInteger("pausa", 1));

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
    private boolean primeiraParte = true;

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
            } catch (UnsupportedOperationException e) {
                console.exibir("  … não implementado: " + e.getMessage());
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
        analisador = new AnalisadorDeDemanda(List.copyOf(Estrategias.todas().values()));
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
                if (primeiraParte) {
                    primeiraParte = false;
                } else {
                    esperar(SEGUNDOS_DE_PAUSA);
                }
                console.exibir("");
                console.exibir("=== " + a.argumentos().get(0) + " ===");
            }
            case NOVO_ELEVADOR -> novoElevador();
            case CABINE -> {
                int andar = inteiro(a, 0);
                PainelCabine p = painel(a);
                console.exibir("  Cabine: botão do andar " + andar);
                p.pressionarAndar(andar);
                avisarSeRecusada(andar);
            }
            case PAVIMENTO -> {
                int andar = inteiro(a, 0);
                Direcao d = direcao(a, 1);
                BotoeiraPavimento b = botoeira(a, andar);
                switch (d) {
                    case SUBIR -> {
                        console.exibir("  Pavimento " + andar + ": botão ↑");
                        b.pressionarSubir();
                    }
                    case DESCER -> {
                        console.exibir("  Pavimento " + andar + ": botão ↓");
                        b.pressionarDescer();
                    }
                    case NENHUMA -> throw new CenarioInvalidoException("use SUBIR ou DESCER", a.linha());
                }
                avisarSeRecusada(andar);
            }
            case ABRIR -> {
                PainelCabine p = painel(a);
                console.exibir("  Cabine: botão abrir porta");
                p.pressionarAbrir();
                explicarBotaoDePorta(true);
            }
            case FECHAR -> {
                PainelCabine p = painel(a);
                console.exibir("  Cabine: botão fechar porta");
                p.pressionarFechar();
                explicarBotaoDePorta(false);
            }
            case PASSOS -> {
                int n = inteiro(a, 0);
                central(a); // lança CenarioInvalidoException se não houver NOVO_ELEVADOR
                for (int i = 0; i < n; i++) {
                    passoComPausa();
                }
            }
            case ATE_PARAR -> ateParar(a);
            case ESTRATEGIA -> {
                EstrategiaEscalonamento e = Estrategias.porNome(a.argumentos().get(0));
                central(a).trocarEstrategia(e);
                console.exibir("  Estratégia em uso: " + e.nome());
            }
            case ANALISAR -> analisar(a);
            case APLICAR_RECOMENDACAO -> {
                central(a);
                if (recomendado == null) {
                    throw new AnaliseIndisponivelException("Nenhuma recomendação: use ANALISAR antes");
                }
                central.trocarEstrategia(Estrategias.porNome(recomendado.estrategia()));
                console.exibir("  Estratégia em uso: " + recomendado.estrategia());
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
            passoComPausa();
        }
    }

    /** Em emergência o estado recusa a chamada sem notificar: avisa aqui para o cenário mostrar. */
    private void avisarSeRecusada(int andar) {
        if (elevador.getStatus() == StatusElevador.EMERGENCIA) {
            console.exibir("  Chamada ao andar " + andar + " recusada: elevador em emergência");
        }
    }

    /**
     * Diz no console o efeito dos botões abrir/fechar porta (item c). Quem decide são os estados
     * (Parado, EmMovimento, EmEmergencia); aqui só se descreve o resultado para quem assiste.
     */
    private void explicarBotaoDePorta(boolean abrir) {
        StatusElevador status = elevador.getStatus();
        if (status == StatusElevador.SUBINDO || status == StatusElevador.DESCENDO) {
            console.exibir("    ignorado: em movimento a porta fica fechada");
        } else if (status == StatusElevador.EMERGENCIA) {
            console.exibir("    ignorado: elevador em emergência");
        } else if (abrir) {
            console.exibir("    a porta continua aberta e a espera para partir recomeça");
        } else if (elevador.temPendencias()) {
            console.exibir("    o elevador vai partir no próximo passo");
        } else {
            console.exibir("    ignorado: parado e sem pedidos, a porta fica aberta");
        }
    }

    /** Executa um passo; se o elevador mudou de andar, espera antes do próximo. */
    private void passoComPausa() {
        int andarAntes = elevador.getAndarAtual();
        central.passo();
        if (elevador.getAndarAtual() != andarAntes) {
            esperar(SEGUNDOS_DE_PAUSA);
        }
    }

    private void esperar(int segundos) {
        try {
            Thread.sleep(segundos * 1000L);
        } catch (InterruptedException e) {
            // Alguém pediu para encerrar: marca a interrupção e segue sem esperar.
            Thread.currentThread().interrupt();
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
        List<Integer> andares = new ArrayList<>();
        for (String texto : a.argumentos().get(0).split("\\|")) {
            int andar = converterInteiro(texto.trim(), a);
            if (andar < 0 || andar > ultimoAndar) {
                throw new AndarInvalidoException(
                        "Andar inválido no alarme: " + andar + " (o prédio vai de 0 a " + ultimoAndar + ")");
            }
            mascara |= 1 << andar;
            andares.add(andar);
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
        if (painelCabine == null) {
            throw new UnsupportedOperationException("painel de cabine não montado (ConfiguradorDePaineis)");
        }
        return painelCabine;
    }

    /** As botoeiras vêm indexadas pelo andar (ver ConfiguradorDePaineis). */
    private BotoeiraPavimento botoeira(AcaoCenario a, int andar) {
        central(a);
        if (botoeiras.isEmpty()) {
            throw new UnsupportedOperationException("botoeiras não montadas (ConfiguradorDePaineis)");
        }
        if (andar < 0 || andar >= botoeiras.size()) {
            throw new BotaoInexistenteException("Não existe botoeira no andar " + andar);
        }
        return botoeiras.get(andar);
    }

    private static int inteiro(AcaoCenario a, int indice) {
        return converterInteiro(a.argumentos().get(indice), a);
    }

    private static int converterInteiro(String texto, AcaoCenario a) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new CenarioInvalidoException("número esperado: '" + texto + "'", a.linha());
        }
    }

    private static Direcao direcao(AcaoCenario a, int indice) {
        String texto = a.argumentos().get(indice);
        try {
            return Direcao.valueOf(texto.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new CenarioInvalidoException("direção inválida: '" + texto + "' (use SUBIR ou DESCER)", a.linha());
        }
    }
}
