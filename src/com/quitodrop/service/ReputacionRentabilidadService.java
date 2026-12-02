package com.quitodrop.service;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.EstudianteUsuario;
import com.quitodrop.structures.OrdenamientoUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Módulo 5: Motor de Reputación de Usuarios y Simulador de Rentabilidad para Microempresas.
 */
public class ReputacionRentabilidadService {

    public static final double COMISION_PLATAFORMA_DEFAULT = 0.50;

    public static class SimulacionRentabilidad {
        private final double costoUnitario;
        private final double precioNormal;
        private final double precioConPase;
        private final double comisionPorCanje;
        private final int cuposLote;
        private final int aforoOcioso;
        private final double margenUnitarioNeto;
        private final int puntoEquilibrioCanjes;
        private final double utilidadProyectada80;
        private final double utilidadProyectada100;
        private final double ahorroTotalEstudiantes;
        private final String veredicto;

        public SimulacionRentabilidad(
                double costoUnitario,
                double precioNormal,
                double precioConPase,
                double comisionPorCanje,
                int cuposLote,
                int aforoOcioso,
                double margenUnitarioNeto,
                int puntoEquilibrioCanjes,
                double utilidadProyectada80,
                double utilidadProyectada100,
                double ahorroTotalEstudiantes,
                String veredicto) {
            this.costoUnitario = costoUnitario;
            this.precioNormal = precioNormal;
            this.precioConPase = precioConPase;
            this.comisionPorCanje = comisionPorCanje;
            this.cuposLote = cuposLote;
            this.aforoOcioso = aforoOcioso;
            this.margenUnitarioNeto = margenUnitarioNeto;
            this.puntoEquilibrioCanjes = puntoEquilibrioCanjes;
            this.utilidadProyectada80 = utilidadProyectada80;
            this.utilidadProyectada100 = utilidadProyectada100;
            this.ahorroTotalEstudiantes = ahorroTotalEstudiantes;
            this.veredicto = veredicto;
        }

        public double getCostoUnitario() {
            return costoUnitario;
        }

        public double getPrecioNormal() {
            return precioNormal;
        }

        public double getPrecioConPase() {
            return precioConPase;
        }

        public double getComisionPorCanje() {
            return comisionPorCanje;
        }

        public int getCuposLote() {
            return cuposLote;
        }

        public int getAforoOcioso() {
            return aforoOcioso;
        }

        public double getMargenUnitarioNeto() {
            return margenUnitarioNeto;
        }

        public int getPuntoEquilibrioCanjes() {
            return puntoEquilibrioCanjes;
        }

        public double getUtilidadProyectada80() {
            return utilidadProyectada80;
        }

        public double getUtilidadProyectada100() {
            return utilidadProyectada100;
        }

        public double getAhorroTotalEstudiantes() {
            return ahorroTotalEstudiantes;
        }

        public String getVeredicto() {
            return veredicto;
        }
    }

    /**
     * Simula el punto de equilibrio y utilidad neta antes de publicar una campaña relámpago.
     * Considera costo unitario del plato, comisión de plataforma ($0.50) y recuperación de costos fijos en hora valle.
     */
    public SimulacionRentabilidad simularRentabilidad(
            double costoUnitario,
            double precioNormal,
            double porcentajeDescuento,
            int cuposLote,
            int aforoOcioso,
            double costosFijosHoraValle,
            double comisionPorCanje) {

        double precioConPase = Math.round(precioNormal * (1.0 - porcentajeDescuento / 100.0) * 100.0) / 100.0;
        double margenUnitarioNeto = precioConPase - costoUnitario - comisionPorCanje;

        int puntoEquilibrio;
        if (margenUnitarioNeto <= 0) {
            puntoEquilibrio = Integer.MAX_VALUE;
        } else {
            puntoEquilibrio = (int) Math.ceil(costosFijosHoraValle / margenUnitarioNeto);
        }

        int canjes80 = (int) Math.round(cuposLote * 0.80);
        double utilidad80 = (canjes80 * margenUnitarioNeto) - costosFijosHoraValle;
        double utilidad100 = (cuposLote * margenUnitarioNeto) - costosFijosHoraValle;
        double ahorroEstudiantes = canjes80 * Math.max(0, precioNormal - precioConPase);

        String veredicto;
        if (margenUnitarioNeto <= 0) {
            veredicto = "NO VIABLE — El precio con descuento no cubre costo + comisión ($"
                    + String.format("%.2f", comisionPorCanje) + "). Reduce el % de descuento.";
        } else if (puntoEquilibrio <= canjes80) {
            veredicto = "RENTABLE / PERSISTIR — Recuperas costos fijos con " + puntoEquilibrio
                    + " canjes (al 80% de asistencia ya genera ganancia).";
        } else if (puntoEquilibrio <= cuposLote) {
            veredicto = "AJUSTADO — Requiere " + puntoEquilibrio + " de " + cuposLote
                    + " canjes para equilibrio. Recomendado activar Smart Waitlist.";
        } else {
            veredicto = "RIESGO — El lote de " + cuposLote
                    + " cupos no alcanza el punto de equilibrio (" + puntoEquilibrio + " canjes). Aumenta K o baja el descuento.";
        }

        return new SimulacionRentabilidad(
                costoUnitario,
                precioNormal,
                precioConPase,
                comisionPorCanje,
                cuposLote,
                aforoOcioso,
                margenUnitarioNeto,
                puntoEquilibrio,
                utilidad80,
                utilidad100,
                ahorroEstudiantes,
                veredicto);
    }

    public SimulacionRentabilidad simularParaCampania(CampaniaDrop campania, int aforoOcioso, double costosFijosHoraValle) {
        return simularRentabilidad(
                campania.getCostoUnitario(),
                campania.getPrecioNormal(),
                campania.getPorcentajeDescuento(),
                campania.getLote().getCapacidadMaxima(),
                aforoOcioso,
                costosFijosHoraValle,
                COMISION_PLATAFORMA_DEFAULT);
    }

    /**
     * Genera el ranking mensual de usuarios VIP ordenado por reputación y asistencias usando QuickSort.
     */
    public List<EstudianteUsuario> obtenerRankingVIP(List<EstudianteUsuario> estudiantes) {
        List<EstudianteUsuario> ranking = new ArrayList<>(estudiantes);
        OrdenamientoUtil.quickSort(
                ranking,
                Comparator.comparingInt(EstudianteUsuario::getPuntajeReputacion)
                        .thenComparingInt(EstudianteUsuario::getAsistenciasTotales)
                        .reversed()
                        .thenComparing(EstudianteUsuario::getNombre));
        return ranking;
    }
}
