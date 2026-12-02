package com.quitodrop.service;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.EstadoCampania;
import com.quitodrop.model.EstadoPase;
import com.quitodrop.model.EstudianteUsuario;
import com.quitodrop.model.LoteBeneficio;
import com.quitodrop.model.PaseQR;
import com.quitodrop.model.SolicitudWaitlist;
import com.quitodrop.structures.TablaHash;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Módulos 2 y 3:
 * - Asignación atómica de "Los K Primeros" (por defecto K=15) y Smart Waitlist (Max-Heap).
 * - Generación de tokens únicos y validación instantánea O(1) de pases QR en TablaHash.
 */
public class ReservasWaitlistService {

    public static class ResultadoReserva {
        private final boolean exito;
        private final boolean asignadoDirecto;
        private final boolean encoladoWaitlist;
        private final int posicionWaitlist;
        private final PaseQR paseGenerado;
        private final String mensaje;

        private ResultadoReserva(
                boolean exito,
                boolean asignadoDirecto,
                boolean encoladoWaitlist,
                int posicionWaitlist,
                PaseQR paseGenerado,
                String mensaje) {
            this.exito = exito;
            this.asignadoDirecto = asignadoDirecto;
            this.encoladoWaitlist = encoladoWaitlist;
            this.posicionWaitlist = posicionWaitlist;
            this.paseGenerado = paseGenerado;
            this.mensaje = mensaje;
        }

        public static ResultadoReserva directo(PaseQR pase, String mensaje) {
            return new ResultadoReserva(true, true, false, 0, pase, mensaje);
        }

        public static ResultadoReserva waitlist(int posicion, String mensaje) {
            return new ResultadoReserva(true, false, true, posicion, null, mensaje);
        }

        public static ResultadoReserva rechazado(String mensaje) {
            return new ResultadoReserva(false, false, false, -1, null, mensaje);
        }

        public boolean isExito() {
            return exito;
        }

        public boolean isAsignadoDirecto() {
            return asignadoDirecto;
        }

        public boolean isEncoladoWaitlist() {
            return encoladoWaitlist;
        }

        public int getPosicionWaitlist() {
            return posicionWaitlist;
        }

