package com.clase.ordenamiento;

import java.time.LocalDate;

public class Cancion {

    public static final long FALTANTE = Long.MAX_VALUE / 4;
    private static final double ESCALA = 1_000_000_000.0;

    private final String songId, interprete, titulo, genero, album;
    private final double duracionMs;
    private final Boolean explicita;
    private final double danceability, energy, tonalidad, loudness, modo, speechiness, acousticness,
            instrumentalness, liveness, valence, tempo, compas, popularidad;
    private final double posicionMaxima, semanasEnLista;
    private final LocalDate primeraSemana, ultimaSemana;
    private final String nivelExito, perfilLongevidad, clusterAnimo, epoca;
    private final double confianza;

    public Cancion(String songId, String interprete, String titulo, String genero, String album,
                   double duracionMs, Boolean explicita,
                   double danceability, double energy, double tonalidad, double loudness, double modo,
                   double speechiness, double acousticness, double instrumentalness, double liveness,
                   double valence, double tempo, double compas, double popularidad,
                   double posicionMaxima, double semanasEnLista,
                   LocalDate primeraSemana, LocalDate ultimaSemana,
                   String nivelExito, String perfilLongevidad, String clusterAnimo, String epoca,
                   double confianza) {
        this.songId = songId; this.interprete = interprete; this.titulo = titulo;
        this.genero = genero; this.album = album; this.duracionMs = duracionMs; this.explicita = explicita;
        this.danceability = danceability; this.energy = energy; this.tonalidad = tonalidad;
        this.loudness = loudness; this.modo = modo; this.speechiness = speechiness;
        this.acousticness = acousticness; this.instrumentalness = instrumentalness;
        this.liveness = liveness; this.valence = valence; this.tempo = tempo; this.compas = compas;
        this.popularidad = popularidad; this.posicionMaxima = posicionMaxima;
        this.semanasEnLista = semanasEnLista; this.primeraSemana = primeraSemana;
        this.ultimaSemana = ultimaSemana; this.nivelExito = nivelExito;
        this.perfilLongevidad = perfilLongevidad; this.clusterAnimo = clusterAnimo;
        this.epoca = epoca; this.confianza = confianza;
    }

    public String getSongId() { return songId; }
    public String getInterprete() { return interprete; }
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public String getAlbum() { return album; }
    public double getDuracionMs() { return duracionMs; }
    public Boolean getExplicita() { return explicita; }
    public double getDanceability() { return danceability; }
    public double getEnergy() { return energy; }
    public double getTonalidad() { return tonalidad; }
    public double getLoudness() { return loudness; }
    public double getModo() { return modo; }
    public double getSpeechiness() { return speechiness; }
    public double getAcousticness() { return acousticness; }
    public double getInstrumentalness() { return instrumentalness; }
    public double getLiveness() { return liveness; }
    public double getValence() { return valence; }
    public double getTempo() { return tempo; }
    public double getCompas() { return compas; }
    public double getPopularidad() { return popularidad; }
    public double getPosicionMaxima() { return posicionMaxima; }
    public double getSemanasEnLista() { return semanasEnLista; }
    public LocalDate getPrimeraSemana() { return primeraSemana; }
    public LocalDate getUltimaSemana() { return ultimaSemana; }
    public String getNivelExito() { return nivelExito; }
    public String getPerfilLongevidad() { return perfilLongevidad; }
    public String getClusterAnimo() { return clusterAnimo; }
    public String getEpoca() { return epoca; }
    public double getConfianza() { return confianza; }

    public static long escalar(double d) {
        return Double.isNaN(d) ? FALTANTE : Math.round(d * ESCALA);
    }

    public static long dia(LocalDate f) { return f == null ? FALTANTE : f.toEpochDay(); }

    public static long booleano(Boolean b) { return b == null ? FALTANTE : (b ? 1 : 0); }

    public static String formato(double d) {
        if (Double.isNaN(d)) return "";
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    public static String formato(LocalDate f) { return f == null ? "" : f.toString(); }

    public static String formato(Boolean b) { return b == null ? "" : (b ? "Sí" : "No"); }
}