package com.quitodrop.service;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.EstadoCampania;
import com.quitodrop.model.GrafoSectorQuito;
import com.quitodrop.model.GrafoSectorQuito.RutaOptima;
import com.quitodrop.model.NodoUbicacion;
import com.quitodrop.structures.OrdenamientoUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Módulo 4: Recomendación Geográfica y Circuito Cultural Multi-Evento en Quito.
 * Combina BFS (vecindario cercano) y Dijkstra (ruta mínima en Metro / caminata y ETA).
 */
public class RecomendadorRutasService {

    public static class SugerenciaPlanCruzado {
        private final CampaniaDrop campaniaSugerida;
        private final RutaOptima ruta;
        private final long minutosMargenLlegada;

        public SugerenciaPlanCruzado(CampaniaDrop campaniaSugerida, RutaOptima ruta, long minutosMargenLlegada) {
            this.campaniaSugerida = campaniaSugerida;
            this.ruta = ruta;
            this.minutosMargenLlegada = minutosMargenLlegada;
        }

        public CampaniaDrop getCampaniaSugerida() {
            return campaniaSugerida;
        }

        public RutaOptima getRuta() {
            return ruta;
        }

        public long getMinutosMargenLlegada() {
            return minutosMargenLlegada;
        }
    }

    private final GrafoSectorQuito grafo;

    public RecomendadorRutasService(GrafoSectorQuito grafo) {
        this.grafo = grafo;
    }

    public GrafoSectorQuito getGrafo() {
        return grafo;
    }

    public RutaOptima calcularRuta(String nodoOrigenId, String nodoDestinoId) {
        return grafo.calcularCaminoMinimo(nodoOrigenId, nodoDestinoId);
    }

    public List<NodoUbicacion> buscarNodosCercanosBFS(String nodoOrigenId, int maxSaltos) {
        return grafo.buscarPorRadioBFS(nodoOrigenId, maxSaltos);
    }

    /**
     * Emparejamiento automático de Circuito Multi-Evento:
     * A partir de un evento seleccionado, sugiere otros eventos cercanos de categorías complementarias
     * (por ejemplo, Música -> Teatro o Feria -> Desfile) alcanzables antes del cierre de pases.
     */
    public List<SugerenciaPlanCruzado> recomendarPlanCruzado(
            CampaniaDrop eventoOrigen,
            List<CampaniaDrop> catalogo,
            int maxSaltosBFS,
            LocalDateTime ahora) {

        List<SugerenciaPlanCruzado> sugerencias = new ArrayList<>();
        if (eventoOrigen == null || catalogo == null) {
            return sugerencias;
        }

        String nodoOrigen = eventoOrigen.getComercio().getNodoSectorId();
        List<NodoUbicacion> vecinosBFS = grafo.buscarPorRadioBFS(nodoOrigen, maxSaltosBFS);
        List<String> nodosPermitidos = new ArrayList<>();
        nodosPermitidos.add(nodoOrigen);
        for (NodoUbicacion n : vecinosBFS) {
            nodosPermitidos.add(n.getId());
        }

        for (CampaniaDrop candidata : catalogo) {
            if (candidata.getId().equals(eventoOrigen.getId())) {
                continue;
            }
            candidata.actualizarEstado(ahora);
            if (candidata.getEstado() != EstadoCampania.ACTIVA) {
                continue;
            }
            if (candidata.getCategoria() == eventoOrigen.getCategoria()) {
                continue; // Sugerir experiencias culturales distintas para armar circuito
            }

            String nodoDestino = candidata.getComercio().getNodoSectorId();
            if (!nodosPermitidos.contains(nodoDestino)) {
                continue;
            }

            RutaOptima ruta = grafo.calcularCaminoMinimo(nodoOrigen, nodoDestino);
            if (!ruta.isAlcanzable()) {
                continue;
            }

            long minutosDisponibles = Math.min(
                    candidata.minutosRestantes(ahora),
                    candidata.getVentanaRedencionMinutos()
            );
            long margen = minutosDisponibles - ruta.getTiempoTotalMinutos();

            if (margen >= 2) {
                sugerencias.add(new SugerenciaPlanCruzado(candidata, ruta, margen));
            }
        }

        OrdenamientoUtil.mergeSort(
                sugerencias,
                Comparator.comparingInt((SugerenciaPlanCruzado s) -> s.getRuta().getTiempoTotalMinutos())
                        .thenComparing(Comparator.comparingDouble(
                                (SugerenciaPlanCruzado s) -> s.getCampaniaSugerida().getPorcentajeDescuento()).reversed()));
        return sugerencias;
    }
}
