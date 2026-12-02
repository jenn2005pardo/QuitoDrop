package com.quitodrop.service;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.CategoriaDrop;
import com.quitodrop.model.ComercioOrganizador;
import com.quitodrop.model.EstadoPase;
import com.quitodrop.model.EstudianteUsuario;
import com.quitodrop.model.GrafoSectorQuito;
import com.quitodrop.model.NodoUbicacion;
import com.quitodrop.model.NodoUbicacion.TipoNodo;
import com.quitodrop.model.PaseQR;
import com.quitodrop.service.ReservasWaitlistService.ResultadoReserva;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Fachada principal de QuitoDrop.
 * Coordina el grafo de Quito, los 5 módulos algorítmicos, los datos semilla reales
 * y las simulaciones interactivas para demostración académica.
 */
public class QuitoDropFacade {

    private GrafoSectorQuito grafo;
    private CatalogoService catalogoService;
    private ReservasWaitlistService reservasService;
    private RecomendadorRutasService rutasService;
    private ReputacionRentabilidadService reputacionService;

    private List<EstudianteUsuario> estudiantes;
    private List<ComercioOrganizador> comercios;
    private EstudianteUsuario estudianteActual;
    private ComercioOrganizador comercioActual;
    private int contadorCampanias;

    public QuitoDropFacade() {
        reiniciarDemo();
    }

    public final void reiniciarDemo() {
        this.grafo = new GrafoSectorQuito();
        this.catalogoService = new CatalogoService();
        this.reservasService = new ReservasWaitlistService();
        this.rutasService = new RecomendadorRutasService(grafo);
        this.reputacionService = new ReputacionRentabilidadService();

        this.estudiantes = new ArrayList<>();
        this.comercios = new ArrayList<>();
        this.contadorCampanias = 100;

        cargarGrafoQuito();
        cargarActores();
        cargarCampaniasIniciales(LocalDateTime.now());
    }

