package com.clase.ordenamiento;

import java.util.Arrays;
import java.util.Comparator;

public class AdministradorOrdenamiento {

    public static final String[] ALGORITMOS = {
            "Selección Directa", "Shell Sort", "QuickSort", "MergeSort",
            "Radix Sort", "Arrays.sort()", "Arrays.parallelSort()"
    };

    public Comparator<Cancion> comparadorPara(Criterio criterio) {
        return criterio.comparador();
    }

    public void ordenar(Cancion[] arr, String algoritmo, Criterio criterio) {
        Comparator<Cancion> cmp = comparadorPara(criterio);
        switch (algoritmo) {
            case "Selección Directa":
                seleccionDirecta(arr, cmp);
                break;
            case "Shell Sort":
                shellSort(arr, cmp);
                break;
            case "QuickSort":
                quickSort(arr, cmp, 0, arr.length - 1);
                break;
            case "MergeSort":
                mergeSort(arr, cmp, new Cancion[arr.length], 0, arr.length - 1);
                break;
            case "Radix Sort":
                radixSort(arr, criterio);
                break;
            case "Arrays.sort()":
                Arrays.sort(arr, cmp);
                break;
            case "Arrays.parallelSort()":
                Arrays.parallelSort(arr, cmp);
                break;
            default:
                throw new IllegalArgumentException("Algoritmo desconocido: " + algoritmo);
        }
    }

    public long medirTiempo(Cancion[] arreglo, String algoritmo, Criterio criterio) {
        Cancion[] copia = Arrays.copyOf(arreglo, arreglo.length);

        long inicio = System.nanoTime();
        ordenar(copia, algoritmo, criterio);
        return System.nanoTime() - inicio;
    }

    public long medirPromedio(Cancion[] arreglo, String algoritmo, Criterio criterio, int repeticiones) {
        long total = 0;
        for (int i = 0; i < repeticiones; i++)
            total += medirTiempo(arreglo, algoritmo, criterio);
        return total / repeticiones;
    }

    public void calentar(Cancion[] muestra) {
        for (String alg : ALGORITMOS)
            for (Criterio c : Criterio.values())
                medirTiempo(muestra, alg, c);
    }

    public boolean estaOrdenado(Cancion[] arr, Criterio criterio) {
        Comparator<Cancion> cmp = comparadorPara(criterio);
        for (int i = 1; i < arr.length; i++)
            if (cmp.compare(arr[i - 1], arr[i]) > 0) return false;
        return true;
    }

    private void seleccionDirecta(Cancion[] arr, Comparator<Cancion> cmp) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++)
                if (cmp.compare(arr[j], arr[minIdx]) < 0) minIdx = j;
            swap(arr, i, minIdx);
        }
    }

    private void shellSort(Cancion[] arr, Comparator<Cancion> cmp) {
        int n = arr.length;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                Cancion temp = arr[i];
                int j = i;
                for (; j >= gap && cmp.compare(arr[j - gap], temp) > 0; j -= gap)
                    arr[j] = arr[j - gap];
                arr[j] = temp;
            }
        }
    }

    private void quickSort(Cancion[] arr, Comparator<Cancion> cmp, int low, int high) {
        while (low < high) {
            Cancion pivote = medianaDeTres(arr, cmp, low, low + (high - low) / 2, high);
            int lt = low, gt = high, i = low;
            while (i <= gt) {
                int c = cmp.compare(arr[i], pivote);
                if (c < 0) swap(arr, lt++, i++);
                else if (c > 0) swap(arr, i, gt--);
                else i++;
            }
            if (lt - low < high - gt) {
                quickSort(arr, cmp, low, lt - 1);
                low = gt + 1;
            } else {
                quickSort(arr, cmp, gt + 1, high);
                high = lt - 1;
            }
        }
    }

    private Cancion medianaDeTres(Cancion[] arr, Comparator<Cancion> cmp, int l, int m, int h) {
        Cancion a = arr[l], b = arr[m], c = arr[h];
        if (cmp.compare(a, b) < 0) {
            if (cmp.compare(b, c) < 0) return b;
            return cmp.compare(a, c) < 0 ? c : a;
        } else {
            if (cmp.compare(a, c) < 0) return a;
            return cmp.compare(b, c) < 0 ? c : b;
        }
    }

    private void mergeSort(Cancion[] arr, Comparator<Cancion> cmp, Cancion[] aux, int l, int r) {
        if (l < r) {
            int m = l + (r - l) / 2;
            mergeSort(arr, cmp, aux, l, m);
            mergeSort(arr, cmp, aux, m + 1, r);
            merge(arr, cmp, aux, l, m, r);
        }
    }

    private void merge(Cancion[] arr, Comparator<Cancion> cmp, Cancion[] aux, int l, int m, int r) {
        System.arraycopy(arr, l, aux, l, r - l + 1);
        int i = l, j = m + 1, k = l;
        while (i <= m && j <= r)
            arr[k++] = (cmp.compare(aux[i], aux[j]) <= 0) ? aux[i++] : aux[j++];
        while (i <= m) arr[k++] = aux[i++];
        while (j <= r) arr[k++] = aux[j++];
    }

    private void radixSort(Cancion[] arr, Criterio criterio) {
        if (!criterio.esNumerico()) {
            shellSort(arr, comparadorPara(criterio));
            return;
        }
        int n = arr.length;
        if (n < 2) return;

        long[] claves = new long[n];
        long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            claves[i] = criterio.clave(arr[i]);
            min = Math.min(min, claves[i]);
            max = Math.max(max, claves[i]);
        }
        for (int i = 0; i < n; i++) claves[i] -= min;
        long rango = max - min;

        Cancion[] salida = new Cancion[n];
        long[] clavesSalida = new long[n];
        for (int shift = 0; shift < 64 && (rango >>> shift) > 0; shift += 8) {
            int[] cuenta = new int[257];
            for (int i = 0; i < n; i++) cuenta[(int) ((claves[i] >>> shift) & 0xFF) + 1]++;
            for (int d = 0; d < 256; d++) cuenta[d + 1] += cuenta[d];
            for (int i = 0; i < n; i++) {
                int pos = cuenta[(int) ((claves[i] >>> shift) & 0xFF)]++;
                salida[pos] = arr[i];
                clavesSalida[pos] = claves[i];
            }
            System.arraycopy(salida, 0, arr, 0, n);
            System.arraycopy(clavesSalida, 0, claves, 0, n);
        }
    }

    private void swap(Cancion[] arr, int i, int j) {
        Cancion tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
    }
}