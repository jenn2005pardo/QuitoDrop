package com.quitodrop.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Representa un evento cultural, musical, escénico o tradicional con cupos relámpago (Flash Drops).
 */
public class CampaniaDrop {

    public static final int CUPOS_MINIMOS = 5;
    public static final int CUPOS_VIP_ESTANDAR = 15;
    public static final double DESCUENTO_MINIMO = 15.0;
    public static final int VENTANA_REDENCION_DEFAULT_MIN = 45;

    private final String id;
    private final String titulo;
    private final String descripcion;
    private final ComercioOrganizador organizador;
    private final CategoriaDrop categoria;
    private final String horarioEvento;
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
            ComercioOrganizador organizador,
            CategoriaDrop categoria,
            double precioNormal,
            double costoUnitario,
            double porcentajeDescuento,
            int cuposIniciales,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            int ventanaRedencionMinutos) {
        this(id, titulo, descripcion, organizador, categoria, "Este fin de semana · Quito",
                precioNormal, costoUnitario, porcentajeDescuento, cuposIniciales,
                fechaInicio, fechaFin, ventanaRedencionMinutos);
    }

    public CampaniaDrop(
            String id,
            String titulo,
            String descripcion,
            ComercioOrganizador organizador,
            CategoriaDrop categoria,
            String horarioEvento,
            double precioNormal,
            double costoUnitario,
            double porcentajeDescuento,
            int cuposIniciales,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            int ventanaRedencionMinutos) {

        if (cuposIniciales < CUPOS_MINIMOS) {
            throw new IllegalArgumentException(
                    "Regla de negocio: ningún evento puede publicarse con menos de " + CUPOS_MINIMOS + " cupos iniciales.");
        }
        if (precioNormal < 0) {
            throw new IllegalArgumentException("El precio normal no puede ser negativo.");
        }
        if (precioNormal > 0 && (porcentajeDescuento < DESCUENTO_MINIMO || porcentajeDescuento >= 95.0)) {
            throw new IllegalArgumentException(
                    "Regla de negocio: los eventos pagos deben ofrecer un descuento entre "
                            + DESCUENTO_MINIMO + "% y 95% (o ser gratuitos con precio $0.00).");
        }
        if (fechaFin == null || fechaInicio == null || !fechaFin.isAfter(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la fecha de inicio.");
        }

        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.organizador = organizador;
        this.categoria = categoria;
        this.horarioEvento = horarioEvento == null || horarioEvento.isBlank() ? "Este fin de semana · Quito" : horarioEvento;
        this.precioNormal = precioNormal;
        this.costoUnitario = Math.max(0.0, costoUnitario);
        this.porcentajeDescuento = precioNormal == 0 ? 100.0 : porcentajeDescuento;
        this.precioConPase = precioNormal == 0
                ? 0.0
                : Math.round(precioNormal * (1.0 - porcentajeDescuento / 100.0) * 100.0) / 100.0;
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
            return "Finalizado";
        }
        if (estado == EstadoCampania.PROXIMA) {
            return "Próximo";
        }
        if (lote.estaAgotado()) {
            return "Waitlist";
        }
        if (min <= 25 || lote.getCuposDisponibles() <= 3) {
            return "¡Últimos pases!";
        }
        return "Disponible";
    }

    public boolean esGratuito() {
        return precioConPase <= 0.001;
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
        return organizador;
    }

    public CategoriaDrop getCategoria() {
        return categoria;
    }

    public String getHorarioEvento() {
        return horarioEvento;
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
        String etiquetaPrecio = esGratuito() ? "Gratis" : "-" + (int) porcentajeDescuento + "% OFF";
        return titulo + " - " + organizador.getNombre() + " (" + etiquetaPrecio + ")";
    }
}
