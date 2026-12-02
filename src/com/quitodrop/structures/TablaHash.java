package com.quitodrop.structures;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tabla Hash genérica con encadenamiento separado (Hashing Abierto) y redimensionamiento dinámico.
 * Garantiza búsqueda, inserción y validación promedio en tiempo O(1).
 */
public class TablaHash<K, V> {

    private static class Entrada<K, V> {
        final K clave;
        V valor;

        Entrada(K clave, V valor) {
            this.clave = clave;
            this.valor = valor;
        }
    }

    private static final int CAPACIDAD_INICIAL = 16;
    private static final double FACTOR_CARGA_MAXIMO = 0.75;

    private ListaEnlazada<Entrada<K, V>>[] cubetas;
    private int tamanio;

    @SuppressWarnings("unchecked")
    public TablaHash() {
        this.cubetas = new ListaEnlazada[CAPACIDAD_INICIAL];
        inicializarCubetas(this.cubetas);
    }

    @SuppressWarnings("unchecked")
    public TablaHash(int capacidadInicial) {
        int cap = Math.max(4, capacidadInicial);
        this.cubetas = new ListaEnlazada[cap];
        inicializarCubetas(this.cubetas);
    }

    private void inicializarCubetas(ListaEnlazada<Entrada<K, V>>[] arreglo) {
        for (int i = 0; i < arreglo.length; i++) {
            arreglo[i] = new ListaEnlazada<>();
        }
    }

    private int indiceCubeta(K clave, int capacidad) {
        int hash = Objects.hashCode(clave);
        return (hash & 0x7fffffff) % capacidad;
    }

    public void poner(K clave, V valor) {
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser nula.");
        }
        if ((double) (tamanio + 1) / cubetas.length > FACTOR_CARGA_MAXIMO) {
            redimensionar(cubetas.length * 2);
        }
        int indice = indiceCubeta(clave, cubetas.length);
        ListaEnlazada<Entrada<K, V>> lista = cubetas[indice];
        for (Entrada<K, V> entrada : lista) {
            if (entrada.clave.equals(clave)) {
                entrada.valor = valor;
                return;
            }
        }
        lista.agregar(new Entrada<>(clave, valor));
        tamanio++;
    }

    public V obtener(K clave) {
        if (clave == null) {
            return null;
        }
        int indice = indiceCubeta(clave, cubetas.length);
        for (Entrada<K, V> entrada : cubetas[indice]) {
            if (entrada.clave.equals(clave)) {
                return entrada.valor;
            }
        }
        return null;
    }

    public boolean contieneClave(K clave) {
        return obtener(clave) != null;
    }

    public V eliminar(K clave) {
        if (clave == null) {
            return null;
        }
        int indice = indiceCubeta(clave, cubetas.length);
        ListaEnlazada<Entrada<K, V>> lista = cubetas[indice];
        Entrada<K, V> objetivo = null;
        for (Entrada<K, V> entrada : lista) {
            if (entrada.clave.equals(clave)) {
                objetivo = entrada;
                break;
            }
        }
        if (objetivo != null) {
            lista.eliminar(objetivo);
            tamanio--;
            return objetivo.valor;
        }
        return null;
    }

    public List<K> claves() {
        List<K> resultado = new ArrayList<>(tamanio);
        for (ListaEnlazada<Entrada<K, V>> lista : cubetas) {
            for (Entrada<K, V> entrada : lista) {
                resultado.add(entrada.clave);
            }
        }
        return resultado;
    }

    public List<V> valores() {
        List<V> resultado = new ArrayList<>(tamanio);
        for (ListaEnlazada<Entrada<K, V>> lista : cubetas) {
            for (Entrada<K, V> entrada : lista) {
                resultado.add(entrada.valor);
            }
        }
        return resultado;
    }

    public int tamanio() {
        return tamanio;
    }

    public int capacidad() {
        return cubetas.length;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    @SuppressWarnings("unchecked")
    private void redimensionar(int nuevaCapacidad) {
        ListaEnlazada<Entrada<K, V>>[] nuevasCubetas = new ListaEnlazada[nuevaCapacidad];
        inicializarCubetas(nuevasCubetas);
        for (ListaEnlazada<Entrada<K, V>> lista : cubetas) {
            for (Entrada<K, V> entrada : lista) {
                int nuevoIndice = indiceCubeta(entrada.clave, nuevaCapacidad);
                nuevasCubetas[nuevoIndice].agregar(entrada);
            }
        }
        this.cubetas = nuevasCubetas;
    }
}