    private void cargarGrafoQuito() {
        // Nodos campus / referencia
        grafo.agregarNodo(new NodoUbicacion("N_UDLA_GRANADOS", "UDLA Granados", "Granados", TipoNodo.CAMPUS, 0.22, 0.42));
        grafo.agregarNodo(new NodoUbicacion("N_UDLA_PARK", "UDLA Park", "Nayón / Redondel del Ciclista", TipoNodo.CAMPUS, 0.80, 0.24));
        grafo.agregarNodo(new NodoUbicacion("N_EL_BATAN", "Sector El Batán", "El Batán", TipoNodo.REFERENCIA, 0.18, 0.78));

        // Nodos gastronómicos reales
        grafo.agregarNodo(new NodoUbicacion("N_MENESTRAS", "Menestras del Negro · Granados", "Granados", TipoNodo.GASTRONOMIA, 0.36, 0.30));
        grafo.agregarNodo(new NodoUbicacion("N_KOBE", "Kobe Sushi & Rolls", "Granados Plaza", TipoNodo.GASTRONOMIA, 0.50, 0.44));
        grafo.agregarNodo(new NodoUbicacion("N_SWEET", "Sweet & Coffee · Granados", "Granados", TipoNodo.GASTRONOMIA, 0.38, 0.58));
        grafo.agregarNodo(new NodoUbicacion("N_GOGREEN", "Go Green · Eloy Alfaro", "Eloy Alfaro", TipoNodo.GASTRONOMIA, 0.14, 0.56));
        grafo.agregarNodo(new NodoUbicacion("N_HUMITAS", "Humitas El Batán", "El Batán", TipoNodo.GASTRONOMIA, 0.34, 0.82));
        grafo.agregarNodo(new NodoUbicacion("N_VABENE", "Va Bene Così", "El Batán", TipoNodo.GASTRONOMIA, 0.52, 0.72));
        grafo.agregarNodo(new NodoUbicacion("N_JUANVALDEZ", "Juan Valdez · UDLA Park", "UDLA Park", TipoNodo.GASTRONOMIA, 0.70, 0.38));
        grafo.agregarNodo(new NodoUbicacion("N_ESQUINA", "La Esquina del Campus", "Granados", TipoNodo.GASTRONOMIA, 0.28, 0.20));

        // Nodos de eventos culturales / universitarios
        grafo.agregarNodo(new NodoUbicacion("N_UDLA_ARENA", "UDLA Arena · Torneo 3x3", "UDLA Park", TipoNodo.EVENTO, 0.86, 0.52));
        grafo.agregarNodo(new NodoUbicacion("N_SENSIBUS", "Sensibus · Taller Gastronómico", "UDLA Granados", TipoNodo.EVENTO, 0.62, 0.22));

        // Aristas ponderadas (distancia en metros, minutos caminando)
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_ESQUINA", 120, 2);
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_MENESTRAS", 280, 4);
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_GOGREEN", 240, 3);
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_SWEET", 310, 4);

        grafo.conectarBidireccional("N_ESQUINA", "N_MENESTRAS", 190, 3);
        grafo.conectarBidireccional("N_MENESTRAS", "N_KOBE", 260, 4);
        grafo.conectarBidireccional("N_MENESTRAS", "N_SENSIBUS", 420, 6);

        grafo.conectarBidireccional("N_SWEET", "N_KOBE", 220, 3);
        grafo.conectarBidireccional("N_SWEET", "N_HUMITAS", 350, 5);
        grafo.conectarBidireccional("N_GOGREEN", "N_EL_BATAN", 290, 4);
        grafo.conectarBidireccional("N_EL_BATAN", "N_HUMITAS", 210, 3);
        grafo.conectarBidireccional("N_HUMITAS", "N_VABENE", 270, 4);
        grafo.conectarBidireccional("N_VABENE", "N_KOBE", 390, 5);

        grafo.conectarBidireccional("N_KOBE", "N_JUANVALDEZ", 480, 6);
        grafo.conectarBidireccional("N_SENSIBUS", "N_UDLA_PARK", 460, 6);
        grafo.conectarBidireccional("N_SENSIBUS", "N_JUANVALDEZ", 340, 5);
        grafo.conectarBidireccional("N_JUANVALDEZ", "N_UDLA_PARK", 210, 3);
        grafo.conectarBidireccional("N_UDLA_PARK", "N_UDLA_ARENA", 260, 4);
        grafo.conectarBidireccional("N_JUANVALDEZ", "N_UDLA_ARENA", 380, 5);
        grafo.conectarBidireccional("N_VABENE", "N_UDLA_ARENA", 720, 9);
    }

