package com.quitodrop.model;

import com.quitodrop.structures.ColaPrioridadMaxHeap;
import com.quitodrop.structures.ListaEnlazada;
import com.quitodrop.structures.TablaHash;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Grafo ponderado no dirigido de ubicaciones de Quito implementado con Listas de Adyacencia.
 * Ejecuta Dijkstra (camino mínimo y ETA) y BFS (búsqueda en anchura por radio de cercanía).
 */
public class GrafoSectorQuito {

    public static class Arista {
        private final String destinoId;
        private final int distanciaMetros;
        private final int minutosCaminata;

        public Arista(String destinoId, int distanciaMetros, int minutosCaminata) {
            this.destinoId = destinoId;
            this.distanciaMetros = distanciaMetros;
            this.minutosCaminata = minutosCaminata;
        }

        public String getDestinoId() {
            return destinoId;
        }

        public int getDistanciaMetros() {
            return distanciaMetros;
        }

        public int getMinutosCaminata() {
            return minutosCaminata;
        }
    }

    public static class RutaOptima {
        private final List<NodoUbicacion> recorrido;
        private final int distanciaTotalMetros;
        private final int tiempoTotalMinutos;
        private final boolean alcanzable;

        public RutaOptima(List<NodoUbicacion> recorrido, int distanciaTotalMetros, int tiempoTotalMinutos, boolean alcanzable) {
            this.recorrido = recorrido;
            this.distanciaTotalMetros = distanciaTotalMetros;
            this.tiempoTotalMinutos = tiempoTotalMinutos;
            this.alcanzable = alcanzable;
        }

        public List<NodoUbicacion> getRecorrido() {
            return recorrido;
        }

        public int getDistanciaTotalMetros() {
            return distanciaTotalMetros;
        }

        public int getTiempoTotalMinutos() {
            return tiempoTotalMinutos;
        }

        public boolean isAlcanzable() {
            return alcanzable;
        }

        public String formatearCamino() {
            if (!alcanzable || recorrido.isEmpty()) {
                return "Sin ruta disponible";
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < recorrido.size(); i++) {
                sb.append(recorrido.get(i).getNombre());
                if (i < recorrido.size() - 1) {
                    sb.append(" → ");
                }
            }
            return sb.toString();
        }
    }

    private static class EstadoDijkstra {
        final String nodoId;
        final int minutosAcumulados;

        EstadoDijkstra(String nodoId, int minutosAcumulados) {
            this.nodoId = nodoId;
            this.minutosAcumulados = minutosAcumulados;
        }
    }

    private final TablaHash<String, NodoUbicacion> nodos;
    private final TablaHash<String, ListaEnlazada<Arista>> adyacencia;

    public GrafoSectorQuito() {
        this.nodos = new TablaHash<>();
        this.adyacencia = new TablaHash<>();
    }

    public void agregarNodo(NodoUbicacion nodo) {
        if (nodo == null) {
            throw new IllegalArgumentException("El nodo no puede ser nulo.");
        }
        nodos.poner(nodo.getId(), nodo);
        if (!adyacencia.contieneClave(nodo.getId())) {
            adyacencia.poner(nodo.getId(), new ListaEnlazada<>());
        }
    }

    public void conectarBidireccional(String origenId, String destinoId, int distanciaMetros, int minutosCaminata) {
        if (!nodos.contieneClave(origenId) || !nodos.contieneClave(destinoId)) {
            throw new IllegalArgumentException("Ambos nodos deben existir antes de conectarlos: " + origenId + " - " + destinoId);
        }
        adyacencia.obtener(origenId).agregar(new Arista(destinoId, distanciaMetros, minutosCaminata));
        adyacencia.obtener(destinoId).agregar(new Arista(origenId, distanciaMetros, minutosCaminata));
    }

    public NodoUbicacion obtenerNodo(String nodoId) {
        return nodos.obtener(nodoId);
    }

    public List<NodoUbicacion> obtenerTodosLosNodos() {
        return nodos.valores();
    }

    public ListaEnlazada<Arista> obtenerVecinos(String nodoId) {
        ListaEnlazada<Arista> lista = adyacencia.obtener(nodoId);
        return lista != null ? lista : new ListaEnlazada<>();
    }

