package com.clase.ordenamiento;

public class ResultadoMedicion {

    private final String algoritmo;
    private final Criterio criterio;
    private final int tamanio;
    private final long nanos;

    public ResultadoMedicion(String algoritmo, Criterio criterio, int tamanio, long nanos) {
        this.algoritmo = algoritmo;
        this.criterio = criterio;
        this.tamanio = tamanio;
        this.nanos = nanos;
    }

    public String getAlgoritmo() { return algoritmo; }
    public Criterio getCriterio() { return criterio; }
    public int getTamanio() { return tamanio; }
    public long getNanos() { return nanos; }
    public double getMilisegundos() { return nanos / 1_000_000.0; }
}