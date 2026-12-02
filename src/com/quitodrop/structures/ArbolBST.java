package com.quitodrop.structures;

import java.util.ArrayList;
import java.util.List;

/**
 * Árbol Binario de Búsqueda (BST) genérico con soporte para búsquedas por rango [min, max].
 * Permite indexar campañas por precio, descuento o tiempo de expiración para consultas rápidas.
 */
public class ArbolBST<K extends Comparable<K>, V> {

    private static class NodoBST<K, V> {
        final K clave;
        final List<V> valores;
        NodoBST<K, V> izquierdo;
        NodoBST<K, V> derecho;

        NodoBST(K clave, V valorInicial) {
            this.clave = clave;
            this.valores = new ArrayList<>();
            this.valores.add(valorInicial);
        }
    }

    private NodoBST<K, V> raiz;
    private int totalElementos;

    public void insertar(K clave, V valor) {
        if (clave == null || valor == null) {
            throw new IllegalArgumentException("Clave y valor no pueden ser nulos.");
        }
        raiz = insertarRec(raiz, clave, valor);
        totalElementos++;
    }

    private NodoBST<K, V> insertarRec(NodoBST<K, V> actual, K clave, V valor) {
        if (actual == null) {
            return new NodoBST<>(clave, valor);
        }
        int cmp = clave.compareTo(actual.clave);
        if (cmp < 0) {
            actual.izquierdo = insertarRec(actual.izquierdo, clave, valor);
        } else if (cmp > 0) {
            actual.derecho = insertarRec(actual.derecho, clave, valor);
        } else {
            if (!actual.valores.contains(valor)) {
                actual.valores.add(valor);
            } else {
                totalElementos--;
            }
        }
        return actual;
    }

    public List<V> buscarExacto(K clave) {
        NodoBST<K, V> actual = raiz;
        while (actual != null) {
            int cmp = clave.compareTo(actual.clave);
            if (cmp < 0) {
                actual = actual.izquierdo;
            } else if (cmp > 0) {
                actual = actual.derecho;
            } else {
                return new ArrayList<>(actual.valores);
            }
        }
        return new ArrayList<>();
    }

    /**
     * Consulta de rango [min, max] podando subárboles fuera de los límites.
     */
    public List<V> buscarEnRango(K min, K max) {
        List<V> resultado = new ArrayList<>();
        if (min == null || max == null || min.compareTo(max) > 0) {
            return resultado;
        }
        buscarEnRangoRec(raiz, min, max, resultado);
        return resultado;
    }

    private void buscarEnRangoRec(NodoBST<K, V> nodo, K min, K max, List<V> resultado) {
        if (nodo == null) {
            return;
        }
        int cmpMin = nodo.clave.compareTo(min);
        int cmpMax = nodo.clave.compareTo(max);

        if (cmpMin > 0) {
            buscarEnRangoRec(nodo.izquierdo, min, max, resultado);
        }
        if (cmpMin >= 0 && cmpMax <= 0) {
            resultado.addAll(nodo.valores);
        }
        if (cmpMax < 0) {
            buscarEnRangoRec(nodo.derecho, min, max, resultado);
        }
    }

    public List<V> recorridoInOrden() {
        List<V> resultado = new ArrayList<>(totalElementos);
        inOrdenRec(raiz, resultado);
        return resultado;
    }

    private void inOrdenRec(NodoBST<K, V> nodo, List<V> resultado) {
        if (nodo == null) {
            return;
        }
        inOrdenRec(nodo.izquierdo, resultado);
        resultado.addAll(nodo.valores);
        inOrdenRec(nodo.derecho, resultado);
    }

    public void limpiar() {
        raiz = null;
        totalElementos = 0;
    }

    public int tamanio() {
        return totalElementos;
    }
}
