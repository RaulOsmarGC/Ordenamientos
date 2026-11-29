package com.clase.ordenamiento;

import java.util.Comparator;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToLongFunction;

public enum Criterio {

    SONG_ID("song_id", Cancion::getSongId),
    INTERPRETE("Intérprete", Cancion::getInterprete),
    TITULO("Canción", Cancion::getTitulo),
    GENERO("Género Spotify", Cancion::getGenero),
    ALBUM("Álbum", Cancion::getAlbum),

    DURACION("Duración (ms)", num(Cancion::getDuracionMs), txt(Cancion::getDuracionMs)),
    EXPLICITA("Explícita", c -> Cancion.booleano(c.getExplicita()), c -> Cancion.formato(c.getExplicita())),
    DANCEABILITY("Danceability", num(Cancion::getDanceability), txt(Cancion::getDanceability)),
    ENERGY("Energy", num(Cancion::getEnergy), txt(Cancion::getEnergy)),
    TONALIDAD("Key", num(Cancion::getTonalidad), txt(Cancion::getTonalidad)),
    LOUDNESS("Loudness (dB)", num(Cancion::getLoudness), txt(Cancion::getLoudness)),
    MODO("Mode", num(Cancion::getModo), txt(Cancion::getModo)),
    SPEECHINESS("Speechiness", num(Cancion::getSpeechiness), txt(Cancion::getSpeechiness)),
    ACOUSTICNESS("Acousticness", num(Cancion::getAcousticness), txt(Cancion::getAcousticness)),
    INSTRUMENTALNESS("Instrumentalness", num(Cancion::getInstrumentalness), txt(Cancion::getInstrumentalness)),
    LIVENESS("Liveness", num(Cancion::getLiveness), txt(Cancion::getLiveness)),
    VALENCE("Valence", num(Cancion::getValence), txt(Cancion::getValence)),
    TEMPO("Tempo (BPM)", num(Cancion::getTempo), txt(Cancion::getTempo)),
    COMPAS("Time signature", num(Cancion::getCompas), txt(Cancion::getCompas)),
    POPULARIDAD("Popularidad Spotify", num(Cancion::getPopularidad), txt(Cancion::getPopularidad)),
    POSICION_MAXIMA("Posición máxima", num(Cancion::getPosicionMaxima), txt(Cancion::getPosicionMaxima)),
    SEMANAS("Semanas en lista", num(Cancion::getSemanasEnLista), txt(Cancion::getSemanasEnLista)),
    // ---- Fechas
    PRIMERA_SEMANA("Primera semana", c -> Cancion.dia(c.getPrimeraSemana()), c -> Cancion.formato(c.getPrimeraSemana())),
    ULTIMA_SEMANA("Última semana", c -> Cancion.dia(c.getUltimaSemana()), c -> Cancion.formato(c.getUltimaSemana())),
    // ---- Categorías (texto)
    NIVEL_EXITO("Nivel de éxito", Cancion::getNivelExito),
    LONGEVIDAD("Perfil de longevidad", Cancion::getPerfilLongevidad),
    ANIMO("Clúster de ánimo", Cancion::getClusterAnimo),
    EPOCA("Época musical", Cancion::getEpoca),
    CONFIANZA("Confianza", num(Cancion::getConfianza), txt(Cancion::getConfianza));

    private final String nombre;
    private final ToLongFunction<Cancion> clave;
    private final Function<Cancion, String> texto;
    private final Comparator<Cancion> comparador;

    Criterio(String nombre, ToLongFunction<Cancion> clave, Function<Cancion, String> texto) {
        this.nombre = nombre;
        this.clave = clave;
        this.texto = texto;
        this.comparador = Comparator.comparingLong(clave);
    }

    Criterio(String nombre, Function<Cancion, String> texto) {
        this.nombre = nombre;
        this.clave = null;
        this.texto = texto;
        this.comparador = Comparator.comparing(texto, String.CASE_INSENSITIVE_ORDER);
    }

    private static ToLongFunction<Cancion> num(ToDoubleFunction<Cancion> f) {
        return c -> Cancion.escalar(f.applyAsDouble(c));
    }

    private static Function<Cancion, String> txt(ToDoubleFunction<Cancion> f) {
        return c -> Cancion.formato(f.applyAsDouble(c));
    }

    public Comparator<Cancion> comparador() { return comparador; }
    public boolean esNumerico() { return clave != null; }
    public long clave(Cancion c) { return clave.applyAsLong(c); }
    public String valorComoTexto(Cancion c) { return texto.apply(c); }

    @Override
    public String toString() { return nombre; }
}