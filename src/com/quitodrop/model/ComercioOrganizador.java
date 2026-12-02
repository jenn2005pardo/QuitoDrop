package com.quitodrop.model;

/**
 * Representa a una microempresa gastronómica u organizador de eventos culturales/universitarios.
 */
public class ComercioOrganizador extends Participante {

    private final String categoriaPrincipal;
    private final boolean esOrganizadorEventos;
    private final String sector;
    private int aforoTotal;
    private int canjesAcumulados;

    public ComercioOrganizador(
            String id,
            String nombre,
            String correo,
            String nodoSectorId,
            String categoriaPrincipal,
            boolean esOrganizadorEventos,
            String sector,
            int aforoTotal) {
        super(id, nombre, correo, nodoSectorId);
        this.categoriaPrincipal = categoriaPrincipal;
        this.esOrganizadorEventos = esOrganizadorEventos;
        this.sector = sector;
        this.aforoTotal = Math.max(5, aforoTotal);
    }

    public String getCategoriaPrincipal() {
        return categoriaPrincipal;
    }

    public boolean isEsOrganizadorEventos() {
        return esOrganizadorEventos;
    }

    public String getSector() {
        return sector;
    }

    public int getAforoTotal() {
        return aforoTotal;
    }

    public void setAforoTotal(int aforoTotal) {
        this.aforoTotal = Math.max(5, aforoTotal);
    }

    public int getCanjesAcumulados() {
        return canjesAcumulados;
    }

    public void incrementarCanjes() {
        this.canjesAcumulados++;
    }

    @Override
    public String getTipoRol() {
        return esOrganizadorEventos ? "Organizador de Eventos" : "Microempresa Gastronómica";
    }
}
