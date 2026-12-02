package com.quitodrop.tests;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.CategoriaDrop;
import com.quitodrop.model.ComercioOrganizador;
import com.quitodrop.model.EstadoPase;
import com.quitodrop.model.EstudianteUsuario;
import com.quitodrop.model.GrafoSectorQuito;
import com.quitodrop.model.GrafoSectorQuito.RutaOptima;
import com.quitodrop.model.NodoUbicacion;
import com.quitodrop.model.NodoUbicacion.TipoNodo;
import com.quitodrop.model.PaseQR;
import com.quitodrop.service.CatalogoService.CriterioOrden;
import com.quitodrop.service.QuitoDropFacade;
import com.quitodrop.service.RecomendadorRutasService.SugerenciaPlanCruzado;
import com.quitodrop.service.ReputacionRentabilidadService.SimulacionRentabilidad;
import com.quitodrop.service.ReservasWaitlistService;
import com.quitodrop.service.ReservasWaitlistService.ResultadoReserva;
import com.quitodrop.service.ReservasWaitlistService.ResultadoValidacionQR;
import com.quitodrop.structures.ArbolBST;
import com.quitodrop.structures.ColaPrioridadMaxHeap;
import com.quitodrop.structures.OrdenamientoUtil;
import com.quitodrop.structures.TablaHash;
import com.quitodrop.ui.ImagenesDrop;
import com.quitodrop.ui.MapaGrafoPanel;
import com.quitodrop.ui.QrVisualPanel;
import com.quitodrop.ui.QuitoDropFrame;
import com.quitodrop.ui.VerificacionPanel;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Suite de pruebas unitarias y de integración sin dependencias externas.
 * Verifica las 5 estructuras de datos y todas las reglas de negocio de QuitoDrop (Eventos).
 */
public class PruebasSistema {

    private static int pruebasPasadas = 0;

    public static void main(String[] args) {
        System.out.println("=== Ejecutando Pruebas QuitoDrop Eventos (Programación III) ===");

        probarTablaHash();
        probarMaxHeapYWaitlist();
        probarArbolBSTYMergeSort();
        probarReglasDeNegocioYTraslapeHorario();
        probarValidacionQRO1();
        probarGrafoDijkstraBFS();
        probarReputacionYSimuladorRentabilidad();
        probarFacadeCompleto();
        probarComponentesVisuales();

        System.out.println("\nTODAS LAS PRUEBAS PASARON EXITOSAMENTE (" + pruebasPasadas + " aserciones verificadas).");
    }

    private static void probarTablaHash() {
        TablaHash<String, Integer> tabla = new TablaHash<>(4);
        for (int i = 0; i < 50; i++) {
            tabla.poner("QD-" + i, i * 10);
        }
        afirmar(tabla.tamanio() == 50, "TablaHash debe contener 50 elementos tras redimensionar");
        afirmar(tabla.obtener("QD-25") == 250, "TablaHash debe recuperar QD-25 correctamente");
        afirmar(tabla.eliminar("QD-25") == 250, "TablaHash debe eliminar QD-25");
        afirmar(!tabla.contieneClave("QD-25"), "TablaHash no debe contener QD-25 tras eliminar");
    }

    private static void probarMaxHeapYWaitlist() {
        ColaPrioridadMaxHeap<Integer> heap = new ColaPrioridadMaxHeap<>(Integer::compareTo);
        heap.insertar(50);
        heap.insertar(130);
        heap.insertar(90);
        heap.insertar(110);
        afirmar(heap.extraerMaximo() == 130, "MaxHeap debe extraer primero 130");
        afirmar(heap.extraerMaximo() == 110, "MaxHeap debe extraer segundo 110");
        afirmar(heap.extraerMaximo() == 90, "MaxHeap debe extraer tercero 90");
        afirmar(heap.extraerMaximo() == 50, "MaxHeap debe extraer cuarto 50");
    }

