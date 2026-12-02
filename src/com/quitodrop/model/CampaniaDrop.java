package com.quitodrop.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Representa una campaña relámpago (Flash Drop) publicada por un comercio u organizador.
 */
public class CampaniaDrop {

    public static final int CUPOS_MINIMOS = 5;
    public static final int CUPOS_VIP_ESTANDAR = 15;
    public static final double DESCUENTO_MINIMO = 15.0;
    public static final int VENTANA_REDENCION_DEFAULT_MIN = 45;

    private final String id;
    private final String titulo;
    private final String descripcion;
    private final ComercioOrganizador comercio;
    private final CategoriaDrop categoria;
    private final double precioNormal;
    private final double costoUnitario;
    private final double porcentajeDescuento;
    private final double precioConPase;
    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;
    private final int ventanaRedencionMinutos;
    private final LoteBeneficio lote;
    private EstadoCampania estado;

    public CampaniaDrop(
            String id,
            String titulo,
            String descripcion,
            ComercioOrganizador comercio,
            CategoriaDrop categoria,
            double precioNormal,
            double costoUnitario,
            double porcentajeDescuento,
            int cuposIniciales,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            int ventanaRedencionMinutos) {

        if (cuposIniciales < CUPOS_MINIMOS) {
            throw new IllegalArgumentException(
                    "Regla de negocio: ninguna promoción puede publicarse con menos de " + CUPOS_MINIMOS + " cupos iniciales.");
        }
        if (porcentajeDescuento < DESCUENTO_MINIMO || porcentajeDescuento >= 95.0) {
            throw new IllegalArgumentException(
                    "Regla de negocio: el descuento debe estar entre " + DESCUENTO_MINIMO + "% y 95%.");
        }
        if (precioNormal <= 0) {
            throw new IllegalArgumentException("El precio normal debe ser mayor que cero.");
        }
        if (fechaFin == null || fechaInicio == null || !fechaFin.isAfter(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio.");
        }

        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.comercio = comercio;
        this.categoria = categoria;
        this.precioNormal = precioNormal;
        this.costoUnitario = Math.max(0.1, costoUnitario);
        this.porcentajeDescuento = porcentajeDescuento;
        this.precioConPase = Math.round(precioNormal * (1.0 - porcentajeDescuento / 100.0) * 100.0) / 100.0;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.ventanaRedencionMinutos = ventanaRedencionMinutos > 0 ? ventanaRedencionMinutos : VENTANA_REDENCION_DEFAULT_MIN;
        this.lote = new LoteBeneficio(id, cuposIniciales);
        this.estado = EstadoCampania.PROXIMA;
    }

    public EstadoCampania actualizarEstado(LocalDateTime ahora) {
        if (!ahora.isBefore(fechaFin)) {
            this.estado = EstadoCampania.FINALIZADA;
        } else if (ahora.isBefore(fechaInicio)) {
            this.estado = EstadoCampania.PROXIMA;
        } else if (lote.estaAgotado()) {
            this.estado = EstadoCampania.AGOTADA;
        } else {
            this.estado = EstadoCampania.ACTIVA;
        }
        return this.estado;
    }

    public long minutosRestantes(LocalDateTime ahora) {
        if (!ahora.isBefore(fechaFin)) {
            return 0;
        }
        return Math.max(0, Duration.between(ahora, fechaFin).toMinutes());
    }

    public long segundosRestantes(LocalDateTime ahora) {
        if (!ahora.isBefore(fechaFin)) {
            return 0;
        }
        return Math.max(0, Duration.between(ahora, fechaFin).getSeconds());
    }

    public long segundosHastaInicio(LocalDateTime ahora) {
        if (!ahora.isBefore(fechaInicio)) {
            return 0;
        }
        return Math.max(0, Duration.between(ahora, fechaInicio).getSeconds());
    }

    public boolean seTraslapaCon(CampaniaDrop otra) {
        if (otra == null) {
            return false;
        }
        return this.fechaInicio.isBefore(otra.fechaFin) && otra.fechaInicio.isBefore(this.fechaFin);
    }

    public String getClasificacionUrgencia(LocalDateTime ahora) {
        long min = minutosRestantes(ahora);
        if (estado == EstadoCampania.FINALIZADA) {
            return "Finalizada";
        }
        if (estado == EstadoCampania.PROXIMA) {
            return "Próxima";
        }
        if (lote.estaAgotado()) {
            return "Waitlist";
        }
        if (min <= 20 || lote.getCuposDisponibles() <= 3) {
            return "¡Últimos cupos!";
        }
        return "Disponible";
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public ComercioOrganizador getComercio() {
        return comercio;
    }

    public CategoriaDrop getCategoria() {
        return categoria;
    }

    public double getPrecioNormal() {
        return precioNormal;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public double getPrecioConPase() {
        return precioConPase;
    }

    public double getAhorroPorPase() {
        return Math.round((precioNormal - precioConPase) * 100.0) / 100.0;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public int getVentanaRedencionMinutos() {
        return ventanaRedencionMinutos;
    }

    public LoteBeneficio getLote() {
        return lote;
    }

    public EstadoCampania getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return titulo + " - " + comercio.getNombre() + " (" + (int) porcentajeDescuento + "% OFF)";
    }
}
