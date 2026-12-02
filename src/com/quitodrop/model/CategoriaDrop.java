package com.quitodrop.model;

/**
 * Categorías de campañas relámpago soportadas por QuitoDrop.
 */
public enum CategoriaDrop {
    COMIDA_RAPIDA("Comida rápida", "🍔"),
    COMIDA_SALUDABLE("Saludable", "🥗"),
    VEGETARIANA("Solo vegetariana", "🌱"),
    CAFE("Café & Snacks", "☕"),
    EVENTO_CULTURAL("Eventos", "🎸");

    private final String etiqueta;
    private final String icono;

    CategoriaDrop(String etiqueta, String icono) {
        this.etiqueta = etiqueta;
        this.icono = icono;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getIcono() {
        return icono;
    }

    @Override
    public String toString() {
        return icono + " " + etiqueta;
    }
}