    private static void probarArbolBSTYMergeSort() {
        ArbolBST<Double, String> bst = new ArbolBST<>();
        bst.insertar(4.50, "Evento A");
        bst.insertar(0.00, "Evento B");
        bst.insertar(10.00, "Evento C");
        bst.insertar(3.50, "Evento D");

        List<String> rango = bst.buscarEnRango(3.00, 5.00);
        afirmar(rango.size() == 2 && rango.contains("Evento A") && rango.contains("Evento D"),
                "ArbolBST debe encontrar exactamente 2 eventos en [3.00, 5.00]");

        List<Integer> nums = new ArrayList<>(List.of(42, 7, 19, 3, 25, 11));
        OrdenamientoUtil.mergeSort(nums, Comparator.naturalOrder());
        afirmar(nums.equals(List.of(3, 7, 11, 19, 25, 42)), "MergeSort debe ordenar ascendentemente");

        List<Double> precios = new ArrayList<>(List.of(0.0, 3.0, 4.2, 5.5, 10.0));
        List<Double> enRangoBinario = OrdenamientoUtil.busquedaBinariaRango(precios, 3.0, 5.5, d -> d);
        afirmar(enRangoBinario.equals(List.of(3.0, 4.2, 5.5)), "Búsqueda binaria de rango debe retornar [3.0, 4.2, 5.5]");
    }

    private static void probarReglasDeNegocioYTraslapeHorario() {
        LocalDateTime ahora = LocalDateTime.now();
        ComercioOrganizador org = new ComercioOrganizador(
                "O1", "Teatro Prueba", "t@test.ec", "N_CCE", "Teatro", true, "Centro", 300);

        boolean falloCupos = false;
        try {
            new CampaniaDrop("D_ERR1", "Inválido", "Desc", org, CategoriaDrop.TEATRO, 10.0, 2.0, 20, 4, ahora, ahora.plusHours(1), 45);
        } catch (IllegalArgumentException ex) {
            falloCupos = true;
        }
        afirmar(falloCupos, "No debe permitir eventos con menos de 5 cupos iniciales");

        boolean falloDescuento = false;
        try {
            new CampaniaDrop("D_ERR2", "Inválido", "Desc", org, CategoriaDrop.TEATRO, 10.0, 2.0, 10, 10, ahora, ahora.plusHours(1), 45);
        } catch (IllegalArgumentException ex) {
            falloDescuento = true;
        }
        afirmar(falloDescuento, "No debe permitir eventos pagos con descuento menor a 15%");

        CampaniaDrop e1 = new CampaniaDrop("E1", "Concierto 1", "Desc", org, CategoriaDrop.MUSICA, 0.0, 0.0, 0, 5, ahora.minusMinutes(5), ahora.plusMinutes(40), 45);
        CampaniaDrop e2 = new CampaniaDrop("E2", "Obra 2", "Desc", org, CategoriaDrop.TEATRO, 8.0, 2.5, 25, 5, ahora.minusMinutes(2), ahora.plusMinutes(50), 45);
        afirmar(e1.esGratuito(), "Evento con precio $0.00 debe reconocerse como gratuito");

        EstudianteUsuario est = new EstudianteUsuario("U1", "Ana", "ana@udla.ec", "N_CCE", "4to");
        ReservasWaitlistService reservas = new ReservasWaitlistService();

        ResultadoReserva r1 = reservas.reclamarCupo(est, e1, ahora);
        afirmar(r1.isExito() && r1.isAsignadoDirecto(), "Primer pase de evento debe asignarse directamente");

        ResultadoReserva r2 = reservas.reclamarCupo(est, e2, ahora);
        afirmar(!r2.isExito(), "Debe impedir reclamar dos entradas simultáneas en la misma franja horaria");
    }

