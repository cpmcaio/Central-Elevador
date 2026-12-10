package infra.csv;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Utilitária de leitura de CSV (E1). UTF-8, separador ";", campos sem espaços nas pontas.
 * Ignora linhas vazias e linhas que começam com "#". Não é um padrão.
 */
public final class LeitorCSV {

    private static final String SEPARADOR = ";";
    private static final String BOM = "﻿";

    private LeitorCSV() {
    }

    /** @throws UncheckedIOException se o arquivo não puder ser lido */
    public static <T> List<T> ler(Path arquivo, ConversorDeLinha<T> conversor) {
        Objects.requireNonNull(conversor, "conversor");
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler " + arquivo, e);
        }
        List<T> resultado = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            String texto = linhas.get(i).replace(BOM, "").trim();
            if (texto.isEmpty() || texto.startsWith("#")) {
                continue;
            }
            String[] campos = texto.split(SEPARADOR);
            for (int c = 0; c < campos.length; c++) {
                campos[c] = campos[c].trim();
            }
            resultado.add(conversor.converter(campos, i + 1));
        }
        return resultado;
    }
}
