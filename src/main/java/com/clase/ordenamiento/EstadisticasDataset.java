package com.clase.ordenamiento;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

public final class EstadisticasDataset {

    private EstadisticasDataset() { }

    public static Map<String, Integer> cancionesPorAnio(Cancion[] datos) {
        Map<String, Integer> m = new TreeMap<>();
        for (Cancion c : datos)
            if (c.getPrimeraSemana() != null)
                m.merge(String.valueOf(c.getPrimeraSemana().getYear()), 1, Integer::sum);
        return m;
    }

    public static Map<String, Integer> histogramaPopularidad(Cancion[] datos) {
        int[] bins = new int[10];
        for (Cancion c : datos) {
            double p = c.getPopularidad();
            if (!Double.isNaN(p)) bins[Math.max(0, Math.min((int) (p / 10), 9))]++;
        }
        Map<String, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < bins.length; i++)
            m.put(i * 10 + "-" + (i == 9 ? 100 : i * 10 + 9), bins[i]);
        return m;
    }

    public static Map<String, Integer> topGeneros(Cancion[] datos, int k) {
        Map<String, Integer> conteo = new HashMap<>();
        for (Cancion c : datos)
            for (String g : c.getGenero().split(","))
                if (!g.isBlank()) conteo.merge(g.trim(), 1, Integer::sum);
        return topK(conteo, k);
    }

    public static Map<String, Integer> conteoPor(Cancion[] datos, Function<Cancion, String> categoria) {
        Map<String, Integer> conteo = new HashMap<>();
        for (Cancion c : datos) {
            String k = categoria.apply(c);
            if (k != null && !k.isBlank()) conteo.merge(k.replace('_', ' '), 1, Integer::sum);
        }
        return topK(conteo, Integer.MAX_VALUE);
    }

    public static Map<String, Double> promediosAudio(Cancion[] datos) {
        String[] nombres = {"Danceability", "Energy", "Valence", "Acousticness", "Speechiness", "Liveness", "Instrumentalness"};
        double[] suma = new double[nombres.length];
        int[] n = new int[nombres.length];
        for (Cancion c : datos) {
            double[] v = {c.getDanceability(), c.getEnergy(), c.getValence(), c.getAcousticness(),
                    c.getSpeechiness(), c.getLiveness(), c.getInstrumentalness()};
            for (int i = 0; i < v.length; i++)
                if (!Double.isNaN(v[i])) { suma[i] += v[i]; n[i]++; }
        }
        Map<String, Double> m = new LinkedHashMap<>();
        for (int i = 0; i < nombres.length; i++) m.put(nombres[i], n[i] == 0 ? 0.0 : suma[i] / n[i]);
        return m;
    }

    private static Map<String, Integer> topK(Map<String, Integer> conteo, int k) {
        List<Map.Entry<String, Integer>> lista = new ArrayList<>(conteo.entrySet());
        lista.sort((a, b) -> b.getValue() - a.getValue());
        Map<String, Integer> top = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(k, lista.size()); i++)
            top.put(lista.get(i).getKey(), lista.get(i).getValue());
        return top;
    }

    public static String resumen(Cancion[] datos) {
        double suma = 0;
        int conPop = 0, min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        Set<String> interpretes = new HashSet<>();
        for (Cancion c : datos) {
            interpretes.add(c.getInterprete());
            if (!Double.isNaN(c.getPopularidad())) { suma += c.getPopularidad(); conPop++; }
            if (c.getPrimeraSemana() != null) {
                int a = c.getPrimeraSemana().getYear();
                min = Math.min(min, a);
                max = Math.max(max, a);
            }
        }
        String anios = (min == Integer.MAX_VALUE) ? "N/D" : min + " – " + max;
        return String.format("%,d canciones · %,d intérpretes%nPopularidad Spotify promedio: %.1f%nDebut en el Hot 100: %s",
                datos.length, interpretes.size(), conPop == 0 ? 0.0 : suma / conPop, anios);
    }
}