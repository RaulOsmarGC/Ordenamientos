package com.clase.ordenamiento;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LectorCSV {

    public static Cancion[] leer(String ruta) {
        List<Cancion> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), StandardCharsets.UTF_8), 1 << 16)) {

            String encabezado = leerRegistro(br);
            if (encabezado == null) return new Cancion[0];
            if (encabezado.startsWith("\uFEFF")) encabezado = encabezado.substring(1); // BOM
            Map<String, Integer> idx = new HashMap<>();
            List<String> nombres = dividir(encabezado);
            for (int i = 0; i < nombres.size(); i++) idx.put(nombres.get(i).trim(), i);

            String registro;
            while ((registro = leerRegistro(br)) != null) {
                if (registro.isBlank()) continue;
                Cancion c = parsear(dividir(registro), idx);
                if (c != null) lista.add(c);
            }
        } catch (Exception e) {
            System.err.println("LectorCSV – error al leer '" + ruta + "': " + e.getMessage());
        }
        return lista.toArray(new Cancion[0]);
    }

    private static Cancion parsear(List<String> f, Map<String, Integer> idx) {
        try {
            String titulo = texto(f, idx, "song");
            if (titulo.isEmpty()) return null;
            String explicita = texto(f, idx, "spotify_track_explicit");
            Boolean expl = explicita.isEmpty() ? null : Boolean.valueOf(explicita.equalsIgnoreCase("true"));

            return new Cancion(
                    texto(f, idx, "song_id"), texto(f, idx, "performer"), titulo,
                    limpiarGenero(texto(f, idx, "spotify_genre")), texto(f, idx, "spotify_track_album"),
                    numero(f, idx, "spotify_track_duration_ms"), expl,
                    numero(f, idx, "danceability"), numero(f, idx, "energy"), numero(f, idx, "key"),
                    numero(f, idx, "loudness"), numero(f, idx, "mode"), numero(f, idx, "speechiness"),
                    numero(f, idx, "acousticness"), numero(f, idx, "instrumentalness"),
                    numero(f, idx, "liveness"), numero(f, idx, "valence"), numero(f, idx, "tempo"),
                    numero(f, idx, "time_signature"), numero(f, idx, "spotify_track_popularity"),
                    numero(f, idx, "peak_position"), numero(f, idx, "weeks_on_chart"),
                    fecha(texto(f, idx, "first_week")), fecha(texto(f, idx, "last_week")),
                    texto(f, idx, "chart_success_tier"), texto(f, idx, "hit_longevity_profile"),
                    texto(f, idx, "acoustic_mood_cluster"), texto(f, idx, "musical_era"),
                    numero(f, idx, "confidence_score"));
        } catch (Exception e) {
            return null;
        }
    }

    private static String leerRegistro(BufferedReader br) throws java.io.IOException {
        String linea = br.readLine();
        if (linea == null) return null;
        StringBuilder sb = new StringBuilder(linea);
        while (comillasImpares(sb) && (linea = br.readLine()) != null)
            sb.append('\n').append(linea);
        return sb.toString();
    }

    private static boolean comillasImpares(CharSequence s) {
        boolean impar = false;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == '"') impar = !impar;
        return impar;
    }

    private static List<String> dividir(String registro) {
        List<String> campos = new ArrayList<>(36);
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < registro.length(); i++) {
            char ch = registro.charAt(i);
            if (ch == '"') {
                if (enComillas && i + 1 < registro.length() && registro.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else enComillas = !enComillas;
            } else if (ch == ',' && !enComillas) {
                campos.add(actual.toString());
                actual.setLength(0);
            } else actual.append(ch);
        }
        campos.add(actual.toString());
        return campos;
    }

    private static String texto(List<String> f, Map<String, Integer> idx, String col) {
        Integer i = idx.get(col);
        return (i == null || i >= f.size()) ? "" : f.get(i).trim();
    }

    private static double numero(List<String> f, Map<String, Integer> idx, String col) {
        String s = texto(f, idx, col);
        if (s.isEmpty()) return Double.NaN;
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { return Double.NaN; }
    }

    private static LocalDate fecha(String s) {
        try { return LocalDate.parse(s); } catch (Exception e) { return null; }
    }

    private static String limpiarGenero(String s) {
        return s.replaceAll("[\\[\\]']", "").trim();
    }
}