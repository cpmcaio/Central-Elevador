package app;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import domain.elevador.ParametrosElevador;
import domain.escalonamento.Estrategias;
import domain.excecao.CenarioInvalidoException;
import domain.excecao.ConfiguracaoInvalidaException;
import domain.excecao.ElevadorException;
import infra.csv.AcaoCenario;
import infra.csv.Configuracao;
import infra.csv.LeitorCSV;
import infra.csv.TipoAcao;
import ui.console.Console;

/**
 * Ponto de entrada. Lê config.csv e cenarios/*.csv (ordem alfabética) e entrega ao Simulador.
 * Único lugar do código que conhece System.out.
 */
public final class Main {

    private static final Path ARQUIVO_CONFIG = Path.of("config.csv");
    private static final Path PASTA_CENARIOS = Path.of("cenarios");
    private static final Set<String> CHAVES = Set.of(
            "ultimoAndar", "passosPortaAberta", "andarRetorno", "andarAlternativo", "estrategia");

    private Main() {
    }

    public static void main(String[] args) {
        // Sempre UTF-8, em qualquer JDK (17+) e qualquer terminal ou IDE: acentos, ✗, ↑ e ↓ saem certos.
        Console console = new Console(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Path arquivoAtual = ARQUIVO_CONFIG;
        Configuracao config;
        List<AcaoCenario> acoes = new ArrayList<>();
        try {
            config = lerConfiguracao(ARQUIVO_CONFIG);
            for (Path arquivo : listarCenarios()) {
                arquivoAtual = arquivo;
                acoes.addAll(LeitorCSV.ler(arquivo, Main::converterAcao));
            }
        } catch (ElevadorException | UncheckedIOException e) {
            console.exibir("Erro em " + arquivoAtual + ": " + e.getMessage());
            System.exit(1);
            return;
        }
        new Simulador(config, console).executar(acoes);
    }

    // ------------------------------ config.csv ------------------------------

    private record Entrada(String chave, String valor, int linha) {
    }

    private static Configuracao lerConfiguracao(Path arquivo) {
        Map<String, Entrada> entradas = new HashMap<>();
        for (Entrada e : LeitorCSV.ler(arquivo, Main::converterEntrada)) {
            if (!CHAVES.contains(e.chave())) {
                throw new ConfiguracaoInvalidaException("chave desconhecida: " + e.chave(), e.linha());
            }
            if (entradas.putIfAbsent(e.chave(), e) != null) {
                throw new ConfiguracaoInvalidaException("chave repetida: " + e.chave(), e.linha());
            }
        }
        ParametrosElevador parametros = new ParametrosElevador(
                inteiro(entradas, "ultimoAndar"),
                inteiro(entradas, "passosPortaAberta"),
                inteiro(entradas, "andarRetorno"),
                inteiro(entradas, "andarAlternativo"));
        Entrada estrategia = exigir(entradas, "estrategia");
        try {
            Estrategias.porNome(estrategia.valor());
        } catch (ConfiguracaoInvalidaException e) {
            throw new ConfiguracaoInvalidaException(e.getMessage(), estrategia.linha());
        }
        return new Configuracao(parametros, estrategia.valor());
    }

    private static Entrada converterEntrada(String[] campos, int linha) {
        if (campos.length != 2) {
            throw new ConfiguracaoInvalidaException("esperado chave;valor", linha);
        }
        return new Entrada(campos[0], campos[1], linha);
    }

    private static Entrada exigir(Map<String, Entrada> entradas, String chave) {
        Entrada e = entradas.get(chave);
        if (e == null) {
            throw new ConfiguracaoInvalidaException("chave obrigatória ausente: " + chave);
        }
        return e;
    }

    private static int inteiro(Map<String, Entrada> entradas, String chave) {
        Entrada e = exigir(entradas, chave);
        try {
            return Integer.parseInt(e.valor());
        } catch (NumberFormatException ex) {
            throw new ConfiguracaoInvalidaException(chave + " deve ser inteiro: " + e.valor(), e.linha());
        }
    }

    // ------------------------------ cenarios/*.csv ------------------------------

    private static List<Path> listarCenarios() {
        try (Stream<Path> arquivos = Files.list(PASTA_CENARIOS)) {
            return arquivos
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível listar " + PASTA_CENARIOS, e);
        }
    }

    private static AcaoCenario converterAcao(String[] campos, int linha) {
        TipoAcao tipo;
        try {
            tipo = TipoAcao.valueOf(campos[0].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new CenarioInvalidoException("ação desconhecida: " + campos[0], linha);
        }
        return new AcaoCenario(tipo, Arrays.asList(campos).subList(1, campos.length), linha);
    }
}
