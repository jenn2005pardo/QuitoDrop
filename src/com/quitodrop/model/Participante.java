package com.quitodrop.model;

/**
 * Clase abstracta base para los actores participantes del ecosistema QuitoDrop.
 */
public abstract class Participante {

    private final String id;
    private final String nombre;
    private final String correo;
    private String nodoSectorId;

    protected Participante(String id, String nombre, String correo, String nodoSectorId) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El ID del participante es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del participante es obligatorio.");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.correo = correo == null ? "" : correo.trim();
        this.nodoSectorId = nodoSectorId;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getNodoSectorId() {
        return nodoSectorId;
    }

    public void setNodoSectorId(String nodoSectorId) {
        this.nodoSectorId = nodoSectorId;
    }

    public abstract String getTipoRol();

    @Override
    public String toString() {
        return nombre + " (" + getTipoRol() + ")";
    }
}
