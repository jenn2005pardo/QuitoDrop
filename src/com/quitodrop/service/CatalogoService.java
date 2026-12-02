package com.quitodrop.service;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.CategoriaDrop;
import com.quitodrop.model.EstadoCampania;
import com.quitodrop.model.GrafoSectorQuito;
import com.quitodrop.structures.ArbolBST;
import com.quitodrop.structures.OrdenamientoUtil;
import com.quitodrop.structures.TablaHash;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Módulo 1: Gestión y Filtrado Multicriterio de Eventos y Promociones (Catálogo Dinámico).
 * Integra TablaHash, ArbolBST para búsquedas por rango y MergeSort para ordenamiento multicriterio.
 */
public class CatalogoService {

    public enum CriterioOrden {
        TERMINAN_PRONTO("Terminan primero"),
        MAYOR_DESCUENTO("Mayor % descuento"),
        MENOR_PRECIO("Menor precio"),
        MAS_CERCANOS("Más cercanos (Dijkstra)");

        private final String etiqueta;

        CriterioOrden(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final List<CampaniaDrop> campanias;
    private final TablaHash<String, CampaniaDrop> indicePorId;
    private final ArbolBST<Double, CampaniaDrop> indicePorPrecio;

    public CatalogoService() {
        this.campanias = new ArrayList<>();
        this.indicePorId = new TablaHash<>();
        this.indicePorPrecio = new ArbolBST<>();
    }

    public void registrarCampania(CampaniaDrop campania, LocalDateTime ahora) {
        if (campania == null) {
            throw new IllegalArgumentException("La campaña no puede ser nula.");
        }
        if (indicePorId.contieneClave(campania.getId())) {
            throw new IllegalArgumentException("Ya existe una campaña con ID: " + campania.getId());
        }
        campania.actualizarEstado(ahora);
        campanias.add(campania);
        indicePorId.poner(campania.getId(), campania);
        indicePorPrecio.insertar(campania.getPrecioConPase(), campania);
    }

    public CampaniaDrop buscarPorId(String campaniaId) {
        return indicePorId.obtener(campaniaId);
    }

    public void actualizarEstados(LocalDateTime ahora) {
        for (CampaniaDrop c : campanias) {
            c.actualizarEstado(ahora);
        }
    }

    public List<CampaniaDrop> obtenerTodas() {
        return new ArrayList<>(campanias);
    }

    /**
     * Filtra por categoría y presupuesto (usando ArbolBST para el rango de precio)
     * y ordena usando MergeSort con soporte para distancia real en grafo (Dijkstra).
     */
    public List<CampaniaDrop> buscarYOrdenar(
            CategoriaDrop categoriaFiltro,
            double precioMin,
            double precioMax,
            CriterioOrden criterio,
            String nodoOrigenId,
            GrafoSectorQuito grafo,
            LocalDateTime ahora) {

        actualizarEstados(ahora);

        // 1. Consulta por rango de presupuesto en ArbolBST
        List<CampaniaDrop> candidatas = indicePorPrecio.buscarEnRango(precioMin, precioMax);
        List<CampaniaDrop> filtradas = new ArrayList<>();
        for (CampaniaDrop c : candidatas) {
            if (categoriaFiltro == null || c.getCategoria() == categoriaFiltro) {
                filtradas.add(c);
            }
        }

        // 2. Ordenamiento multicriterio con MergeSort
        Comparator<CampaniaDrop> comparador = construirComparador(criterio, nodoOrigenId, grafo, ahora);
        OrdenamientoUtil.mergeSort(filtradas, comparador);
        return filtradas;
    }

    /**
     * Demostración directa de Búsqueda Binaria sobre una lista ordenada por precio.
     */
    public List<CampaniaDrop> buscarPorRangoPrecioBinario(double precioMin, double precioMax) {
        List<CampaniaDrop> ordenadas = new ArrayList<>(campanias);
        OrdenamientoUtil.mergeSort(ordenadas, Comparator.comparingDouble(CampaniaDrop::getPrecioConPase));
        return OrdenamientoUtil.busquedaBinariaRango(ordenadas, precioMin, precioMax, CampaniaDrop::getPrecioConPase);
    }

    private Comparator<CampaniaDrop> construirComparador(
            CriterioOrden criterio,
            String nodoOrigenId,
            GrafoSectorQuito grafo,
            LocalDateTime ahora) {

        // Prioridad de estado: ACTIVA primero, luego PROXIMA, luego AGOTADA, al final FINALIZADA
        Comparator<CampaniaDrop> porPrioridadEstado = Comparator.comparingInt(c -> switch (c.getEstado()) {
            case ACTIVA -> 0;
            case PROXIMA -> 1;
            case AGOTADA -> 2;
            case FINALIZADA -> 3;
        });

        Comparator<CampaniaDrop> secundario = switch (criterio) {
            case MAYOR_DESCUENTO -> Comparator.comparingDouble(CampaniaDrop::getPorcentajeDescuento).reversed();
            case MENOR_PRECIO -> Comparator.comparingDouble(CampaniaDrop::getPrecioConPase);
            case MAS_CERCANOS -> Comparator.comparingInt(c -> {
                if (grafo == null || nodoOrigenId == null) {
                    return 0;
                }
                return grafo.calcularCaminoMinimo(nodoOrigenId, c.getComercio().getNodoSectorId()).getTiempoTotalMinutos();
            });
            case TERMINAN_PRONTO -> Comparator.comparingLong(c -> {
                if (c.getEstado() == EstadoCampania.PROXIMA) {
                    return c.segundosHastaInicio(ahora) + 100_000L;
                }
                return c.segundosRestantes(ahora);
            });
        };

        return porPrioridadEstado.thenComparing(secundario).thenComparing(CampaniaDrop::getId);
    }

    public int cantidadEnBST() {
        return indicePorPrecio.tamanio();
    }

    public int cantidadEnHash() {
        return indicePorId.tamanio();
    }
}