    /**
     * Algoritmo de Dijkstra usando nuestra propia ColaPrioridadMaxHeap invertida como Min-Heap.
     * Optimiza por tiempo estimado de caminata (minutos) y acumula distancia en metros.
     * Complejidad: O((V + E) log V).
     */
    public RutaOptima calcularCaminoMinimo(String origenId, String destinoId) {
        if (!nodos.contieneClave(origenId) || !nodos.contieneClave(destinoId)) {
            return new RutaOptima(Collections.emptyList(), 0, Integer.MAX_VALUE, false);
        }
        if (origenId.equals(destinoId)) {
            return new RutaOptima(List.of(nodos.obtener(origenId)), 0, 0, true);
        }

        TablaHash<String, Integer> distMinutos = new TablaHash<>();
        TablaHash<String, Integer> distMetros = new TablaHash<>();
        TablaHash<String, String> predecesor = new TablaHash<>();
        TablaHash<String, Boolean> visitado = new TablaHash<>();

        for (String id : nodos.claves()) {
            distMinutos.poner(id, Integer.MAX_VALUE);
            distMetros.poner(id, Integer.MAX_VALUE);
            visitado.poner(id, false);
        }
        distMinutos.poner(origenId, 0);
        distMetros.poner(origenId, 0);

        // Invertimos el comparador para que ColaPrioridadMaxHeap extraiga el menor tiempo primero
        ColaPrioridadMaxHeap<EstadoDijkstra> cola = new ColaPrioridadMaxHeap<>(
                Comparator.comparingInt((EstadoDijkstra e) -> e.minutosAcumulados).reversed()
        );
        cola.insertar(new EstadoDijkstra(origenId, 0));

        while (!cola.estaVacia()) {
            EstadoDijkstra actual = cola.extraerMaximo();
            if (Boolean.TRUE.equals(visitado.obtener(actual.nodoId))) {
                continue;
            }
            visitado.poner(actual.nodoId, true);

            if (actual.nodoId.equals(destinoId)) {
                break;
            }

            ListaEnlazada<Arista> vecinos = obtenerVecinos(actual.nodoId);
            for (Arista arista : vecinos) {
                if (Boolean.TRUE.equals(visitado.obtener(arista.getDestinoId()))) {
                    continue;
                }
                int nuevoTiempo = distMinutos.obtener(actual.nodoId) + arista.getMinutosCaminata();
                int nuevaDistancia = distMetros.obtener(actual.nodoId) + arista.getDistanciaMetros();
                if (nuevoTiempo < distMinutos.obtener(arista.getDestinoId())) {
                    distMinutos.poner(arista.getDestinoId(), nuevoTiempo);
                    distMetros.poner(arista.getDestinoId(), nuevaDistancia);
                    predecesor.poner(arista.getDestinoId(), actual.nodoId);
                    cola.insertar(new EstadoDijkstra(arista.getDestinoId(), nuevoTiempo));
                }
            }
        }

        int tiempoFinal = distMinutos.obtener(destinoId);
        if (tiempoFinal == Integer.MAX_VALUE) {
            return new RutaOptima(Collections.emptyList(), 0, Integer.MAX_VALUE, false);
        }

        List<NodoUbicacion> camino = new ArrayList<>();
        String paso = destinoId;
        while (paso != null) {
            camino.add(nodos.obtener(paso));
            paso = predecesor.obtener(paso);
        }
        Collections.reverse(camino);
        return new RutaOptima(camino, distMetros.obtener(destinoId), tiempoFinal, true);
    }

    /**
     * Búsqueda en Anchura (BFS) por radio de saltos en el grafo del sector.
     * Útil para descubrir locales o eventos cercanos dentro de un vecindario de N saltos.
     */
    public List<NodoUbicacion> buscarPorRadioBFS(String origenId, int maxSaltos) {
        List<NodoUbicacion> encontrados = new ArrayList<>();
        if (!nodos.contieneClave(origenId) || maxSaltos < 0) {
            return encontrados;
        }

        TablaHash<String, Integer> saltos = new TablaHash<>();
        Queue<String> cola = new LinkedList<>();

        saltos.poner(origenId, 0);
        cola.add(origenId);

        while (!cola.isEmpty()) {
            String actualId = cola.poll();
            int nivelActual = saltos.obtener(actualId);
            if (nivelActual > 0) {
                encontrados.add(nodos.obtener(actualId));
            }
            if (nivelActual >= maxSaltos) {
                continue;
            }
            for (Arista arista : obtenerVecinos(actualId)) {
                if (!saltos.contieneClave(arista.getDestinoId())) {
                    saltos.poner(arista.getDestinoId(), nivelActual + 1);
                    cola.add(arista.getDestinoId());
                }
            }
        }
        return encontrados;
    }

    public int cantidadNodos() {
        return nodos.tamanio();
    }
}
