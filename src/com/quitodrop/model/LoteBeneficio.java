package com.quitodrop.model;

import com.quitodrop.structures.ColaPrioridadMaxHeap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Gestiona el lote de cupos prioritarios ("Los K Primeros", por defecto K=15)
 * y la lista de espera inteligente respaldada por un Max-Heap.
 */
public class LoteBeneficio {

    private final String campaniaId;
    private final int capacidadMaxima;
    private final List<PaseQR> ganadores;
    private final ColaPrioridadMaxHeap<SolicitudWaitlist> listaEspera;

    public LoteBeneficio(String campaniaId, int capacidadMaxima) {
        this.campaniaId = campaniaId;
        this.capacidadMaxima = capacidadMaxima;
        this.ganadores = new ArrayList<>();
        // Mayor prioridad primero; en empate, gana quien solicitó antes (menor timestamp)
        Comparator<SolicitudWaitlist> comparadorWaitlist = Comparator
                .comparingInt(SolicitudWaitlist::getPrioridadEfectiva)
                .thenComparing(Comparator.comparingLong(SolicitudWaitlist::getTimestampMillis).reversed());
        this.listaEspera = new ColaPrioridadMaxHeap<>(comparadorWaitlist);
    }

    public String getCampaniaId() {
        return campaniaId;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public int getCuposOcupados() {
        return ganadores.size();
    }

    public int getCuposDisponibles() {
        return Math.max(0, capacidadMaxima - ganadores.size());
    }

    public boolean estaAgotado() {
        return ganadores.size() >= capacidadMaxima;
    }

    public boolean agregarGanador(PaseQR pase) {
        if (estaAgotado()) {
            return false;
        }
        ganadores.add(pase);
        return true;
    }

    public boolean removerGanador(PaseQR pase) {
        return ganadores.remove(pase);
    }

    public List<PaseQR> getGanadores() {
        return new ArrayList<>(ganadores);
    }

    public void encolarWaitlist(SolicitudWaitlist solicitud) {
        listaEspera.insertar(solicitud);
    }

    public SolicitudWaitlist promoverSiguienteDeWaitlist() {
        return listaEspera.extraerMaximo();
    }

    public boolean estaEnWaitlist(String estudianteId) {
        for (SolicitudWaitlist s : listaEspera.aListaOrdenada()) {
            if (s.getEstudiante().getId().equals(estudianteId)) {
                return true;
            }
        }
        return false;
    }

    public int obtenerPosicionEnWaitlist(String estudianteId) {
        List<SolicitudWaitlist> ordenados = listaEspera.aListaOrdenada();
        for (int i = 0; i < ordenados.size(); i++) {
            if (ordenados.get(i).getEstudiante().getId().equals(estudianteId)) {
                return i + 1;
            }
        }
        return -1;
    }

    public boolean salirDeWaitlist(String estudianteId) {
        for (SolicitudWaitlist s : listaEspera.aListaOrdenada()) {
            if (s.getEstudiante().getId().equals(estudianteId)) {
                return listaEspera.eliminar(s);
            }
        }
        return false;
    }

    public int tamanioWaitlist() {
        return listaEspera.tamanio();
    }

    public List<SolicitudWaitlist> obtenerWaitlistOrdenada() {
        return listaEspera.aListaOrdenada();
    }

    public boolean tienePaseActivo(String estudianteId) {
        for (PaseQR pase : ganadores) {
            if (pase.getEstudiante().getId().equals(estudianteId)
                    && (pase.getEstado() == EstadoPase.ACTIVO || pase.getEstado() == EstadoPase.CANJEADO)) {
                return true;
            }
        }
        return false;
    }
}
