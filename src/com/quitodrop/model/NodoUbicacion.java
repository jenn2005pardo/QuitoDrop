package com.quitodrop.model;

/**
 * Nodo geográfico dentro del grafo del sector norte/universitario de Quito.
 */
public class NodoUbicacion {

    public enum TipoNodo {
        CAMPUS,
        GASTRONOMIA,
        EVENTO,
        REFERENCIA
    }

    private final String id;
    private final String nombre;
    private final String sector;
    private final TipoNodo tipo;
    private final double coordX; // Coordenada normalizada [0..1] para visualización en mapa
    private final double coordY; // Coordenada normalizada [0..1] para visualización en mapa

    public NodoUbicacion(String id, String nombre, String sector, TipoNodo tipo, double coordX, double coordY) {
        this.id = id;
        this.nombre = nombre;
        this.sector = sector;
        this.tipo = tipo;
        this.coordX = coordX;
        this.coordY = coordY;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSector() {
        return sector;
    }

    public TipoNodo getTipo() {
        return tipo;
    }

    public double getCoordX() {
        return coordX;
    }

    public double getCoordY() {
        return coordY;
    }

    @Override
    public String toString() {
        return nombre + " (" + sector + ")";
    }
}
