package com.quitodrop.model;

/**
 * Estados de un pase QR emitido a un ganador del lote prioritario.
 */
public enum EstadoPase {
    ACTIVO("Activo"),
    CANJEADO("Canjeado"),
    CANCELADO("Cancelado"),
    EXPIRADO("Expirado");

    private final String etiqueta;

    EstadoPase(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
