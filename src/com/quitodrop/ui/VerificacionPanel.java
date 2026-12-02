package com.quitodrop.ui;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.CategoriaDrop;
import com.quitodrop.model.ComercioOrganizador;
import com.quitodrop.model.EstudianteUsuario;
import com.quitodrop.model.GrafoSectorQuito.RutaOptima;
import com.quitodrop.model.PaseQR;
import com.quitodrop.service.QuitoDropFacade;
import com.quitodrop.service.RecomendadorRutasService.SugerenciaPlanCruzado;
import com.quitodrop.service.ReservasWaitlistService;
import com.quitodrop.service.ReservasWaitlistService.ResultadoReserva;
import com.quitodrop.service.ReservasWaitlistService.ResultadoValidacionQR;
import com.quitodrop.ui.TemaQuitoDrop.PanelTarjeta;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Panel interactivo para la demostración técnica de Progreso 2 (ISWZ2102).
 * Ejecuta en vivo los casos VF01-VF06 (normal, error/inexistente y límite)
 * e indica exactamente en qué clase/método del código está implementada cada estructura.
 */
public class VerificacionPanel extends JPanel {

    private final DefaultTableModel modeloVF;
    private final JTable tablaVF;
    private final JTextArea txtCodigoGuia;

    public VerificacionPanel(QuitoDropFacade facade) {
        setLayout(new BorderLayout(14, 14));
        setBackground(TemaQuitoDrop.FONDO_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        PanelTarjeta top = new PanelTarjeta();
        top.setLayout(new BorderLayout(10, 8));

        JLabel lblTitulo = new JLabel(
                "<html><b>Registro de Verificación Funcional (Progreso 2 · ISWZ2102)</b><br>"
                        + "<span style='color:#646A82'>Ejecuta en vivo casos normales, de error/dato inexistente y casos límite sobre las estructuras reales.</span></html>");
        lblTitulo.setFont(TemaQuitoDrop.FUENTE_NORMAL);

        JButton btnEjecutar = TemaQuitoDrop.botonPrimario("Ejecutar Todos los Casos (VF01 - VF06)");
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnEjecutar);

        top.add(lblTitulo, BorderLayout.CENTER);
        top.add(acciones, BorderLayout.EAST);

        modeloVF = new DefaultTableModel(
                new Object[]{"Caso", "Tipo", "Funcionalidad / Algoritmo", "Entrada", "Resultado Esperado", "Resultado Obtenido", "Cumple"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVF = new JTable(modeloVF);
        tablaVF.setRowHeight(28);
        tablaVF.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
        tablaVF.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaVF.getColumnModel().getColumn(1).setPreferredWidth(85);
        tablaVF.getColumnModel().getColumn(6).setPreferredWidth(60);

        PanelTarjeta panelTabla = new PanelTarjeta();
        panelTabla.setLayout(new BorderLayout(6, 6));
        panelTabla.add(new JScrollPane(tablaVF), BorderLayout.CENTER);

        PanelTarjeta panelGuia = new PanelTarjeta();
        panelGuia.setLayout(new BorderLayout(6, 6));
        txtCodigoGuia = new JTextArea(8, 40);
        txtCodigoGuia.setEditable(false);
        txtCodigoGuia.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtCodigoGuia.setText(
                "UBICACIÓN EN EL CÓDIGO PARA LA DEMOSTRACIÓN EN LABORATORIO:\n"
                        + "• TablaHash<K, V> (Validación QR O(1)): src/com/quitodrop/structures/TablaHash.java  ->  ReservasWaitlistService.validarYCanjearQR()\n"
                        + "• ColaPrioridadMaxHeap<T> (Smart Waitlist O(log n)): src/com/quitodrop/structures/ColaPrioridadMaxHeap.java  ->  LoteBeneficio.promoverSiguienteDeWaitlist()\n"
                        + "• ArbolBST<K, V> (Filtro por presupuesto): src/com/quitodrop/structures/ArbolBST.java  ->  CatalogoService.buscarYOrdenar()\n"
                        + "• MergeSort & QuickSort O(n log n): src/com/quitodrop/structures/OrdenamientoUtil.java  ->  CatalogoService / ReputacionRentabilidadService\n"
                        + "• GrafoSectorQuito (Dijkstra O((V+E) log V) y BFS): src/com/quitodrop/model/GrafoSectorQuito.java  ->  RecomendadorRutasService.recomendarPlanCruzado()");
        panelGuia.add(new JLabel("Mapa rápido de código fuente (para explicar en laboratorio)"), BorderLayout.NORTH);
        panelGuia.add(new JScrollPane(txtCodigoGuia), BorderLayout.CENTER);

        btnEjecutar.addActionListener(e -> ejecutarCasosEnVivo(facade));

        add(top, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);
        add(panelGuia, BorderLayout.SOUTH);

        ejecutarCasosEnVivo(facade);
    }

    public final void ejecutarCasosEnVivo(QuitoDropFacade facade) {
        modeloVF.setRowCount(0);
        LocalDateTime ahora = LocalDateTime.now();

        // VF01: Caso normal - Asignación VIP y validación QR O(1) en TablaHash
        ReservasWaitlistService srvPrueba = new ReservasWaitlistService();
        ComercioOrganizador com = new ComercioOrganizador("C-VF", "Café Prueba", "c@udla.ec", "N_UDLA_GRANADOS", "Café", false, "Granados", 20);
        CampaniaDrop camp = new CampaniaDrop("D-VF1", "Capuccino VF", "Prueba normal", com, CategoriaDrop.CAFE, 5.0, 1.5, 20, 5, ahora.minusMinutes(2), ahora.plusMinutes(40), 45);
        EstudianteUsuario est1 = new EstudianteUsuario("E-VF1", "Camila Prueba", "c@udla.ec", "N_UDLA_GRANADOS", "4to");
        ResultadoReserva r1 = srvPrueba.reclamarCupo(est1, camp, ahora);
        ResultadoValidacionQR v1 = srvPrueba.validarYCanjearQR(r1.getPaseGenerado().getToken(), ahora);
        modeloVF.addRow(new Object[]{
                "VF01", "Normal", "Reserva VIP + Validación QR O(1) (TablaHash)",
                "Token " + r1.getPaseGenerado().getToken(),
                "Pase VÁLIDO y estado CANJEADO",
                v1.isValido() ? "VÁLIDO -> CANJEADO" : "Error",
                v1.isValido() ? "Sí" : "No"
        });

        // VF02: Caso error / dato inexistente - Token inexistente y doble escaneo
        ResultadoValidacionQR vErr = srvPrueba.validarYCanjearQR("QD-NOEXISTE", ahora);
        ResultadoValidacionQR vDup = srvPrueba.validarYCanjearQR(r1.getPaseGenerado().getToken(), ahora);
        boolean okVF02 = !vErr.isValido() && !vDup.isValido();
        modeloVF.addRow(new Object[]{
                "VF02", "Error / Inexistente", "Validación QR inexistente y doble canje",
                "QD-NOEXISTE y re-escaneo " + r1.getPaseGenerado().getToken(),
                "Rechazo controlado en O(1)",
                "Rechazados: " + (!vErr.isValido()) + " / " + (!vDup.isValido()),
                okVF02 ? "Sí" : "No"
        });

        // VF03: Caso límite - Publicación con K < 5 cupos o descuento < 15%
        boolean rechazoLimite = false;
        try {
            new CampaniaDrop("D-ERR", "Inválido", "Límite", com, CategoriaDrop.CAFE, 5.0, 1.5, 10, 3, ahora, ahora.plusMinutes(30), 45);
        } catch (IllegalArgumentException ex) {
            rechazoLimite = true;
        }
        modeloVF.addRow(new Object[]{
                "VF03", "Límite", "Validación reglas negocio (K>=5, desc>=15%)",
                "cupos=3, descuento=10%",
                "IllegalArgumentException controlada",
                rechazoLimite ? "Excepción capturada correctamente" : "Permitió creación",
                rechazoLimite ? "Sí" : "No"
        });

        // VF04: Caso normal/prioridad - Max-Heap promueve al de mayor reputación
        CampaniaDrop campW = new CampaniaDrop("D-VF4", "Sushi VF", "Waitlist", com, CategoriaDrop.COMIDA_RAPIDA, 8.0, 3.0, 30, 5, ahora.minusMinutes(2), ahora.plusMinutes(40), 45);
        PaseQR paseCancelable = srvPrueba.reclamarCupo(new EstudianteUsuario("E-A", "Titular", "t@udla.ec", "N1", "1ro"), campW, ahora).getPaseGenerado();
        for (int i = 0; i < 4; i++) {
            srvPrueba.reclamarCupo(new EstudianteUsuario("E-B" + i, "Est" + i, "e@udla.ec", "N1", "1ro"), campW, ahora);
        }
        EstudianteUsuario bajaRep = new EstudianteUsuario("E-BAJA", "BajaRep", "b@udla.ec", "N1", "2do");
        bajaRep.registrarInasistencia(ahora); // 75 pts
        EstudianteUsuario altaRep = new EstudianteUsuario("E-ALTA", "AltaRep", "a@udla.ec", "N1", "5to");
        altaRep.registrarAsistencia(2.0); // 110 pts
        srvPrueba.reclamarCupo(bajaRep, campW, ahora);
        srvPrueba.reclamarCupo(altaRep, campW, ahora);
        PaseQR promovido = srvPrueba.cancelarYPromover(paseCancelable.getToken(), ahora);
        boolean okVF04 = promovido != null && promovido.getEstudiante().getId().equals("E-ALTA");
        modeloVF.addRow(new Object[]{
                "VF04", "Prioridad (Heap)", "Smart Waitlist Dequeue & Promote (Max-Heap)",
                "BajaRep(75) vs AltaRep(110) + cancelación",
                "Promueve a AltaRep primero",
                promovido != null ? "Promovido: " + promovido.getEstudiante().getNombre() : "Nulo",
                okVF04 ? "Sí" : "No"
        });

        // VF05: Caso algorítmico - Dijkstra y Plan Cruzado en GrafoSectorQuito
        RutaOptima ruta = facade.getRutasService().calcularRuta("N_UDLA_GRANADOS", "N_UDLA_ARENA");
        CampaniaDrop evento = facade.getCatalogoService().buscarPorId("DROP-05");
        List<SugerenciaPlanCruzado> cruzado = facade.getRutasService().recomendarPlanCruzado(
                evento, facade.getCatalogoService().obtenerTodas(), 4, ahora);
        boolean okVF05 = ruta.isAlcanzable() && !cruzado.isEmpty();
        modeloVF.addRow(new Object[]{
                "VF05", "Grafo (Dijkstra/BFS)", "Camino mínimo + Plan Cruzado Evento→Comida",
                "UDLA Granados → UDLA Arena + DROP-05",
                "Ruta óptima y >=1 local alcanzable a tiempo",
                "ETA " + ruta.getTiempoTotalMinutos() + " min (" + cruzado.size() + " sugerencias)",
                okVF05 ? "Sí" : "No"
        });

        // VF06: Caso límite - Bloqueo de reserva simultánea en franja horaria traslapada
        CampaniaDrop campSolapada = new CampaniaDrop("D-VF6", "Almuerzo VF", "Solape", com, CategoriaDrop.COMIDA_SALUDABLE, 6.0, 2.0, 25, 5, ahora.minusMinutes(1), ahora.plusMinutes(45), 45);
        ResultadoReserva rSolape = srvPrueba.reclamarCupo(altaRep, campSolapada, ahora);
        modeloVF.addRow(new Object[]{
                "VF06", "Límite / Regla", "Restricción: sin 2 cupos simultáneos",
                "AltaRep ya tiene pase en franja traslapada",
                "Reserva rechazada por conflicto horario",
                !rSolape.isExito() ? "Rechazada: conflicto de horario" : "Aceptada",
                !rSolape.isExito() ? "Sí" : "No"
        });
    }
}
