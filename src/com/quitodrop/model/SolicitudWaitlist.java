package com.quitodrop.model;

import java.util.Objects;

/**
 * Solicitud encolada en el Max-Heap de la lista de espera (Smart Waitlist).
 */
public class SolicitudWaitlist {

    private final EstudianteUsuario estudiante;
    private final String campaniaId;
    private final int prioridadEfectiva;
    private final long timestampMillis;

    public SolicitudWaitlist(EstudianteUsuario estudiante, String campaniaId, int prioridadEfectiva, long timestampMillis) {
        this.estudiante = estudiante;
        this.campaniaId = campaniaId;
        this.prioridadEfectiva = prioridadEfectiva;
        this.timestampMillis = timestampMillis;
    }

    public EstudianteUsuario getEstudiante() {
        return estudiante;
    }

    public String getCampaniaId() {
        return campaniaId;
    }

    public int getPrioridadEfectiva() {
        return prioridadEfectiva;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SolicitudWaitlist that)) {
            return false;
        }
        return Objects.equals(estudiante.getId(), that.estudiante.getId())
                && Objects.equals(campaniaId, that.campaniaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(estudiante.getId(), campaniaId);
    }
}
