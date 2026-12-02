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
 * Fachada principal de QuitoDrop (Eventos Quito).
 * Integra la agenda real de eventos de este fin de semana en Quito (4-6 de diciembre de 2026)
 * junto con el grafo de movilidad urbana y los 5 módulos algorítmicos.
 */
public class QuitoDropFacade {

    private GrafoSectorQuito grafo;
    private CatalogoService catalogoService;
    private ReservasWaitlistService reservasService;
    private RecomendadorRutasService rutasService;
    private ReputacionRentabilidadService reputacionService;

    private List<EstudianteUsuario> estudiantes;
    private List<ComercioOrganizador> organizadores;
    private EstudianteUsuario estudianteActual;
    private ComercioOrganizador organizadorActual;
    private int contadorEventos;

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
        this.organizadores = new ArrayList<>();
        this.contadorEventos = 100;

        cargarGrafoQuito();
        cargarActores();
        cargarEventosFinDeSemana(LocalDateTime.now());
    }

    private void cargarGrafoQuito() {
        // Puntos de partida / Campus
        grafo.agregarNodo(new NodoUbicacion("N_UDLA_GRANADOS", "UDLA Granados", "Granados", TipoNodo.CAMPUS, 0.72, 0.24));
        grafo.agregarNodo(new NodoUbicacion("N_UDLA_PARK", "UDLA Park", "Nayón / Redondel Ciclista", TipoNodo.CAMPUS, 0.90, 0.16));

        // Escenarios y recintos de eventos de Quito (Norte -> Centro -> Sur)
        grafo.agregarNodo(new NodoUbicacion("N_BICENTENARIO", "Parque Bicentenario", "Norte · Quitofest", TipoNodo.ESCENARIO, 0.34, 0.10));
        grafo.agregarNodo(new NodoUbicacion("N_PLATAFORMA", "Plataforma Norte (Av. Amazonas)", "Iñaquito · Desfile", TipoNodo.ESCENARIO, 0.48, 0.24));
        grafo.agregarNodo(new NodoUbicacion("N_NNUU", "Boulevard Naciones Unidas", "La Carolina · Chivas", TipoNodo.FERIA_MUSEO, 0.56, 0.38));
        grafo.agregarNodo(new NodoUbicacion("N_ATAHUALPA", "Estadio Olímpico Atahualpa", "La Carolina · Conciertos", TipoNodo.ESCENARIO, 0.66, 0.48));
        grafo.agregarNodo(new NodoUbicacion("N_CCE", "Ágora Casa de la Cultura (CCE)", "La Mariscal · Quitofest", TipoNodo.ESCENARIO, 0.42, 0.60));
        grafo.agregarNodo(new NodoUbicacion("N_CAPITOL", "Teatro Capitol", "Av. Gran Colombia", TipoNodo.TEATRO, 0.34, 0.72));
        grafo.agregarNodo(new NodoUbicacion("N_SUCRE", "Teatro Nacional Sucre & Variedades", "Centro Histórico", TipoNodo.TEATRO, 0.26, 0.82));
        grafo.agregarNodo(new NodoUbicacion("N_YAKU", "Yaku Parque Museo del Agua", "El Placer · Centro", TipoNodo.FERIA_MUSEO, 0.12, 0.76));
        grafo.agregarNodo(new NodoUbicacion("N_MEXICO", "Teatro México", "Chimbacalle · Sur", TipoNodo.TEATRO, 0.40, 0.90));

        // Aristas ponderadas (distancia aproximada en metros, minutos de traslado en Metro/bus/caminata)
        grafo.conectarBidireccional("N_UDLA_PARK", "N_UDLA_GRANADOS", 1900, 9);
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_NNUU", 2100, 10);
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_ATAHUALPA", 1800, 8);
        grafo.conectarBidireccional("N_UDLA_GRANADOS", "N_PLATAFORMA", 2300, 11);

        grafo.conectarBidireccional("N_BICENTENARIO", "N_PLATAFORMA", 2400, 8);
        grafo.conectarBidireccional("N_PLATAFORMA", "N_NNUU", 1100, 6);
        grafo.conectarBidireccional("N_NNUU", "N_ATAHUALPA", 750, 5);
        grafo.conectarBidireccional("N_NNUU", "N_CCE", 2900, 12);
        grafo.conectarBidireccional("N_ATAHUALPA", "N_CCE", 2700, 11);

        grafo.conectarBidireccional("N_CCE", "N_CAPITOL", 1300, 7);
        grafo.conectarBidireccional("N_CAPITOL", "N_SUCRE", 950, 6);
        grafo.conectarBidireccional("N_SUCRE", "N_YAKU", 1200, 8);
        grafo.conectarBidireccional("N_SUCRE", "N_MEXICO", 2200, 9);
        grafo.conectarBidireccional("N_CAPITOL", "N_MEXICO", 2600, 11);
        grafo.conectarBidireccional("N_BICENTENARIO", "N_SUCRE", 7800, 18); // Metro directo Labrador -> San Francisco
    }

    private void cargarActores() {
        EstudianteUsuario camila = new EstudianteUsuario("EST-01", "Camila R.", "camila.r@udla.edu.ec", "N_UDLA_GRANADOS", "4.º semestre · Quito");
        camila.registrarAsistencia(4.50);
        camila.registrarAsistencia(3.00);

        EstudianteUsuario mateo = new EstudianteUsuario("EST-02", "Mateo V.", "mateo.v@udla.edu.ec", "N_UDLA_PARK", "6.º semestre · Quito");
        mateo.registrarAsistencia(5.00);
        mateo.registrarAsistencia(2.50);
        mateo.registrarAsistencia(3.50);

        EstudianteUsuario sofia = new EstudianteUsuario("EST-03", "Sofía L.", "sofia.l@udla.edu.ec", "N_CCE", "3.º semestre · La Mariscal");
        sofia.registrarAsistencia(2.00);

        EstudianteUsuario diego = new EstudianteUsuario("EST-04", "Diego M.", "diego.m@udla.edu.ec", "N_NNUU", "5.º semestre · La Carolina");
        diego.registrarInasistencia(LocalDateTime.now().minusDays(1));

        EstudianteUsuario lucia = new EstudianteUsuario("EST-05", "Lucía P.", "lucia.p@udla.edu.ec", "N_UDLA_GRANADOS", "2.º semestre · Granados");

        estudiantes.add(camila);
        estudiantes.add(mateo);
        estudiantes.add(sofia);
        estudiantes.add(diego);
        estudiantes.add(lucia);

        for (int i = 6; i <= 50; i++) {
            estudiantes.add(new EstudianteUsuario(
                    "EST-" + String.format("%02d", i),
                    "Asistente #" + i,
                    "est" + i + "@udla.edu.ec",
                    i % 2 == 0 ? "N_UDLA_GRANADOS" : "N_UDLA_PARK",
                    "Quito"
            ));
        }
        this.estudianteActual = camila;

        organizadores.add(new ComercioOrganizador("ORG-01", "Quitofest · Ágora CCE", "pases@quitofest.com", "N_CCE", "Música & Festivales", true, "La Mariscal", 3000));
        organizadores.add(new ComercioOrganizador("ORG-02", "Quitofest · Parque Bicentenario", "info@quitofest.com", "N_BICENTENARIO", "Música Nacional & Indie", true, "Norte", 8000));
        organizadores.add(new ComercioOrganizador("ORG-03", "Fundación Teatro Nacional Sucre", "boletos@teatrosucre.com", "N_SUCRE", "Teatro & Conciertos", true, "Centro Histórico", 800));
        organizadores.add(new ComercioOrganizador("ORG-04", "Teatro México · Red Cultural", "agenda@teatrosucre.com", "N_MEXICO", "Cultura & Pasacalle", true, "Chimbacalle", 450));
        organizadores.add(new ComercioOrganizador("ORG-05", "Teatro Capitol", "cultura@quito.gob.ec", "N_CAPITOL", "Artes Escénicas", true, "Av. Gran Colombia", 600));
        organizadores.add(new ComercioOrganizador("ORG-06", "Municipio · Desfile Confraternidad", "fiestas@quito.gob.ec", "N_PLATAFORMA", "Desfiles", true, "Av. Amazonas", 5000));
        organizadores.add(new ComercioOrganizador("ORG-07", "Yaku Parque Museo del Agua", "visitas@yakuquito.gob.ec", "N_YAKU", "Ferias & Museos", true, "El Placer", 350));
        organizadores.add(new ComercioOrganizador("ORG-08", "Quito Tour Bus · Fiestas Nocturnas", "tours@quitotourbus.com", "N_NNUU", "Recorridos Culturales", true, "Naciones Unidas", 60));

        this.organizadorActual = organizadores.get(0);
    }

    /**
     * Agenda real de eventos en Quito para el fin de semana del 4 al 6 de diciembre de 2026 (Fiestas de Quito).
     */
    private void cargarEventosFinDeSemana(LocalDateTime ahora) {
        CampaniaDrop e1 = new CampaniaDrop(
                "DROP-01",
                "Quitofest 2026 · Día 1: Rock y Metal",
                "Ágora de la CCE con Viuda Negra, Subliminal, Homeless, Minipony y Origeem. Pases digitales prioritarios.",
                organizadores.get(0),
                CategoriaDrop.MUSICA,
                "Vie 4 dic · 16:00",
                0.00, 0.00, 0, 15,
                ahora.minusMinutes(10), ahora.plusMinutes(55), 45
        );

        CampaniaDrop e2 = new CampaniaDrop(
                "DROP-02",
                "Quitofest 2026 · Día 2: Cumbia y Sinfónica",
                "Parque Bicentenario: Don Medardo y sus Players, Papaya Dada, Juanita Burbano, Papá Changó y Banda Municipal.",
                organizadores.get(1),
                CategoriaDrop.MUSICA,
                "Sáb 5 dic · 14:00",
                0.00, 0.00, 0, 15,
                ahora.minusMinutes(5), ahora.plusMinutes(42), 45
        );

        CampaniaDrop e3 = new CampaniaDrop(
                "DROP-03",
                "Quitofest 2026 · Día 3: Alternativo & Indie",
                "Cierre en Parque Bicentenario con Alkaloides, Machaka, Miel, Margarita Laso y Grupo Yavirac.",
                organizadores.get(1),
                CategoriaDrop.MUSICA,
                "Dom 6 dic · 14:00",
                0.00, 0.00, 0, 15,
                ahora.minusMinutes(8), ahora.plusMinutes(60), 45
        );

        CampaniaDrop e4 = new CampaniaDrop(
                "DROP-04",
                "Obra: Todas las veces que te vi morir",
                "Función especial del Circuito Escénico en el Teatro Nacional Sucre por los 492 años de Quito.",
                organizadores.get(2),
                CategoriaDrop.TEATRO,
                "Vie 4 dic · 19:30",
                12.00, 3.50, 35, 15,
                ahora.minusMinutes(3), ahora.plusMinutes(50), 45
        );

        CampaniaDrop e5 = new CampaniaDrop(
                "DROP-05",
                "Festival del Pasacalle Quiteño",
                "Presentación estelar de la Banda Municipal de Quito y voces nacionales invitadas en el Teatro México.",
                organizadores.get(3),
                CategoriaDrop.CULTURA,
                "Vie 4 dic · 19:00",
                8.00, 2.00, 50, 15,
                ahora.minusMinutes(12), ahora.plusMinutes(85), 60
        );

        CampaniaDrop e6 = new CampaniaDrop(
                "DROP-06",
                "La Vuelta al Mundo en 80 Títeres + Forever Cumbia",
                "Estreno familiar en Teatro Variedades (11:00) y concierto nocturno Forever Cumbia en Teatro Sucre (19:00).",
                organizadores.get(2),
                CategoriaDrop.TEATRO,
                "Sáb 5 dic · 11:00 / 19:00",
                10.00, 2.80, 40, 15,
                ahora.minusMinutes(4), ahora.plusMinutes(70), 60
        );

        CampaniaDrop e7 = new CampaniaDrop(
                "DROP-07",
                "Obra Escénica: Un acto de Fe",
                "Puesta en escena de la Red Metropolitana de Teatros dentro de la agenda cultural en el Teatro Capitol.",
                organizadores.get(4),
                CategoriaDrop.TEATRO,
                "Dom 6 dic · 18:00",
                6.00, 1.80, 30, 15,
                ahora.minusMinutes(10), ahora.plusMinutes(48), 45
        );

        CampaniaDrop e8 = new CampaniaDrop(
                "DROP-08",
                "Desfile de la Confraternidad Norte",
                "Comparsas, carros alegóricos y bandas de paz desde la Plataforma Norte por la Av. Amazonas hasta Av. El Inca.",
                organizadores.get(5),
                CategoriaDrop.DESFILES,
                "Dom 6 dic · 10:00",
                0.00, 0.00, 0, 15,
                ahora.plusMinutes(10), ahora.plusMinutes(75), 45
        );

        CampaniaDrop e9 = new CampaniaDrop(
                "DROP-09",
                "Feria AguaCero (Yaku) & Chiva Nocturna NN.UU.",
                "Feria ecológica en Yaku Parque Museo del Agua y recorridos festivos nocturnos desde Boulevard NN.UU.",
                organizadores.get(6),
                CategoriaDrop.FERIAS,
                "Vie 4 - Dom 6 dic",
                5.00, 1.50, 25, 15,
                ahora.minusMinutes(2), ahora.plusMinutes(40), 45
        );

        CampaniaDrop e10 = new CampaniaDrop(
                "DROP-10",
                "Tour Nocturno Fiestas de Quito (Bus 2 Pisos)",
                "Salida desde Boulevard Naciones Unidas recorriendo el Centro Histórico iluminado con música tradicional.",
                organizadores.get(7),
                CategoriaDrop.DESFILES,
                "Vie 4 - Sáb 5 dic · 20:00",
                14.00, 4.50, 25, 15,
                ahora.minusMinutes(6), ahora.plusMinutes(52), 45
        );

        catalogoService.registrarCampania(e1, ahora);
        catalogoService.registrarCampania(e2, ahora);
        catalogoService.registrarCampania(e3, ahora);
        catalogoService.registrarCampania(e4, ahora);
        catalogoService.registrarCampania(e5, ahora);
        catalogoService.registrarCampania(e6, ahora);
        catalogoService.registrarCampania(e7, ahora);
        catalogoService.registrarCampania(e8, ahora);
        catalogoService.registrarCampania(e9, ahora);
        catalogoService.registrarCampania(e10, ahora);

        // Poblamos e1 (12/15 -> ¡Últimos pases!), agotamos e2 (15/15 + Waitlist), y pre-canjeamos e7 para métricas
        for (int i = 5; i < 17; i++) {
            reservasService.reclamarCupo(estudiantes.get(i), e1, ahora);
        }
        for (int i = 17; i < 32; i++) {
            reservasService.reclamarCupo(estudiantes.get(i), e2, ahora);
        }
        reservasService.reclamarCupo(estudiantes.get(3), e2, ahora); // Diego (75 pts)
        reservasService.reclamarCupo(estudiantes.get(1), e2, ahora); // Mateo (130 pts) -> #1 en Max-Heap

        for (int i = 32; i < 46; i++) {
            ResultadoReserva res = reservasService.reclamarCupo(estudiantes.get(i), e7, ahora);
            if (res.isAsignadoDirecto() && i < 42) {
                reservasService.validarYCanjearQR(res.getPaseGenerado().getToken(), ahora);
            }
        }
    }

    public CampaniaDrop publicarNuevoDrop(
            String titulo,
            String descripcion,
            ComercioOrganizador organizador,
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
        String id = "DROP-" + (++contadorEventos);

        CampaniaDrop nueva = new CampaniaDrop(
                id,
                titulo,
                descripcion,
                organizador,
                categoria,
                "Este fin de semana · Quito",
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
        return "No hay eventos con Waitlist pendiente y pases activos para reasignar en este momento.";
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
        return organizadores;
    }

    public EstudianteUsuario getEstudianteActual() {
        return estudianteActual;
    }

    public void setEstudianteActual(EstudianteUsuario estudianteActual) {
        this.estudianteActual = estudianteActual;
    }

    public ComercioOrganizador getComercioActual() {
        return organizadorActual;
    }

    public void setComercioActual(ComercioOrganizador organizadorActual) {
        this.organizadorActual = organizadorActual;
    }
}
