package com.clase.ordenamiento;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Videojuego implements Comparable<Videojuego> {

    private final int id;
    private final String titulo;
    private final String fechaString;
    private final LocalDate fechaReal;
    private final double rating;
    private final int timesListed;
    private final int numberOfReviews;
    private final String genero;

    public Videojuego(int id, String titulo, String fechaString, double rating, int timesListed, int numberOfReviews, String genero) {
        this.id = id;
        this.titulo = titulo;
        this.fechaString = fechaString;
        this.rating = rating;
        this.timesListed = timesListed;
        this.numberOfReviews = numberOfReviews;
        this.genero = genero;
        this.fechaReal = parsearFecha(fechaString);
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getFechaLanzamiento(){ return fechaString; }
    public LocalDate getFechaReal() { return fechaReal; }
    public double getRating() { return rating; }
    public int getTimesListed() { return timesListed; }
    public int getNumberOfReviews() { return numberOfReviews; }
    public String getGenero() { return genero; }

    @Override
    public int compareTo(Videojuego otro) {
        return this.fechaReal.compareTo(otro.fechaReal);
    }

    private static LocalDate parsearFecha(String fechaStr) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
            return LocalDate.parse(fechaStr.trim(), fmt);
        } catch (Exception e) {
            return LocalDate.of(1900, 1, 1);
        }
    }
}