    private void cargarActores() {
        EstudianteUsuario camila = new EstudianteUsuario("EST-01", "Camila R.", "camila.r@udla.edu.ec", "N_UDLA_GRANADOS", "4.º semestre · Zona UDLA");
        camila.registrarAsistencia(3.20);
        camila.registrarAsistencia(2.50);

        EstudianteUsuario mateo = new EstudianteUsuario("EST-02", "Mateo V.", "mateo.v@udla.edu.ec", "N_UDLA_PARK", "6.º semestre · UDLA Park");
        mateo.registrarAsistencia(2.00);
        mateo.registrarAsistencia(1.80);
        mateo.registrarAsistencia(2.40);

        EstudianteUsuario sofia = new EstudianteUsuario("EST-03", "Sofía L.", "sofia.l@udla.edu.ec", "N_UDLA_GRANADOS", "3.º semestre · Granados");
        sofia.registrarAsistencia(1.90);

        EstudianteUsuario diego = new EstudianteUsuario("EST-04", "Diego M.", "diego.m@udla.edu.ec", "N_EL_BATAN", "5.º semestre · El Batán");
        // Simulamos un usuario con 1 inasistencia previa para ver diferencias de puntaje en Max-Heap
        diego.registrarInasistencia(LocalDateTime.now().minusDays(1));

        EstudianteUsuario lucia = new EstudianteUsuario("EST-05", "Lucía P.", "lucia.p@udla.edu.ec", "N_UDLA_GRANADOS", "2.º semestre · Granados");

        estudiantes.add(camila);
        estudiantes.add(mateo);
        estudiantes.add(sofia);
        estudiantes.add(diego);
        estudiantes.add(lucia);

        // Generamos usuarios bot adicionales para llenar lotes K=15 sin conflictos horarios en la demo
        for (int i = 6; i <= 50; i++) {
            estudiantes.add(new EstudianteUsuario(
                    "EST-" + String.format("%02d", i),
                    "Estudiante #" + i,
                    "est" + i + "@udla.edu.ec",
                    i % 2 == 0 ? "N_UDLA_GRANADOS" : "N_UDLA_PARK",
                    "Pregrado"
            ));
        }

        this.estudianteActual = camila;

        comercios.add(new ComercioOrganizador("COM-01", "La Esquina del Campus", "aliado@esquina.ec", "N_ESQUINA", "Comida rápida", false, "Granados", 40));
        comercios.add(new ComercioOrganizador("COM-02", "Menestras del Negro · Granados", "granados@menestras.ec", "N_MENESTRAS", "Comida típica", false, "Granados", 50));
        comercios.add(new ComercioOrganizador("COM-03", "Kobe Sushi & Rolls", "hola@kobesushi.ec", "N_KOBE", "Sushi & Fusión", false, "Granados Plaza", 35));
        comercios.add(new ComercioOrganizador("COM-04", "Go Green · Eloy Alfaro", "contacto@gogreen.ec", "N_GOGREEN", "Saludable / Vegetariana", false, "Eloy Alfaro", 30));
        comercios.add(new ComercioOrganizador("COM-05", "Sweet & Coffee · Granados", "granados@sweetcoffee.ec", "N_SWEET", "Cafetería", false, "Granados", 45));
        comercios.add(new ComercioOrganizador("COM-06", "Humitas El Batán", "ventas@humitasbatan.ec", "N_HUMITAS", "Tradicional / Vegetariana", false, "El Batán", 28));
        comercios.add(new ComercioOrganizador("COM-07", "Juan Valdez · UDLA Park", "park@juanvaldez.ec", "N_JUANVALDEZ", "Café", false, "UDLA Park", 38));
        comercios.add(new ComercioOrganizador("COM-08", "UDLA Arena · Torneo 3x3", "deportes@udla.edu.ec", "N_UDLA_ARENA", "Eventos deportivos", true, "UDLA Park", 120));
        comercios.add(new ComercioOrganizador("COM-09", "Sensibus · Taller Gastronómico", "sensibus@udla.edu.ec", "N_SENSIBUS", "Eventos gastronómicos", true, "Granados", 40));

        this.comercioActual = comercios.get(0); // La Esquina del Campus
    }

