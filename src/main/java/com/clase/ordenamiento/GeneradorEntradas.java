package com.clase.ordenamiento;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GeneradorEntradas {

    private final Cancion[] base;

    public GeneradorEntradas(Cancion[] dataset) {
        List<Cancion> lista = Arrays.asList(Arrays.copyOf(dataset, dataset.length));
        Collections.shuffle(lista, new Random(42));
        this.base = lista.toArray(new Cancion[0]);
    }

    public Cancion[] crear(int n) {
        Cancion[] salida = new Cancion[n];
        for (int i = 0; i < n; i++) salida[i] = base[i % base.length];
        return salida;
    }
}