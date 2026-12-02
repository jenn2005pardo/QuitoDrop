package com.quitodrop.structures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Cola de Prioridad implementada mediante un Montículo Binario Máximo (Binary Max-Heap).
 * Complejidad: inserción O(log n), extracción del máximo O(log n), consulta de cima O(1).
 */
public class ColaPrioridadMaxHeap<T> {

    private final List<T> monticulo;
    private final Comparator<T> comparador;

    public ColaPrioridadMaxHeap(Comparator<T> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("El comparador no puede ser nulo.");
        }
        this.monticulo = new ArrayList<>();
        this.comparador = comparador;
    }

    public void insertar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se permiten elementos nulos en el Max-Heap.");
        }
        monticulo.add(elemento);
        flotar(monticulo.size() - 1);
    }

    public T verMaximo() {
        if (monticulo.isEmpty()) {
            return null;
        }
        return monticulo.get(0);
    }

    public T extraerMaximo() {
        if (monticulo.isEmpty()) {
            return null;
        }
        T maximo = monticulo.get(0);
        int ultimoIndice = monticulo.size() - 1;
        T ultimo = monticulo.remove(ultimoIndice);
        if (!monticulo.isEmpty()) {
            monticulo.set(0, ultimo);
            hundir(0);
        }
        return maximo;
    }

    public boolean eliminar(T elemento) {
        int indice = monticulo.indexOf(elemento);
        if (indice < 0) {
            return false;
        }
        int ultimoIndice = monticulo.size() - 1;
        if (indice == ultimoIndice) {
            monticulo.remove(ultimoIndice);
            return true;
        }
        T reemplazo = monticulo.remove(ultimoIndice);
        monticulo.set(indice, reemplazo);
        flotar(indice);
        hundir(indice);
        return true;
    }

    public boolean contiene(T elemento) {
        return monticulo.contains(elemento);
    }

    /**
     * Calcula la posición estimada (base 1) si se extrajeran elementos en orden de prioridad.
     * Retorna -1 si el elemento no está en la cola.
     */
    public int posicionEstimada(T elemento) {
        if (!monticulo.contains(elemento)) {
            return -1;
        }
        List<T> ordenados = aListaOrdenada();
        for (int i = 0; i < ordenados.size(); i++) {
            if (ordenados.get(i).equals(elemento)) {
                return i + 1;
            }
        }
        return -1;
    }

    public List<T> aListaOrdenada() {
        List<T> copia = new ArrayList<>(monticulo);
        OrdenamientoUtil.mergeSort(copia, comparador.reversed());
        return copia;
    }

    public int tamanio() {
        return monticulo.size();
    }

    public boolean estaVacia() {
        return monticulo.isEmpty();
    }

    public void limpiar() {
        monticulo.clear();
    }

    private void flotar(int indice) {
        while (indice > 0) {
            int padre = (indice - 1) / 2;
            if (comparador.compare(monticulo.get(indice), monticulo.get(padre)) > 0) {
                intercambiar(indice, padre);
                indice = padre;
            } else {
                break;
            }
        }
    }

    private void hundir(int indice) {
        int n = monticulo.size();
        while (true) {
            int izquierdo = 2 * indice + 1;
            int derecho = 2 * indice + 2;
            int mayor = indice;

            if (izquierdo < n && comparador.compare(monticulo.get(izquierdo), monticulo.get(mayor)) > 0) {
                mayor = izquierdo;
            }
            if (derecho < n && comparador.compare(monticulo.get(derecho), monticulo.get(mayor)) > 0) {
                mayor = derecho;
            }
            if (mayor == indice) {
                break;
            }
            intercambiar(indice, mayor);
            indice = mayor;
        }
    }

    private void intercambiar(int i, int j) {
        T tmp = monticulo.get(i);
        monticulo.set(i, monticulo.get(j));
        monticulo.set(j, tmp);
    }
}