    private void cargarCampaniasIniciales(LocalDateTime ahora) {
        CampaniaDrop d1 = new CampaniaDrop(
                "DROP-01",
                "Combo Almuerzo Ejecutivo (Hora Valle)",
                "Seco de pollo o carne con menestra, arroz y bebida natural en horario 14:00-17:00.",
                comercios.get(1),
                CategoriaDrop.COMIDA_RAPIDA,
                6.50, 2.40, 35, 15,
                ahora.minusMinutes(10), ahora.plusMinutes(50), 45
        );

        CampaniaDrop d2 = new CampaniaDrop(
                "DROP-02",
                "Rollo Acevichado (10 piezas)",
                "Roll fresco preparado al momento para estudiantes cerca de Granados Plaza.",
                comercios.get(2),
                CategoriaDrop.COMIDA_RAPIDA,
                8.00, 3.10, 40, 15,
                ahora.minusMinutes(5), ahora.plusMinutes(42), 45
        );

        CampaniaDrop d3 = new CampaniaDrop(
                "DROP-03",
                "Bowl Verde Proteico + Jugo",
                "Base de quinoa, aguacate, garbanzos especiados y aderezo cítrico 100% vegetariano.",
                comercios.get(3),
                CategoriaDrop.VEGETARIANA,
                7.20, 2.60, 30, 15,
                ahora.minusMinutes(8), ahora.plusMinutes(35), 45
        );

        CampaniaDrop d4 = new CampaniaDrop(
                "DROP-04",
                "Capuccino Mediano + Cheesecake",
                "Merienda de media tarde para estudiar o recargar energía entre clases.",
                comercios.get(4),
                CategoriaDrop.CAFE,
                5.80, 1.90, 32, 15,
                ahora.minusMinutes(3), ahora.plusMinutes(55), 45
        );

        CampaniaDrop d5 = new CampaniaDrop(
                "DROP-05",
                "Torneo 3x3 Básquet + Entrada VIP",
                "Acceso preferencial a tribuna central + hidratación de cortesía en UDLA Arena.",
                comercios.get(7),
                CategoriaDrop.EVENTO_CULTURAL,
                4.00, 1.00, 50, 15,
                ahora.minusMinutes(15), ahora.plusMinutes(90), 60
        );

        CampaniaDrop d6 = new CampaniaDrop(
                "DROP-06",
                "Taller Gastronómico & Degustación",
                "Demostración culinaria en vivo con degustación de 3 tiempos.",
                comercios.get(8),
                CategoriaDrop.EVENTO_CULTURAL,
                6.00, 2.00, 40, 15,
                ahora.minusMinutes(4), ahora.plusMinutes(65), 60
        );

        CampaniaDrop d7 = new CampaniaDrop(
                "DROP-07",
                "Combo Panini + Papas Rústicas",
                "Drop piloto de La Esquina del Campus: llena mesas vacías entre 14:30 y 16:30.",
                comercios.get(0),
                CategoriaDrop.COMIDA_RAPIDA,
                5.50, 1.85, 36, 15,
                ahora.minusMinutes(12), ahora.plusMinutes(48), 45
        );

        CampaniaDrop d8 = new CampaniaDrop(
                "DROP-08",
                "Dúo de Humitas Tradicionales + Café",
                "Recién salidas del vapor en El Batán. Opción vegetariana tradicional.",
                comercios.get(5),
                CategoriaDrop.VEGETARIANA,
                4.50, 1.50, 25, 15,
                ahora.plusMinutes(12), ahora.plusMinutes(72), 45
        );

        CampaniaDrop d9 = new CampaniaDrop(
                "DROP-09",
                "Latte Frío Vainilla + Croissant",
                "Ideal saliendo de clases en UDLA Park.",
                comercios.get(6),
                CategoriaDrop.COMIDA_SALUDABLE,
                5.20, 1.75, 25, 15,
                ahora.minusMinutes(2), ahora.plusMinutes(38), 45
        );

        catalogoService.registrarCampania(d1, ahora);
        catalogoService.registrarCampania(d2, ahora);
        catalogoService.registrarCampania(d3, ahora);
        catalogoService.registrarCampania(d4, ahora);
        catalogoService.registrarCampania(d5, ahora);
        catalogoService.registrarCampania(d6, ahora);
        catalogoService.registrarCampania(d7, ahora);
        catalogoService.registrarCampania(d8, ahora);
        catalogoService.registrarCampania(d9, ahora);

        // Llenamos parcialmente d1 (12/15 -> ¡Últimos cupos!), agotamos d2 (15/15 + Waitlist) y pre-canjeamos d7
        for (int i = 5; i < 17; i++) {
            reservasService.reclamarCupo(estudiantes.get(i), d1, ahora);
        }
        for (int i = 17; i < 32; i++) {
            reservasService.reclamarCupo(estudiantes.get(i), d2, ahora);
        }
        reservasService.reclamarCupo(estudiantes.get(3), d2, ahora); // Diego (reputación 75) en Waitlist
        reservasService.reclamarCupo(estudiantes.get(1), d2, ahora); // Mateo (reputación 130) en Waitlist -> queda #1 por Max-Heap!

        // Llenamos 14 de 15 cupos en d7 ("La Esquina del Campus") y canjeamos 10 para mostrar métricas reales en Panel
        for (int i = 32; i < 46; i++) {
            ResultadoReserva res = reservasService.reclamarCupo(estudiantes.get(i), d7, ahora);
            if (res.isAsignadoDirecto() && i < 42) {
                reservasService.validarYCanjearQR(res.getPaseGenerado().getToken(), ahora);
            }
        }
    }

