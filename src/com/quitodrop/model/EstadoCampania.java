package com.quitodrop.model;

/**
 * Estados posibles del ciclo de vida de una campaña relámpago (Flash Drop).
 */
public enum EstadoCampania {
    PROXIMA("Próxima"),
    ACTIVA("Activa"),
    AGOTADA("Agotada (Waitlist)"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoCampania(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