    private static void probarValidacionQRO1() {
        LocalDateTime ahora = LocalDateTime.now();
        ComercioOrganizador org = new ComercioOrganizador(
                "O1", "Teatro Sucre", "t@test.ec", "N_SUCRE", "Teatro", true, "Centro", 500);
        CampaniaDrop evento = new CampaniaDrop("D1", "Obra Estelar", "Desc", org, CategoriaDrop.TEATRO, 10.0, 2.5, 20, 5, ahora.minusMinutes(2), ahora.plusMinutes(40), 45);

        ReservasWaitlistService reservas = new ReservasWaitlistService();
        EstudianteUsuario est1 = new EstudianteUsuario("E1", "Carlos", "c@udla.ec", "N_SUCRE", "2do");
        EstudianteUsuario est2 = new EstudianteUsuario("E2", "María", "m@udla.ec", "N_SUCRE", "5to");
        est2.registrarAsistencia(2.0);

        PaseQR pase1 = reservas.reclamarCupo(est1, evento, ahora).getPaseGenerado();
        for (int i = 3; i <= 6; i++) {
            reservas.reclamarCupo(new EstudianteUsuario("E" + i, "Asis" + i, "e@udla.ec", "N_SUCRE", "1ro"), evento, ahora);
        }
        afirmar(evento.getLote().estaAgotado(), "Lote de 5 cupos debe estar agotado");

        ResultadoReserva wait = reservas.reclamarCupo(est2, evento, ahora);
        afirmar(wait.isEncoladoWaitlist() && wait.getPosicionWaitlist() == 1, "est2 debe ser #1 en Waitlist");

        PaseQR promovido = reservas.cancelarYPromover(pase1.getToken(), ahora);
        afirmar(promovido != null && promovido.getEstudiante().getId().equals("E2"),
                "Cancelación debe promover automáticamente desde Max-Heap a est2");

        ResultadoValidacionQR v1 = reservas.validarYCanjearQR(promovido.getToken(), ahora);
        afirmar(v1.isValido() && promovido.getEstado() == EstadoPase.CANJEADO, "QR promovido debe validarse como CANJEADO");

        ResultadoValidacionQR v2 = reservas.validarYCanjearQR(promovido.getToken(), ahora);
        afirmar(!v2.isValido(), "No se debe permitir escanear dos veces el mismo QR");
    }

    private static void probarGrafoDijkstraBFS() {
        GrafoSectorQuito grafo = new GrafoSectorQuito();
        grafo.agregarNodo(new NodoUbicacion("A", "UDLA", "Granados", TipoNodo.CAMPUS, 0.1, 0.1));
        grafo.agregarNodo(new NodoUbicacion("B", "CCE", "Mariscal", TipoNodo.ESCENARIO, 0.4, 0.2));
        grafo.agregarNodo(new NodoUbicacion("C", "Teatro Sucre", "Centro", TipoNodo.TEATRO, 0.8, 0.5));

        grafo.conectarBidireccional("A", "B", 2000, 8);
        grafo.conectarBidireccional("B", "C", 2200, 9);
        grafo.conectarBidireccional("A", "C", 6500, 26);

        RutaOptima ruta = grafo.calcularCaminoMinimo("A", "C");
        afirmar(ruta.isAlcanzable() && ruta.getTiempoTotalMinutos() == 17,
                "Dijkstra debe elegir A -> B -> C (17 min) en lugar de A -> C (26 min)");
        afirmar(grafo.buscarPorRadioBFS("A", 1).size() == 2, "BFS a 1 salto desde A debe hallar 2 vecinos");
    }

    private static void probarReputacionYSimuladorRentabilidad() {
        LocalDateTime ahora = LocalDateTime.now();
        EstudianteUsuario est = new EstudianteUsuario("E9", "Infractor", "inf@udla.ec", "N_CCE", "3ro");
        est.registrarInasistencia(ahora);
        afirmar(!est.estaDegradado(ahora), "1 inasistencia no degrada aún por 7 días");
        est.registrarInasistencia(ahora);
        afirmar(est.estaDegradado(ahora), "2 inasistencias consecutivas deben degradar prioridad por 7 días");
        afirmar(est.getPrioridadEfectiva(ahora) < est.getPuntajeReputacion(), "Prioridad efectiva debe degradarse");

        QuitoDropFacade facade = new QuitoDropFacade();
        SimulacionRentabilidad sim = facade.getReputacionService()
                .simularRentabilidad(2.50, 10.00, 35, 15, 20, 18.0, 0.50);
        afirmar(sim.getPuntoEquilibrioCanjes() > 0 && sim.getPuntoEquilibrioCanjes() < 15,
                "Simulador debe calcular punto de equilibrio menor a 15 entradas");
    }