        public PaseQR getPaseGenerado() {
            return paseGenerado;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

    public static class ResultadoValidacionQR {
        private final boolean valido;
        private final PaseQR pase;
        private final String mensaje;

        public ResultadoValidacionQR(boolean valido, PaseQR pase, String mensaje) {
            this.valido = valido;
            this.pase = pase;
            this.mensaje = mensaje;
        }

        public boolean isValido() {
            return valido;
        }

        public PaseQR getPase() {
            return pase;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

    private final TablaHash<String, PaseQR> registroQRs;
    private final AtomicInteger secuenciaToken;

    public ReservasWaitlistService() {
        this.registroQRs = new TablaHash<>();
        this.secuenciaToken = new AtomicInteger(1000);
    }

    /**
     * Adjudica uno de los K cupos prioritarios en O(1) o encola al estudiante en el Max-Heap.
     */
    public ResultadoReserva reclamarCupo(EstudianteUsuario estudiante, CampaniaDrop campania, LocalDateTime ahora) {
        if (estudiante == null || campania == null) {
            return ResultadoReserva.rechazado("Datos inválidos para realizar la reserva.");
        }
        campania.actualizarEstado(ahora);

        if (estudiante.estaBloqueado(ahora)) {
            return ResultadoReserva.rechazado(
                    "Cuenta suspendida temporalmente por 3 inasistencias consecutivas.");
        }
        if (campania.getEstado() == EstadoCampania.FINALIZADA) {
            return ResultadoReserva.rechazado("Esta campaña ya finalizó.");
        }
        if (campania.getEstado() == EstadoCampania.PROXIMA) {
            return ResultadoReserva.rechazado("Esta campaña aún no inicia.");
        }

        LoteBeneficio lote = campania.getLote();
        if (lote.tienePaseActivo(estudiante.getId())) {
            return ResultadoReserva.rechazado("Ya tienes un pase asignado o canjeado para este drop.");
        }
        if (lote.estaEnWaitlist(estudiante.getId())) {
            int pos = lote.obtenerPosicionEnWaitlist(estudiante.getId());
            return ResultadoReserva.rechazado("Ya estás en la lista de espera (posición #" + pos + ").");
        }

        // Restricción del informe: un usuario no puede reclamar dos cupos simultáneos en la misma franja horaria
        for (PaseQR paseExistente : obtenerPasesDeEstudiante(estudiante.getId())) {
            if (paseExistente.getEstado() == EstadoPase.ACTIVO
                    && paseExistente.getCampania().seTraslapaCon(campania)) {
                return ResultadoReserva.rechazado(
                        "Conflicto de horario: ya tienes un pase activo en esta franja (" +
                        paseExistente.getCampania().getTitulo() + ").");
            }
        }

        // Caso 1: Cupo disponible en "Los K Primeros" -> Asignación O(1)
        if (!lote.estaAgotado()) {
            int numeroCupo = lote.getCuposOcupados() + 1;
            PaseQR pase = emitirPase(estudiante, campania, numeroCupo, ahora);
            lote.agregarGanador(pase);
            campania.actualizarEstado(ahora);
            return ResultadoReserva.directo(
                    pase,
                    "¡Pase asegurado! Conseguiste el cupo #" + numeroCupo + " de " + lote.getCapacidadMaxima()
                            + ". Código QR: " + pase.getToken());
        }

        // Caso 2: Cupos llenos -> Smart Waitlist (Max-Heap) en O(log n)
        int prioridad = estudiante.getPrioridadEfectiva(ahora);
        SolicitudWaitlist solicitud = new SolicitudWaitlist(
                estudiante,
                campania.getId(),
                prioridad,
                System.nanoTime());
        lote.encolarWaitlist(solicitud);
        int posicion = lote.obtenerPosicionEnWaitlist(estudiante.getId());
        String avisoDegradado = estudiante.estaDegradado(ahora)
                ? " (Prioridad reducida por inasistencias recientes)"
                : "";
        return ResultadoReserva.waitlist(
                posicion,
                "Cupos agotados. Ingresaste a la Smart Waitlist en posición #" + posicion + avisoDegradado + ".");
    }

    /**
     * Cancela un pase activo y ejecuta Dequeue & Promote automático desde el Max-Heap.
     */
    public PaseQR cancelarYPromover(String token, LocalDateTime ahora) {
        PaseQR pase = registroQRs.obtener(normalizarToken(token));
        if (pase == null || pase.getEstado() != EstadoPase.ACTIVO) {
            return null;
        }
        pase.setEstado(EstadoPase.CANCELADO);
        CampaniaDrop campania = pase.getCampania();
        LoteBeneficio lote = campania.getLote();
        lote.removerGanador(pase);

        PaseQR promovido = promoverSiguiente(campania, pase.getNumeroCupo(), ahora);
        campania.actualizarEstado(ahora);
        return promovido;
    }

    /**
     * Simula o registra que el titular de un pase no asistió a tiempo:
     * aplica penalización al usuario infractor y reasigna el cupo a la lista de espera.
     */
    public PaseQR registrarInasistenciaYPromover(String token, LocalDateTime ahora) {
        PaseQR pase = registroQRs.obtener(normalizarToken(token));
        if (pase == null || pase.getEstado() != EstadoPase.ACTIVO) {
            return null;
        }
        pase.setEstado(EstadoPase.EXPIRADO);
        pase.getEstudiante().registrarInasistencia(ahora);

        CampaniaDrop campania = pase.getCampania();
        campania.getLote().removerGanador(pase);
        PaseQR promovido = promoverSiguiente(campania, pase.getNumeroCupo(), ahora);
        campania.actualizarEstado(ahora);
        return promovido;
    }

    /**
     * Módulo 3: Validación instantánea de QR en caja en tiempo O(1) mediante TablaHash.
     */
    public ResultadoValidacionQR validarYCanjearQR(String tokenIngresado, LocalDateTime ahora) {
        String token = normalizarToken(tokenIngresado);
        if (token.isEmpty()) {
            return new ResultadoValidacionQR(false, null, "Ingresa un código QR (ej. QD-1001).");
        }
        PaseQR pase = registroQRs.obtener(token);
        if (pase == null) {
            return new ResultadoValidacionQR(false, null, "Código no encontrado en la Tabla Hash: " + token);
        }
        if (pase.getEstado() == EstadoPase.CANJEADO) {
            return new ResultadoValidacionQR(false, pase, "Este pase ya fue escaneado y canjeado anteriormente.");
        }
        if (pase.getEstado() == EstadoPase.CANCELADO) {
            return new ResultadoValidacionQR(false, pase, "Este pase fue cancelado por el estudiante.");
        }
        if (pase.getEstado() == EstadoPase.EXPIRADO || pase.estaExpirado(ahora)) {
            pase.setEstado(EstadoPase.EXPIRADO);
            return new ResultadoValidacionQR(false, pase, "El pase expiró fuera de la ventana de redención.");
        }

        pase.marcarCanjeado(ahora);
        pase.getCampania().getComercio().incrementarCanjes();
        pase.getEstudiante().registrarAsistencia(pase.getCampania().getAhorroPorPase());

        String detalleCobro = pase.getCampania().esGratuito()
                ? "Acceso gratuito con pase QR"
                : "Cobra $" + String.format("%.2f", pase.getCampania().getPrecioConPase());
        return new ResultadoValidacionQR(
                true,
                pase,
                "¡Pase VÁLIDO! Cupo #" + pase.getNumeroCupo() + " de " + pase.getEstudiante().getNombre()
                        + " · " + detalleCobro);
    }

    /**
     * Barrido por lotes de pases cuya ventana de redención ya venció.
     */
    public int barridoExpiracionPorLotes(LocalDateTime ahora) {
        int expirados = 0;
        for (PaseQR pase : registroQRs.valores()) {
            if (pase.getEstado() == EstadoPase.ACTIVO && pase.estaExpirado(ahora)) {
                registrarInasistenciaYPromover(pase.getToken(), ahora);
                expirados++;
            }
        }
        return expirados;
    }

    public List<PaseQR> obtenerPasesDeEstudiante(String estudianteId) {
        List<PaseQR> resultado = new ArrayList<>();
        for (PaseQR pase : registroQRs.valores()) {
            if (pase.getEstudiante().getId().equals(estudianteId)) {
                resultado.add(pase);
            }
        }
        return resultado;
    }

    public List<PaseQR> obtenerTodosLosPases() {
        return registroQRs.valores();
    }

    public int cantidadTokensEnHash() {
        return registroQRs.tamanio();
    }

    private PaseQR promoverSiguiente(CampaniaDrop campania, int numeroCupoLiberado, LocalDateTime ahora) {
        LoteBeneficio lote = campania.getLote();
        while (!lote.estaAgotado()) {
            SolicitudWaitlist siguiente = lote.promoverSiguienteDeWaitlist();
            if (siguiente == null) {
                return null;
            }
            EstudianteUsuario candidato = siguiente.getEstudiante();
            if (candidato.estaBloqueado(ahora) || lote.tienePaseActivo(candidato.getId())) {
                continue;
            }
            PaseQR nuevoPase = emitirPase(candidato, campania, numeroCupoLiberado, ahora);
            lote.agregarGanador(nuevoPase);
            return nuevoPase;
        }
        return null;
    }

    private PaseQR emitirPase(EstudianteUsuario estudiante, CampaniaDrop campania, int numeroCupo, LocalDateTime ahora) {
        String token = generarTokenUnico(campania.getId(), estudiante.getId());
        LocalDateTime limiteVentana = ahora.plusMinutes(campania.getVentanaRedencionMinutos());
        LocalDateTime expiraEn = limiteVentana.isBefore(campania.getFechaFin())
                ? limiteVentana
                : campania.getFechaFin();

        PaseQR pase = new PaseQR(token, estudiante, campania, numeroCupo, ahora, expiraEn);
        registroQRs.poner(token, pase);
        return pase;
    }

    private String generarTokenUnico(String campaniaId, String estudianteId) {
        int numero = secuenciaToken.incrementAndGet();
        int firma = Math.abs((campaniaId + estudianteId + numero).hashCode()) % 90 + 10;
        String base36 = Integer.toString(numero, 36).toUpperCase();
        String candidato = "QD-" + base36 + firma;
        while (registroQRs.contieneClave(candidato)) {
            numero = secuenciaToken.incrementAndGet();
            candidato = "QD-" + Integer.toString(numero, 36).toUpperCase() + firma;
        }
        return candidato;
    }

    private String normalizarToken(String token) {
        return token == null ? "" : token.trim().toUpperCase();
    }
}
