package com.quitodrop.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Pase digital con token único verificable en tiempo O(1) mediante TablaHash.
 */
public class PaseQR {

    private final String token;
    private final EstudianteUsuario estudiante;
    private final CampaniaDrop campania;
    private final int numeroCupo;
    private final LocalDateTime emitidoEn;
    private final LocalDateTime expiraEn;
    private EstadoPase estado;
    private LocalDateTime canjeadoEn;

    public PaseQR(
            String token,
            EstudianteUsuario estudiante,
            CampaniaDrop campania,
            int numeroCupo,
            LocalDateTime emitidoEn,
            LocalDateTime expiraEn) {
        this.token = token;
        this.estudiante = estudiante;
        this.campania = campania;
        this.numeroCupo = numeroCupo;
        this.emitidoEn = emitidoEn;
        this.expiraEn = expiraEn;
        this.estado = EstadoPase.ACTIVO;
    }

    public String getToken() {
        return token;
    }

    public EstudianteUsuario getEstudiante() {
        return estudiante;
    }

    public CampaniaDrop getCampania() {
        return campania;
    }

    public int getNumeroCupo() {
        return numeroCupo;
    }

    public LocalDateTime getEmitidoEn() {
        return emitidoEn;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public EstadoPase getEstado() {
        return estado;
    }

    public void setEstado(EstadoPase estado) {
        this.estado = estado;
    }

    public LocalDateTime getCanjeadoEn() {
        return canjeadoEn;
    }

    public void marcarCanjeado(LocalDateTime ahora) {
        this.estado = EstadoPase.CANJEADO;
        this.canjeadoEn = ahora;
    }

    public boolean estaExpirado(LocalDateTime ahora) {
        return ahora.isAfter(expiraEn);
    }

    public long minutosRestantesParaCanje(LocalDateTime ahora) {
        if (ahora.isAfter(expiraEn)) {
            return 0;
        }
        return Math.max(0, Duration.between(ahora, expiraEn).toMinutes());
    }

    @Override
    public String toString() {
        return token + " · " + campania.getTitulo() + " [" + estado.getEtiqueta() + "]";
    }
}