    private static void probarFacadeCompleto() {
        QuitoDropFacade facade = new QuitoDropFacade();
        LocalDateTime ahora = LocalDateTime.now();
        List<CampaniaDrop> ordenadas = facade.getCatalogoService().buscarYOrdenar(
                null, 0, 20.0, CriterioOrden.MENOR_PRECIO,
                "N_UDLA_GRANADOS", facade.getGrafo(), ahora);
        afirmar(ordenadas.size() >= 10, "Facade debe cargar 10 eventos reales de Quito en el catálogo");

        CampaniaDrop evento = facade.getCatalogoService().buscarPorId("DROP-01");
        List<SugerenciaPlanCruzado> circuito = facade.getRutasService().recomendarPlanCruzado(
                evento, facade.getCatalogoService().obtenerTodas(), 4, ahora);
        afirmar(!circuito.isEmpty(), "Circuito Multi-Evento desde DROP-01 (Quitofest) debe sugerir eventos cercanos alcanzables");
    }

    private static void probarComponentesVisuales() {
        ImagenesDrop.limpiarCache();
        QuitoDropFacade facade = new QuitoDropFacade();

        QrVisualPanel qr = new QrVisualPanel("QD-1001", 120);
        qr.setSize(120, 120);
        BufferedImage imgQr = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gQr = imgQr.createGraphics();
        qr.paint(gQr);
        gQr.dispose();
        afirmar(qr.getWidth() == 120, "QrVisualPanel debe renderizarse sin errores");

        MapaGrafoPanel mapa = new MapaGrafoPanel(facade.getGrafo());
        mapa.setSize(640, 400);
        mapa.actualizarVista(
                facade.getGrafo(),
                facade.getRutasService().calcularRuta("N_UDLA_GRANADOS", "N_CCE"),
                facade.getRutasService().buscarNodosCercanosBFS("N_UDLA_GRANADOS", 2),
                "N_UDLA_GRANADOS",
                "N_CCE");
        BufferedImage imgMapa = new BufferedImage(640, 400, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gMapa = imgMapa.createGraphics();
        mapa.paint(gMapa);
        gMapa.dispose();
        afirmar(mapa.getWidth() == 640, "MapaGrafoPanel debe dibujar recintos, aristas y ruta Dijkstra sin errores");

        VerificacionPanel vfPanel = new VerificacionPanel(facade);
        afirmar(vfPanel.getComponentCount() > 0, "VerificacionPanel debe ejecutar casos VF01-VF06 sin errores");

        for (int i = 1; i <= 10; i++) {
            String dropId = String.format("DROP-%02d", i);
            afirmar(ImagenesDrop.obtenerImagen(dropId, CategoriaDrop.MUSICA) != null,
                    "Debe cargar fotografía real de evento para " + dropId);
        }

        if (!GraphicsEnvironment.isHeadless()) {
            try {
                SwingUtilities.invokeAndWait(() -> {
                    QuitoDropFrame frame = new QuitoDropFrame(facade);
                    afirmar(frame.getTitle().contains("QuitoDrop"), "QuitoDropFrame debe construirse correctamente");
                    frame.dispose();
                });
            } catch (Exception ex) {
                throw new AssertionError("Error construyendo QuitoDropFrame: " + ex.getMessage(), ex);
            }
        }
    }

    private static void afirmar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("FALLO EN PRUEBA: " + descripcion);
        }
        pruebasPasadas++;
        System.out.println("  [OK] " + descripcion);
    }
}