    public CampaniaDrop publicarNuevoDrop(
            String titulo,
            String descripcion,
            ComercioOrganizador comercio,
            CategoriaDrop categoria,
            double precioNormal,
            double costoUnitario,
            double porcentajeDescuento,
            int cuposIniciales,
            int duracionMinutos,
            int inicioEnMinutos) {

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicio = ahora.plusMinutes(Math.max(0, inicioEnMinutos));
        LocalDateTime fin = inicio.plusMinutes(Math.max(10, duracionMinutos));
        String id = "DROP-" + (++contadorCampanias);

        CampaniaDrop nueva = new CampaniaDrop(
                id,
                titulo,
                descripcion,
                comercio,
                categoria,
                precioNormal,
                costoUnitario,
                porcentajeDescuento,
                cuposIniciales,
                inicio,
                fin,
                Math.min(45, duracionMinutos)
        );
        catalogoService.registrarCampania(nueva, ahora);
        return nueva;
    }

    /**
     * Simula demanda en hora pico llenando cupos libres en campañas activas con usuarios disponibles.
     */
    public int simularHoraPico() {
        LocalDateTime ahora = LocalDateTime.now();
        int reservasCreadas = 0;
        for (CampaniaDrop c : catalogoService.obtenerTodas()) {
            c.actualizarEstado(ahora);
            if (c.getLote().getCuposDisponibles() > 2 && c.getEstado().name().equals("ACTIVA")) {
                for (EstudianteUsuario est : estudiantes) {
                    if (est.getId().equals(estudianteActual.getId())) {
                        continue;
                    }
                    if (c.getLote().getCuposDisponibles() <= 1) {
                        break;
                    }
                    ResultadoReserva r = reservasService.reclamarCupo(est, c, ahora);
                    if (r.isExito()) {
                        reservasCreadas++;
                    }
                }
            }
        }
        return reservasCreadas;
    }

    /**
     * Simula una inasistencia sobre un pase activo de un estudiante secundario (o del actual si aplica)
     * para demostrar la reasignación automática (Dequeue & Promote) desde el Max-Heap.
     */
    public String simularInasistenciaYReasignacion() {
        LocalDateTime ahora = LocalDateTime.now();
        for (CampaniaDrop c : catalogoService.obtenerTodas()) {
            if (c.getLote().tamanioWaitlist() > 0) {
                for (PaseQR pase : c.getLote().getGanadores()) {
                    if (pase.getEstado() == EstadoPase.ACTIVO) {
                        String titularOriginal = pase.getEstudiante().getNombre();
                        PaseQR promovido = reservasService.registrarInasistenciaYPromover(pase.getToken(), ahora);
                        if (promovido != null) {
                            return "Inasistencia registrada a " + titularOriginal + " en '" + c.getTitulo()
                                    + "'. Cupo #" + promovido.getNumeroCupo() + " promovido automáticamente desde Max-Heap a "
                                    + promovido.getEstudiante().getNombre() + " (" + promovido.getToken() + ").";
                        }
                    }
                }
            }
        }
        return "No hay campañas con Waitlist pendiente y pases activos para reasignar en este momento.";
    }

    public GrafoSectorQuito getGrafo() {
        return grafo;
    }

    public CatalogoService getCatalogoService() {
        return catalogoService;
    }

    public ReservasWaitlistService getReservasService() {
        return reservasService;
    }

    public RecomendadorRutasService getRutasService() {
        return rutasService;
    }

    public ReputacionRentabilidadService getReputacionService() {
        return reputacionService;
    }

    public List<EstudianteUsuario> getEstudiantes() {
        return estudiantes;
    }

    public List<ComercioOrganizador> getComercios() {
        return comercios;
    }

    public EstudianteUsuario getEstudianteActual() {
        return estudianteActual;
    }

    public void setEstudianteActual(EstudianteUsuario estudianteActual) {
        this.estudianteActual = estudianteActual;
    }

    public ComercioOrganizador getComercioActual() {
        return comercioActual;
    }

    public void setComercioActual(ComercioOrganizador comercioActual) {
        this.comercioActual = comercioActual;
    }
}
