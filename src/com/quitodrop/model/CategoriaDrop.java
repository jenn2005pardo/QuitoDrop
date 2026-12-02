package com.quitodrop.model;

/**
 * Categorías exclusivas de eventos culturales, musicales, escénicos y tradicionales en Quito.
 */
public enum CategoriaDrop {
    MUSICA("Música & Conciertos", "🎵"),
    TEATRO("Teatro & Escena", "🎭"),
    CULTURA("Cultura & Tradición", "🎺"),
    DESFILES("Desfiles & Tours", "🎉"),
    FERIAS("Ferias & Museos", "🏛️");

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
