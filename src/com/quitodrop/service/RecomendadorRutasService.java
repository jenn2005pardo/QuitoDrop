package com.quitodrop.service;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.CategoriaDrop;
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
 * Módulo 4: Recomendación Geográfica y Cálculo de Rutas de "Plan Cruzado" (Eventos + Comida).
 * Combina BFS para vecindario cercano y Dijkstra para camino mínimo y ETA real caminando.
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
     * Emparejamiento automático de "Plan Cruzado":
     * Si la campaña origen es un Evento, busca la mejor promoción gastronómica alcanzable a tiempo (y viceversa).
     * Regla del negocio: solo recomienda locales cuya caminata (ETA) permita llegar antes del cierre del cupón.
     */
    public List<SugerenciaPlanCruzado> recomendarPlanCruzado(
            CampaniaDrop campaniaOrigen,
            List<CampaniaDrop> catalogo,
            int maxSaltosBFS,
            LocalDateTime ahora) {

        List<SugerenciaPlanCruzado> sugerencias = new ArrayList<>();
        if (campaniaOrigen == null || catalogo == null) {
            return sugerencias;
        }

        String nodoOrigen = campaniaOrigen.getComercio().getNodoSectorId();
        boolean origenEsEvento = campaniaOrigen.getCategoria() == CategoriaDrop.EVENTO_CULTURAL;

        List<NodoUbicacion> vecinosBFS = grafo.buscarPorRadioBFS(nodoOrigen, maxSaltosBFS);
        List<String> nodosPermitidos = new ArrayList<>();
        nodosPermitidos.add(nodoOrigen);
        for (NodoUbicacion n : vecinosBFS) {
            nodosPermitidos.add(n.getId());
        }

        for (CampaniaDrop candidata : catalogo) {
            if (candidata.getId().equals(campaniaOrigen.getId())) {
                continue;
            }
            candidata.actualizarEstado(ahora);
            if (candidata.getEstado() != EstadoCampania.ACTIVA) {
                continue;
            }
            boolean candidataEsEvento = candidata.getCategoria() == CategoriaDrop.EVENTO_CULTURAL;
            if (origenEsEvento == candidataEsEvento) {
                continue; // Buscamos complemento cruzado: Evento <-> Gastronomía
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

            // Regla estricta: solo si el ETA permite llegar antes de que cierre la ventana de redención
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
