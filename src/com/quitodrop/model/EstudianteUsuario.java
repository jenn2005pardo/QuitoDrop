package com.quitodrop.model;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Representa a un estudiante o asistente de eventos en Quito.
 * Gestiona su reputación algorítmica, historial de asistencias, penalizaciones, ahorro y alertas WhatsApp.
 */
public class EstudianteUsuario extends Participante {

    public static final int REPUTACION_INICIAL = 100;
    public static final int REPUTACION_MINIMA = 10;
    public static final int REPUTACION_MAXIMA = 200;

    private final String semestre;
    private String telefonoWhatsApp;
    private boolean alertasWhatsAppActivas;
    private final Set<CategoriaDrop> categoriasAlerta;
    private int puntajeReputacion;
    private int asistenciasTotales;
    private int inasistenciasTotales;
    private int inasistenciasConsecutivas;
    private LocalDateTime degradadoHasta;
    private LocalDateTime bloqueadoHasta;
    private double ahorroAcumulado;

    public EstudianteUsuario(String id, String nombre, String correo, String nodoSectorId, String semestre) {
        super(id, nombre, correo, nodoSectorId);
        this.semestre = semestre == null ? "Asistente" : semestre;
        this.telefonoWhatsApp = "+593 99 412 8830";
        this.alertasWhatsAppActivas = true;
        this.categoriasAlerta = EnumSet.allOf(CategoriaDrop.class);
        this.puntajeReputacion = REPUTACION_INICIAL;
    }

    public String getTelefonoWhatsApp() {
        return telefonoWhatsApp;
    }

    public void setTelefonoWhatsApp(String telefonoWhatsApp) {
        if (telefonoWhatsApp != null && !telefonoWhatsApp.isBlank()) {
            this.telefonoWhatsApp = telefonoWhatsApp.trim();
        }
    }

    public boolean isAlertasWhatsAppActivas() {
        return alertasWhatsAppActivas;
    }

    public void setAlertasWhatsAppActivas(boolean alertasWhatsAppActivas) {
        this.alertasWhatsAppActivas = alertasWhatsAppActivas;
    }

    public boolean estaSuscritoACategoria(CategoriaDrop cat) {
        return alertasWhatsAppActivas && categoriasAlerta.contains(cat);
    }

    public void toggleCategoriaAlerta(CategoriaDrop cat, boolean activo) {
        if (activo) {
            categoriasAlerta.add(cat);
        } else {
            categoriasAlerta.remove(cat);
        }
    }

    public String getSemestre() {
        return semestre;
    }

    public int getPuntajeReputacion() {
        return puntajeReputacion;
    }

    /**
     * Retorna la prioridad efectiva usada en el Max-Heap de la lista de espera.
     * Si el usuario está degradado por 2 inasistencias consecutivas, su prioridad baja drásticamente.
     */
    public int getPrioridadEfectiva(LocalDateTime ahora) {
        if (estaDegradado(ahora)) {
            return Math.max(REPUTACION_MINIMA, puntajeReputacion / 4);
        }
        return puntajeReputacion;
    }

    public boolean estaDegradado(LocalDateTime ahora) {
        return degradadoHasta != null && ahora.isBefore(degradadoHasta);
    }

    public boolean estaBloqueado(LocalDateTime ahora) {
        return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
    }

    public LocalDateTime getDegradadoHasta() {
        return degradadoHasta;
    }

    public LocalDateTime getBloqueadoHasta() {
        return bloqueadoHasta;
    }

    public int getAsistenciasTotales() {
        return asistenciasTotales;
    }

    public int getInasistenciasTotales() {
        return inasistenciasTotales;
    }

    public int getInasistenciasConsecutivas() {
        return inasistenciasConsecutivas;
    }

    public double getAhorroAcumulado() {
        return ahorroAcumulado;
    }

    public void registrarAsistencia(double ahorroObtenido) {
        asistenciasTotales++;
        inasistenciasConsecutivas = 0;
        puntajeReputacion = Math.min(REPUTACION_MAXIMA, puntajeReputacion + 10);
        if (ahorroObtenido > 0) {
            ahorroAcumulado += ahorroObtenido;
        }
    }

    /**
     * Regla del Módulo 5: 2 inasistencias consecutivas sin cancelación previa
     * degradan la prioridad del usuario en colas de espera durante 7 días.
     * A las 3 inasistencias consecutivas se aplica bloqueo preventivo temporal.
     */
    public void registrarInasistencia(LocalDateTime ahora) {
        inasistenciasTotales++;
        inasistenciasConsecutivas++;
        puntajeReputacion = Math.max(REPUTACION_MINIMA, puntajeReputacion - 25);

        if (inasistenciasConsecutivas >= 2) {
            degradadoHasta = ahora.plusDays(7);
        }
        if (inasistenciasConsecutivas >= 3) {
            bloqueadoHasta = ahora.plusDays(7);
        }
    }

    public void restablecerPenalizaciones() {
        inasistenciasConsecutivas = 0;
        degradadoHasta = null;
        bloqueadoHasta = null;
        puntajeReputacion = REPUTACION_INICIAL;
    }

    @Override
    public String getTipoRol() {
        return "Estudiante";
    }
}
