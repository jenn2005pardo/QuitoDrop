package com.quitodrop.structures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Algoritmos de ordenamiento y búsqueda implementados desde cero:
 * MergeSort estable O(n log n), QuickSort O(n log n) promedio y Búsqueda Binaria O(log n).
 */
public final class OrdenamientoUtil {

    private OrdenamientoUtil() {
    }

    /**
     * Ordenamiento estable MergeSort O(n log n), ideal para ordenar el catálogo multicriterio.
     */
    public static <T> void mergeSort(List<T> lista, Comparator<T> comparador) {
        if (lista == null || lista.size() <= 1) {
            return;
        }
        List<T> auxiliar = new ArrayList<>(lista);
        mergeSortRec(lista, auxiliar, 0, lista.size() - 1, comparador);
    }

    private static <T> void mergeSortRec(List<T> lista, List<T> aux, int izquierda, int derecha, Comparator<T> cmp) {
        if (izquierda >= derecha) {
            return;
        }
        int medio = izquierda + (derecha - izquierda) / 2;
        mergeSortRec(lista, aux, izquierda, medio, cmp);
        mergeSortRec(lista, aux, medio + 1, derecha, cmp);
        mezclar(lista, aux, izquierda, medio, derecha, cmp);
    }

    private static <T> void mezclar(List<T> lista, List<T> aux, int izquierda, int medio, int derecha, Comparator<T> cmp) {
        for (int k = izquierda; k <= derecha; k++) {
            aux.set(k, lista.get(k));
        }
        int i = izquierda;
        int j = medio + 1;
        for (int k = izquierda; k <= derecha; k++) {
            if (i > medio) {
                lista.set(k, aux.get(j++));
            } else if (j > derecha) {
                lista.set(k, aux.get(i++));
            } else if (cmp.compare(aux.get(i), aux.get(j)) <= 0) {
                lista.set(k, aux.get(i++));
            } else {
                lista.set(k, aux.get(j++));
            }
        }
    }

    /**
     * Ordenamiento QuickSort in-place O(n log n) promedio.
     */
    public static <T> void quickSort(List<T> lista, Comparator<T> comparador) {
        if (lista == null || lista.size() <= 1) {
            return;
        }
        quickSortRec(lista, 0, lista.size() - 1, comparador);
    }

    private static <T> void quickSortRec(List<T> lista, int bajo, int alto, Comparator<T> cmp) {
        if (bajo >= alto) {
            return;
        }
        int indicePivote = particionar(lista, bajo, alto, cmp);
        quickSortRec(lista, bajo, indicePivote - 1, cmp);
        quickSortRec(lista, indicePivote + 1, alto, cmp);
    }

    private static <T> int particionar(List<T> lista, int bajo, int alto, Comparator<T> cmp) {
        int medio = bajo + (alto - bajo) / 2;
        intercambiar(lista, medio, alto);
        T pivote = lista.get(alto);
        int i = bajo - 1;
        for (int j = bajo; j < alto; j++) {
            if (cmp.compare(lista.get(j), pivote) <= 0) {
                i++;
                intercambiar(lista, i, j);
            }
        }
        intercambiar(lista, i + 1, alto);
        return i + 1;
    }

    private static <T> void intercambiar(List<T> lista, int i, int j) {
        T tmp = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, tmp);
    }

    /**
     * Búsqueda binaria de rango numérico [min, max] sobre una lista previamente ordenada por clave.
     * Complejidad: O(log n + k) donde k es la cantidad de resultados encontrados.
     */
    public static <T> List<T> busquedaBinariaRango(
            List<T> listaOrdenada,
            double min,
            double max,
            Function<T, Double> extractorClave) {
        List<T> resultado = new ArrayList<>();
        if (listaOrdenada == null || listaOrdenada.isEmpty() || min > max) {
            return resultado;
        }
        int inicio = limiteInferior(listaOrdenada, min, extractorClave);
        for (int i = inicio; i < listaOrdenada.size(); i++) {
            double valor = extractorClave.apply(listaOrdenada.get(i));
            if (valor > max) {
                break;
            }
            if (valor >= min) {
                resultado.add(listaOrdenada.get(i));
            }
        }
        return resultado;
    }

    private static <T> int limiteInferior(List<T> lista, double objetivo, Function<T, Double> extractor) {
        int bajo = 0;
        int alto = lista.size();
        while (bajo < alto) {
            int medio = bajo + (alto - bajo) / 2;
            if (extractor.apply(lista.get(medio)) < objetivo) {
                bajo = medio + 1;
            } else {
                alto = medio;
            }
        }
        return bajo;
    }
}
