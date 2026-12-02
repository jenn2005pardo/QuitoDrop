package com.quitodrop.ui;

import com.quitodrop.model.CampaniaDrop;
import com.quitodrop.model.CategoriaDrop;
import com.quitodrop.model.ComercioOrganizador;
import com.quitodrop.model.EstadoCampania;
import com.quitodrop.model.EstadoPase;
import com.quitodrop.model.EstudianteUsuario;
import com.quitodrop.model.GrafoSectorQuito.RutaOptima;
import com.quitodrop.model.NodoUbicacion;
import com.quitodrop.model.PaseQR;
import com.quitodrop.service.CatalogoService.CriterioOrden;
import com.quitodrop.service.QuitoDropFacade;
import com.quitodrop.service.RecomendadorRutasService.SugerenciaPlanCruzado;
import com.quitodrop.service.ReputacionRentabilidadService.SimulacionRentabilidad;
import com.quitodrop.service.ReservasWaitlistService.ResultadoReserva;
import com.quitodrop.service.ReservasWaitlistService.ResultadoValidacionQR;
import com.quitodrop.ui.TemaQuitoDrop.BarraCuposApp;
import com.quitodrop.ui.TemaQuitoDrop.PanelFondoPastel;
import com.quitodrop.ui.TemaQuitoDrop.PanelTarjeta;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Interfaz estilo app moderna para eventos en Quito (Fin de semana 4-6 diciembre · Fiestas de Quito).
 * Incluye tarjetas con fotos reales, reserva de pases QR, Smart Waitlist, mapa Dijkstra/BFS y verificación.
 */
public class QuitoDropFrame extends JFrame {

    private static final String VISTA_INICIO = "INICIO";
    private static final String VISTA_MAPA = "MAPA";
    private static final String VISTA_PASES = "PASES";
    private static final String VISTA_PERFIL = "PERFIL";
    private static final String VISTA_LOCAL_PANEL = "LOCAL_PANEL";
    private static final String VISTA_LOCAL_QR = "LOCAL_QR";
    private static final String VISTA_LOCAL_CREAR = "LOCAL_CREAR";

    private final QuitoDropFacade facade;

    private boolean modoAsistente = true;
    private String vistaActual = VISTA_INICIO;
    private CategoriaDrop categoriaSeleccionada = null;

    private CardLayout contenidoCardLayout;
    private JPanel panelContenido;
    private CardLayout navInferiorLayout;
    private JPanel panelNavInferior;
    private final Map<String, JButton> botonesNav = new LinkedHashMap<>();

    // Cabecera Hero
    private JLabel lblSaludoHero;
    private JLabel lblSubtituloHero;
    private JComboBox<EstudianteUsuario> comboUsuarioActivo;
    private JComboBox<String> comboZona;
    private JButton btnModoRol;

    // Inicio
    private final Map<String, JButton> botonesCategoria = new LinkedHashMap<>();
    private JComboBox<CriterioOrden> comboOrden;
    private JSpinner spinnerPrecioMax;
    private JPanel gridEventos;
    private JLabel lblTituloFeed;

    // Mapa & Circuito Multi-Evento
    private MapaGrafoPanel mapaGrafoPanel;
    private JComboBox<NodoUbicacion> comboOrigenMapa;
    private JComboBox<NodoUbicacion> comboDestinoMapa;
    private JSpinner spinnerSaltosBFS;
    private JLabel lblResumenRuta;
    private JComboBox<CampaniaDrop> comboEventoCircuito;
    private JPanel panelTarjetasCircuito;

    // Mis Pases & Waitlist
    private JPanel panelListaPases;
    private JPanel panelListaWaitlist;

    // Perfil & Ranking
    private JLabel lblAvatarPerfil;
    private JLabel lblNombrePerfil;
    private JLabel lblKpiAhorro;
    private JLabel lblKpiReputacion;
    private JLabel lblKpiFaltas;
    private JPanel panelListaRanking;

    // Organizador / Admin
    private JComboBox<ComercioOrganizador> comboOrganizador;
    private JPanel panelKpisOrganizador;
    private JTextField txtSimCosto;
    private JTextField txtSimPrecioNormal;
    private JTextField txtSimDescuento;
    private JTextField txtSimCupos;
    private JTextField txtSimCostosFijos;
    private JLabel lblResultadoSimulador;
    private JLabel lblAuditoriaResumen;

    private JTextField txtTokenQR;
    private JLabel lblResultadoValidacion;
    private JPanel panelChipsTokens;

    private JTextField txtNuevoTitulo;
    private JTextField txtNuevaDesc;
    private JComboBox<CategoriaDrop> comboNuevaCategoria;
    private JTextField txtNuevoPrecio;
    private JTextField txtNuevoCosto;
    private JTextField txtNuevoDescuento;
    private JSpinner spinnerNuevosCupos;
    private JSpinner spinnerNuevaDuracion;

    public QuitoDropFrame(QuitoDropFacade facade) {
        this.facade = facade;
        configurarVentana();
        construirInterfaz();
        navegarA(VISTA_INICIO);
        refrescarTodo();

        Timer timer = new Timer(8000, e -> {
            if (VISTA_INICIO.equals(vistaActual)) {
                refrescarCatalogo();
            } else if (VISTA_PASES.equals(vistaActual)) {
                refrescarMisPases();
            }
        });
        timer.start();
    }

    private void configurarVentana() {
        setTitle("QuitoDrop Eventos — Agenda Fin de Semana Quito (4–6 Dic)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 860);
        setMinimumSize(new Dimension(960, 700));
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        PanelFondoPastel root = new PanelFondoPastel();
        root.setLayout(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        setContentPane(root);

        root.add(construirHeroHeader(), BorderLayout.NORTH);

        contenidoCardLayout = new CardLayout();
        panelContenido = new JPanel(contenidoCardLayout);
        panelContenido.setOpaque(false);

        panelContenido.add(construirVistaInicio(), VISTA_INICIO);
        panelContenido.add(construirVistaMapa(), VISTA_MAPA);
        panelContenido.add(construirVistaMisPases(), VISTA_PASES);
        panelContenido.add(construirVistaPerfil(), VISTA_PERFIL);
        panelContenido.add(construirVistaOrganizadorPanel(), VISTA_LOCAL_PANEL);
        panelContenido.add(construirVistaValidarQR(), VISTA_LOCAL_QR);
        panelContenido.add(construirVistaCrearEvento(), VISTA_LOCAL_CREAR);

        root.add(panelContenido, BorderLayout.CENTER);
        root.add(construirDockInferior(), BorderLayout.SOUTH);
    }

    private JPanel construirHeroHeader() {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        JPanel hero = new JPanel(new BorderLayout(12, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(
                        0, 0, TemaQuitoDrop.INDIGO_PRIMARIO,
                        getWidth(), getHeight(), TemaQuitoDrop.VIOLETA_ACENTO));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        marca.setOpaque(false);
        JLabel logo = TemaQuitoDrop.crearPill("qd", new Color(255, 107, 74), Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel nombreApp = new JLabel("quitodrop eventos");
        nombreApp.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nombreApp.setForeground(Color.WHITE);
        marca.add(logo);
        marca.add(nombreApp);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controles.setOpaque(false);

        comboUsuarioActivo = new JComboBox<>();
        for (int i = 0; i < Math.min(5, facade.getEstudiantes().size()); i++) {
            comboUsuarioActivo.addItem(facade.getEstudiantes().get(i));
        }
        comboUsuarioActivo.addActionListener(e -> {
            EstudianteUsuario sel = (EstudianteUsuario) comboUsuarioActivo.getSelectedItem();
            if (sel != null) {
                facade.setEstudianteActual(sel);
                refrescarTodo();
            }
        });

        comboZona = new JComboBox<>(new String[]{"UDLA Granados", "UDLA Park", "Ágora CCE", "Centro Histórico"});
        comboZona.addActionListener(e -> {
            String sel = (String) comboZona.getSelectedItem();
            String nodo = switch (sel) {
                case "UDLA Park" -> "N_UDLA_PARK";
                case "Ágora CCE" -> "N_CCE";
                case "Centro Histórico" -> "N_SUCRE";
                default -> "N_UDLA_GRANADOS";
            };
            facade.getEstudianteActual().setNodoSectorId(nodo);
            refrescarTodo();
        });

        btnModoRol = TemaQuitoDrop.botonPill("Modo Organizador", new Color(255, 255, 255, 235), TemaQuitoDrop.INDIGO_PRIMARIO);
        btnModoRol.addActionListener(e -> alternarModoRol());

        JButton btnDemo = TemaQuitoDrop.botonPill("Demo & Progreso 2", TemaQuitoDrop.NAVY_PILL, Color.WHITE);
        btnDemo.addActionListener(e -> mostrarMenuDemo(btnDemo));

        controles.add(comboUsuarioActivo);
        controles.add(comboZona);
        controles.add(btnModoRol);
        controles.add(btnDemo);

        topRow.add(marca, BorderLayout.WEST);
        topRow.add(controles, BorderLayout.EAST);

        JPanel saludoBox = new JPanel();
        saludoBox.setOpaque(false);
        saludoBox.setLayout(new BoxLayout(saludoBox, BoxLayout.Y_AXIS));
        saludoBox.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 0));

        lblSaludoHero = new JLabel("Hola, Camila R.");
        lblSaludoHero.setFont(TemaQuitoDrop.FUENTE_HERO);
        lblSaludoHero.setForeground(Color.WHITE);
        lblSaludoHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        lblSubtituloHero = new JLabel("Eventos en Quito este fin de semana (4–6 de diciembre · Fiestas de Quito)");
        lblSubtituloHero.setFont(TemaQuitoDrop.FUENTE_NORMAL);
        lblSubtituloHero.setForeground(new Color(224, 231, 255));
        lblSubtituloHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        saludoBox.add(lblSaludoHero);
        saludoBox.add(lblSubtituloHero);

        hero.add(topRow, BorderLayout.NORTH);
        hero.add(saludoBox, BorderLayout.CENTER);

        JPanel aviso = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TemaQuitoDrop.AMBAR_BANNER_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        aviso.setOpaque(false);
        aviso.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        JLabel lblAviso = new JLabel("Agenda Fin de Semana Quito (4–6 dic 2026) · Quitofest, Teatros Municipales, Desfile Norte y Museos con TablaHash, Max-Heap, ArbolBST y Dijkstra.");
        lblAviso.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
        lblAviso.setForeground(TemaQuitoDrop.AMBAR_BANNER_FG);
        aviso.add(lblAviso, BorderLayout.CENTER);

        wrapper.add(hero);
        wrapper.add(Box.createVerticalStrut(8));
        wrapper.add(aviso);
        return wrapper;
    }

    private JPanel construirDockInferior() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setOpaque(false);

        navInferiorLayout = new CardLayout();
        panelNavInferior = new JPanel(navInferiorLayout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 22));
                g2.fillRoundRect(2, 3, getWidth() - 4, getHeight() - 4, 28, 28);
                g2.setColor(new Color(255, 255, 255, 248));
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 3, 28, 28);
                g2.setColor(TemaQuitoDrop.BORDE_SUAVE);
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 4, 28, 28);
                g2.dispose();
            }
        };
        panelNavInferior.setOpaque(false);
        panelNavInferior.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        JPanel dockAsistente = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 2));
        dockAsistente.setOpaque(false);
        dockAsistente.add(crearBotonNav(VISTA_INICIO, "Eventos", "INICIO"));
        dockAsistente.add(crearBotonNav(VISTA_MAPA, "Mapa", "MAPA"));
        dockAsistente.add(crearBotonNav(VISTA_PASES, "Mis pases", "PASES"));
        dockAsistente.add(crearBotonNav(VISTA_PERFIL, "Perfil", "PERFIL"));

        JPanel dockOrganizador = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 2));
        dockOrganizador.setOpaque(false);
        dockOrganizador.add(crearBotonNav(VISTA_LOCAL_PANEL, "Panel", "PANEL"));
        dockOrganizador.add(crearBotonNav(VISTA_LOCAL_QR, "Validar QR", "QR"));
        dockOrganizador.add(crearBotonNav(VISTA_LOCAL_CREAR, "Publicar evento", "CREAR"));

        panelNavInferior.add(dockAsistente, "ASISTENTE");
        panelNavInferior.add(dockOrganizador, "ORGANIZADOR");

        wrapper.add(panelNavInferior);
        return wrapper;
    }

    private JButton crearBotonNav(String vistaId, String texto, String iconoTipo) {
        JButton btn = new JButton(texto, IconosVectoriales.iconoNav(iconoTipo, 18, TemaQuitoDrop.TEXTO_SECUNDARIO));
        btn.putClientProperty("iconoTipo", iconoTipo);
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        btn.addActionListener(e -> navegarA(vistaId));
        botonesNav.put(vistaId, btn);
        return btn;
    }

    private void alternarModoRol() {
        modoAsistente = !modoAsistente;
        if (modoAsistente) {
            btnModoRol.setText("Modo Organizador");
            navInferiorLayout.show(panelNavInferior, "ASISTENTE");
            navegarA(VISTA_INICIO);
        } else {
            btnModoRol.setText("Modo Asistente");
            navInferiorLayout.show(panelNavInferior, "ORGANIZADOR");
            navegarA(VISTA_LOCAL_PANEL);
        }
    }

    private void navegarA(String vistaId) {
        this.vistaActual = vistaId;
        contenidoCardLayout.show(panelContenido, vistaId);
        for (Map.Entry<String, JButton> entry : botonesNav.entrySet()) {
            boolean activo = entry.getKey().equals(vistaId);
            JButton btn = entry.getValue();
            Color color = activo ? TemaQuitoDrop.INDIGO_PRIMARIO : TemaQuitoDrop.TEXTO_SECUNDARIO;
            btn.setForeground(color);
            String tipo = String.valueOf(btn.getClientProperty("iconoTipo"));
            btn.setIcon(IconosVectoriales.iconoNav(tipo, 18, color));
        }
        refrescarTodo();
    }

    private void mostrarMenuDemo(Component invoker) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem itemPico = new JMenuItem("Simular alta demanda (llenar cupos)");
        itemPico.addActionListener(e -> {
            int n = facade.simularHoraPico();
            refrescarTodo();
            JOptionPane.showMessageDialog(this, "Se simularon " + n + " nuevas reservas en eventos.", "Alta Demanda", JOptionPane.INFORMATION_MESSAGE);
        });

        JMenuItem itemInasistencia = new JMenuItem("Simular inasistencia (promover Waitlist)");
        itemInasistencia.addActionListener(e -> {
            String msg = facade.simularInasistenciaYReasignacion();
            refrescarTodo();
            JOptionPane.showMessageDialog(this, msg, "Smart Waitlist (Max-Heap)", JOptionPane.INFORMATION_MESSAGE);
        });

        JMenuItem itemVF = new JMenuItem("Abrir Verificación Progreso 2 (VF01 - VF06)");
        itemVF.addActionListener(e -> abrirDialogoVerificacion());

        JMenuItem itemReiniciar = new JMenuItem("Reiniciar agenda demo");
        itemReiniciar.addActionListener(e -> {
            facade.reiniciarDemo();
            refrescarTodo();
        });

        menu.add(itemPico);
        menu.add(itemInasistencia);
        menu.addSeparator();
        menu.add(itemVF);
        menu.addSeparator();
        menu.add(itemReiniciar);
        menu.show(invoker, 0, invoker.getHeight() + 4);
    }

    private void abrirDialogoVerificacion() {
        JDialog dialogo = new JDialog(this, "Verificación Funcional · Progreso 2 (ISWZ2102)", true);
        dialogo.setSize(940, 600);
        dialogo.setLocationRelativeTo(this);
        dialogo.setContentPane(new VerificacionPanel(facade));
        dialogo.setVisible(true);
    }

    // ==================== INICIO (EVENTOS QUITO) ====================

    private JPanel construirVistaInicio() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel barra = new JPanel(new BorderLayout(8, 4));
        barra.setOpaque(false);

        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        chipsPanel.setOpaque(false);
        chipsPanel.add(crearChipCategoria(null, "Todos"));
        for (CategoriaDrop cat : CategoriaDrop.values()) {
            String corto = switch (cat) {
                case MUSICA -> "Música";
                case TEATRO -> "Teatro";
                case CULTURA -> "Cultura";
                case DESFILES -> "Desfiles";
                case FERIAS -> "Ferias";
            };
            chipsPanel.add(crearChipCategoria(cat, corto));
        }

        JPanel ordenPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        ordenPanel.setOpaque(false);
        comboOrden = new JComboBox<>(CriterioOrden.values());
        comboOrden.addActionListener(e -> refrescarCatalogo());
        spinnerPrecioMax = new JSpinner(new SpinnerNumberModel(15.0, 0.0, 30.0, 1.0));
        spinnerPrecioMax.addChangeListener(e -> refrescarCatalogo());

        lblTituloFeed = new JLabel("Eventos (10)");
        lblTituloFeed.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        lblTituloFeed.setForeground(TemaQuitoDrop.TEXTO_OSCURO);

        ordenPanel.add(lblTituloFeed);
        ordenPanel.add(comboOrden);
        ordenPanel.add(new JLabel("Max $:"));
        ordenPanel.add(spinnerPrecioMax);

        barra.add(chipsPanel, BorderLayout.WEST);
        barra.add(ordenPanel, BorderLayout.EAST);

        gridEventos = new JPanel(new GridLayout(0, 2, 16, 16));
        gridEventos.setOpaque(false);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.add(gridEventos, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        panel.add(barra, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JButton crearChipCategoria(CategoriaDrop cat, String texto) {
        String key = cat == null ? "ALL" : cat.name();
        JButton btn = cat == null
                ? TemaQuitoDrop.botonPill(texto, TemaQuitoDrop.NAVY_PILL, Color.WHITE)
                : TemaQuitoDrop.botonPill(texto, Color.WHITE, TemaQuitoDrop.TEXTO_OSCURO);
        if (cat != null) {
            btn.setIcon(IconosVectoriales.paraCategoria(cat, 14, TemaQuitoDrop.INDIGO_PRIMARIO));
        }
        btn.addActionListener(e -> {
            this.categoriaSeleccionada = cat;
            actualizarEstiloChipsCategoria();
            refrescarCatalogo();
        });
        botonesCategoria.put(key, btn);
        return btn;
    }

    private void actualizarEstiloChipsCategoria() {
        String activeKey = categoriaSeleccionada == null ? "ALL" : categoriaSeleccionada.name();
        for (Map.Entry<String, JButton> entry : botonesCategoria.entrySet()) {
            boolean activo = entry.getKey().equals(activeKey);
            JButton btn = entry.getValue();
            btn.setBackground(activo ? TemaQuitoDrop.NAVY_PILL : Color.WHITE);
            btn.setForeground(activo ? Color.WHITE : TemaQuitoDrop.TEXTO_OSCURO);
            if (!"ALL".equals(entry.getKey())) {
                CategoriaDrop cat = CategoriaDrop.valueOf(entry.getKey());
                btn.setIcon(IconosVectoriales.paraCategoria(cat, 14, activo ? Color.WHITE : TemaQuitoDrop.INDIGO_PRIMARIO));
            }
            btn.repaint();
        }
    }

    private JPanel crearTarjetaEventoApp(CampaniaDrop c, LocalDateTime ahora) {
        PanelTarjeta card = new PanelTarjeta();
        card.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        card.setLayout(new BorderLayout(0, 8));

        String urgencia = c.getClasificacionUrgencia(ahora);
        Color colorUrg = switch (c.getEstado()) {
            case AGOTADA -> TemaQuitoDrop.AMBAR_ALERTA;
            case PROXIMA -> TemaQuitoDrop.INDIGO_PRIMARIO;
            case FINALIZADA -> Color.GRAY;
            default -> urgencia.contains("Últimos") ? TemaQuitoDrop.CORAL_URGENCIA : TemaQuitoDrop.ESMERALDA_EXITO;
        };

        BufferedImage foto = ImagenesDrop.obtenerImagen(c.getId(), c.getCategoria());
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                boolean pintada = ImagenesDrop.pintarCoverRedondeado(g2, foto, getWidth(), getHeight(), 18);
                if (!pintada) {
                    IconosVectoriales.pintarBannerDrop(
                            g2, getWidth(), getHeight(),
                            c.getCategoria(), c.getTitulo(),
                            c.esGratuito() ? "GRATIS" : "-" + (int) c.getPorcentajeDescuento() + "%", urgencia, colorUrg);
                }
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setPreferredSize(new Dimension(240, 142));
        banner.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        banner.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        banner.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarDetalleEvento(c);
            }
        });

        JPanel topPills = new JPanel(new BorderLayout());
        topPills.setOpaque(false);
        JPanel leftPills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftPills.setOpaque(false);
        String badgePrecio = c.esGratuito() ? "ENTRADA LIBRE" : "-" + (int) c.getPorcentajeDescuento() + "% OFF";
        Color fgPrecio = c.esGratuito() ? TemaQuitoDrop.ESMERALDA_EXITO : TemaQuitoDrop.INDIGO_PRIMARIO;
        leftPills.add(TemaQuitoDrop.crearPill(badgePrecio, Color.WHITE, fgPrecio));
        leftPills.add(TemaQuitoDrop.crearPill(urgencia, colorUrg, Color.WHITE));

        JLabel pillFecha = TemaQuitoDrop.crearPill(c.getHorarioEvento(), new Color(17, 24, 39, 185), Color.WHITE);
        topPills.add(leftPills, BorderLayout.WEST);
        topPills.add(pillFecha, BorderLayout.EAST);
        banner.add(topPills, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(2, 16, 0, 16));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        RutaOptima ruta = facade.getRutasService().calcularRuta(
                facade.getEstudianteActual().getNodoSectorId(),
                c.getComercio().getNodoSectorId());

        JPanel filaRecinto = new JPanel(new BorderLayout(8, 0));
        filaRecinto.setOpaque(false);
        filaRecinto.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel avatarRecinto = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(238, 242, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatarRecinto.setOpaque(false);
        avatarRecinto.setPreferredSize(new Dimension(34, 34));
        JLabel ico = new JLabel(IconosVectoriales.paraCategoria(c.getCategoria(), 18, TemaQuitoDrop.INDIGO_PRIMARIO), SwingConstants.CENTER);
        avatarRecinto.add(ico, BorderLayout.CENTER);

        JPanel textosRecinto = new JPanel();
        textosRecinto.setOpaque(false);
        textosRecinto.setLayout(new BoxLayout(textosRecinto, BoxLayout.Y_AXIS));
        JLabel lblNombreRecinto = new JLabel(c.getComercio().getNombre());
        lblNombreRecinto.setFont(TemaQuitoDrop.FUENTE_NEGRITA);
        lblNombreRecinto.setForeground(TemaQuitoDrop.TEXTO_OSCURO);
        JLabel lblTraslado = new JLabel(ruta.getTiempoTotalMinutos() + " min traslado · " + c.getComercio().getSector());
        lblTraslado.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
        lblTraslado.setForeground(TemaQuitoDrop.TEXTO_SECUNDARIO);
        textosRecinto.add(lblNombreRecinto);
        textosRecinto.add(lblTraslado);

        JPanel recintoLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        recintoLeft.setOpaque(false);
        recintoLeft.add(avatarRecinto);
        recintoLeft.add(textosRecinto);

        String tiempoTexto = switch (c.getEstado()) {
            case PROXIMA -> "Abre en " + (c.segundosHastaInicio(ahora) / 60) + " min";
            case FINALIZADA -> "Cerrado";
            default -> c.minutosRestantes(ahora) + " min";
        };
        JLabel pillTiempo = TemaQuitoDrop.crearPill(tiempoTexto, TemaQuitoDrop.ROSA_TIMER_BG, TemaQuitoDrop.ROSA_TIMER_FG);

        filaRecinto.add(recintoLeft, BorderLayout.CENTER);
        filaRecinto.add(pillTiempo, BorderLayout.EAST);

        JLabel lblTitulo = new JLabel(c.getTitulo());
        lblTitulo.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        lblTitulo.setForeground(TemaQuitoDrop.TEXTO_OSCURO);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        String htmlPrecio = c.esGratuito()
                ? "<html><b style='font-size:14px;color:#059669'>Gratuito con pase QR</b> <span style='color:#64748B'>· Cupo prioritario</span></html>"
                : String.format(
                        "<html><b style='font-size:15px;color:#4F46E5'>$%.2f</b>  <span style='text-decoration:line-through;color:#94A3B8'>$%.2f</span>  <span style='color:#059669;font-weight:bold'>Ahorras $%.2f</span></html>",
                        c.getPrecioConPase(), c.getPrecioNormal(), c.getAhorroPorPase());
        JLabel lblPrecio = new JLabel(htmlPrecio);
        lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);

        int disp = c.getLote().getCuposDisponibles();
        int max = c.getLote().getCapacidadMaxima();
        BarraCuposApp barra = new BarraCuposApp();
        barra.setValores(c.getLote().getCuposOcupados(), max,
                disp > 0 ? TemaQuitoDrop.INDIGO_PRIMARIO : TemaQuitoDrop.AMBAR_ALERTA);
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCupos = new JLabel(disp > 0
                ? "Quedan " + disp + " de " + max + " pases VIP"
                : "Agotado (" + max + "/" + max + ") · " + c.getLote().tamanioWaitlist() + " en lista de espera");
        lblCupos.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
        lblCupos.setForeground(disp > 0 ? TemaQuitoDrop.TEXTO_SECUNDARIO : TemaQuitoDrop.AMBAR_ALERTA);
        lblCupos.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel acciones = new JPanel(new BorderLayout(8, 0));
        acciones.setOpaque(false);
        acciones.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnReservar = c.getLote().estaAgotado()
                ? TemaQuitoDrop.botonPill("Unirme a la lista de espera", TemaQuitoDrop.AMBAR_ALERTA, Color.WHITE)
                : TemaQuitoDrop.botonGradiente("Reservar mi entrada");
        btnReservar.setEnabled(c.getEstado() == EstadoCampania.ACTIVA || c.getEstado() == EstadoCampania.AGOTADA);
        btnReservar.addActionListener(e -> ejecutarReservaConCelebracion(c));

        JButton btnMapa = TemaQuitoDrop.botonPill("Mapa", new Color(238, 242, 255), TemaQuitoDrop.INDIGO_PRIMARIO);
        btnMapa.addActionListener(e -> abrirEnMapaYCircuito(c));

        acciones.add(btnReservar, BorderLayout.CENTER);
        acciones.add(btnMapa, BorderLayout.EAST);

        body.add(filaRecinto);
        body.add(Box.createVerticalStrut(6));
        body.add(lblTitulo);
        body.add(Box.createVerticalStrut(3));
        body.add(lblPrecio);
        body.add(Box.createVerticalStrut(8));
        body.add(barra);
        body.add(Box.createVerticalStrut(4));
        body.add(lblCupos);
        body.add(Box.createVerticalStrut(10));
        body.add(acciones);

        card.add(banner, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void mostrarDetalleEvento(CampaniaDrop c) {
        LocalDateTime ahora = LocalDateTime.now();
        JDialog dlg = new JDialog(this, c.getComercio().getNombre() + " · Detalle del Evento", true);
        dlg.setSize(490, 560);
        dlg.setLocationRelativeTo(this);

        PanelFondoPastel bg = new PanelFondoPastel();
        bg.setLayout(new BorderLayout(0, 12));
        bg.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        BufferedImage foto = ImagenesDrop.obtenerImagen(c.getId(), c.getCategoria());
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                if (!ImagenesDrop.pintarCoverRedondeado(g2, foto, getWidth(), getHeight(), 18)) {
                    IconosVectoriales.pintarBannerDrop(g2, getWidth(), getHeight(), c.getCategoria(),
                            c.getTitulo(), c.esGratuito() ? "GRATIS" : "-" + (int) c.getPorcentajeDescuento() + "%",
                            c.getClasificacionUrgencia(ahora), TemaQuitoDrop.INDIGO_PRIMARIO);
                }
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setPreferredSize(new Dimension(450, 210));

        PanelTarjeta info = new PanelTarjeta();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        RutaOptima ruta = facade.getRutasService().calcularRuta(
                facade.getEstudianteActual().getNodoSectorId(),
                c.getComercio().getNodoSectorId());

        JLabel lblTit = new JLabel(c.getTitulo());
        lblTit.setFont(TemaQuitoDrop.FUENTE_TITULO);
        JLabel lblCom = new JLabel(c.getHorarioEvento() + " · " + c.getComercio().getNombre() + " (" + ruta.getTiempoTotalMinutos() + " min)");
        lblCom.setFont(TemaQuitoDrop.FUENTE_NEGRITA);
        lblCom.setForeground(TemaQuitoDrop.INDIGO_PRIMARIO);

        JLabel lblDesc = new JLabel("<html><body style='width:390px'>" + c.getDescripcion() + "<br><br>"
                + "<b>Ruta óptima (Dijkstra):</b> " + ruta.formatearCamino() + "<br>"
                + "<b>Ventana de validación QR:</b> " + c.getVentanaRedencionMinutos() + " min desde la emisión.</body></html>");
        lblDesc.setFont(TemaQuitoDrop.FUENTE_NORMAL);
        lblDesc.setForeground(TemaQuitoDrop.TEXTO_SECUNDARIO);

        String txtPrecio = c.esGratuito()
                ? "Acceso gratuito con pase QR digital (cupos limitados)"
                : String.format("Entrada con pase: $%.2f (Normal: $%.2f · Ahorras $%.2f)",
                        c.getPrecioConPase(), c.getPrecioNormal(), c.getAhorroPorPase());
        JLabel lblPrecio = new JLabel(txtPrecio);
        lblPrecio.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        lblPrecio.setForeground(TemaQuitoDrop.ESMERALDA_EXITO);

        info.add(lblTit);
        info.add(Box.createVerticalStrut(4));
        info.add(lblCom);
        info.add(Box.createVerticalStrut(10));
        info.add(lblDesc);
        info.add(Box.createVerticalStrut(12));
        info.add(lblPrecio);

        JPanel botones = new JPanel(new GridLayout(1, 2, 10, 0));
        botones.setOpaque(false);
        JButton btnVerMapa = TemaQuitoDrop.botonPill("Ver ruta y circuito", Color.WHITE, TemaQuitoDrop.INDIGO_PRIMARIO);
        btnVerMapa.addActionListener(e -> {
            dlg.dispose();
            abrirEnMapaYCircuito(c);
        });
        JButton btnReservar = c.getLote().estaAgotado()
                ? TemaQuitoDrop.botonPill("Unirme a Waitlist", TemaQuitoDrop.AMBAR_ALERTA, Color.WHITE)
                : TemaQuitoDrop.botonGradiente("Confirmar mi entrada");
        btnReservar.setEnabled(c.getEstado() == EstadoCampania.ACTIVA || c.getEstado() == EstadoCampania.AGOTADA);
        btnReservar.addActionListener(e -> {
            dlg.dispose();
            ejecutarReservaConCelebracion(c);
        });
        botones.add(btnVerMapa);
        botones.add(btnReservar);

        bg.add(banner, BorderLayout.NORTH);
        bg.add(info, BorderLayout.CENTER);
        bg.add(botones, BorderLayout.SOUTH);
        dlg.setContentPane(bg);
        dlg.setVisible(true);
    }

    private void ejecutarReservaConCelebracion(CampaniaDrop c) {
        ResultadoReserva res = facade.getReservasService().reclamarCupo(
                facade.getEstudianteActual(), c, LocalDateTime.now());
        refrescarTodo();

        if (!res.isExito()) {
            JOptionPane.showMessageDialog(this, res.getMensaje(), "QuitoDrop · Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (res.isAsignadoDirecto() && res.getPaseGenerado() != null) {
            PaseQR pase = res.getPaseGenerado();
            JDialog cele = new JDialog(this, "¡Entrada asegurada!", true);
            cele.setSize(410, 450);
            cele.setLocationRelativeTo(this);

            PanelFondoPastel bg = new PanelFondoPastel();
            bg.setLayout(new BorderLayout(0, 12));
            bg.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

            PanelTarjeta card = new PanelTarjeta();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

            JLabel pillOk = TemaQuitoDrop.crearPill("¡Entrada asegurada! Cupo #" + pase.getNumeroCupo() + " de " + c.getLote().getCapacidadMaxima(),
                    new Color(209, 250, 229), TemaQuitoDrop.ESMERALDA_EXITO);
            pillOk.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblNom = new JLabel(c.getTitulo());
            lblNom.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
            lblNom.setAlignmentX(Component.CENTER_ALIGNMENT);

            QrVisualPanel qr = new QrVisualPanel(pase.getToken(), 155);
            qr.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTok = new JLabel(pase.getToken());
            lblTok.setFont(new Font("Consolas", Font.BOLD, 18));
            lblTok.setForeground(TemaQuitoDrop.INDIGO_PRIMARIO);
            lblTok.setAlignmentX(Component.CENTER_ALIGNMENT);

            String infoCosto = c.esGratuito()
                    ? "Acceso gratuito · " + c.getHorarioEvento()
                    : String.format("Pagas $%.2f en puerta · %s", c.getPrecioConPase(), c.getHorarioEvento());
            JLabel lblHint = new JLabel(infoCosto);
            lblHint.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
            lblHint.setForeground(TemaQuitoDrop.TEXTO_SECUNDARIO);
            lblHint.setAlignmentX(Component.CENTER_ALIGNMENT);

            card.add(pillOk);
            card.add(Box.createVerticalStrut(10));
            card.add(lblNom);
            card.add(Box.createVerticalStrut(12));
            card.add(qr);
            card.add(Box.createVerticalStrut(8));
            card.add(lblTok);
            card.add(Box.createVerticalStrut(6));
            card.add(lblHint);

            JButton btnVerPases = TemaQuitoDrop.botonGradiente("Ver mi pase QR");
            btnVerPases.addActionListener(ev -> {
                cele.dispose();
                navegarA(VISTA_PASES);
            });

            bg.add(card, BorderLayout.CENTER);
            bg.add(btnVerPases, BorderLayout.SOUTH);
            cele.setContentPane(bg);
            cele.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, res.getMensaje(), "Smart Waitlist (Max-Heap)", JOptionPane.INFORMATION_MESSAGE);
            navegarA(VISTA_PASES);
        }
    }

    // ==================== MAPA & CIRCUITO MULTI-EVENTO ====================

    private JPanel construirVistaMapa() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);

        mapaGrafoPanel = new MapaGrafoPanel(facade.getGrafo());
        mapaGrafoPanel.setOnNodoSeleccionado((nodoId, esOrigen) -> {
            if (esOrigen) {
                seleccionarNodoEnCombo(comboOrigenMapa, nodoId);
            } else {
                seleccionarNodoEnCombo(comboDestinoMapa, nodoId);
            }
            recalcularRutaMapa();
        });

        PanelTarjeta mapaCard = new PanelTarjeta();
        mapaCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mapaCard.setLayout(new BorderLayout());
        mapaCard.add(mapaGrafoPanel, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.setPreferredSize(new Dimension(360, 0));
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.Y_AXIS));

        PanelTarjeta cardRuta = new PanelTarjeta();
        cardRuta.setLayout(new GridLayout(5, 2, 8, 6));
        comboOrigenMapa = new JComboBox<>();
        comboDestinoMapa = new JComboBox<>();
        spinnerSaltosBFS = new JSpinner(new SpinnerNumberModel(2, 1, 5, 1));
        JButton btnRuta = TemaQuitoDrop.botonGradiente("Calcular Dijkstra");
        btnRuta.addActionListener(e -> recalcularRutaMapa());

        lblResumenRuta = new JLabel("Selecciona origen y destino");
        lblResumenRuta.setFont(TemaQuitoDrop.FUENTE_PEQUENA);

        cardRuta.add(new JLabel("Origen:")); cardRuta.add(comboOrigenMapa);
        cardRuta.add(new JLabel("Destino:")); cardRuta.add(comboDestinoMapa);
        cardRuta.add(new JLabel("Radio BFS:")); cardRuta.add(spinnerSaltosBFS);
        cardRuta.add(new JLabel("Ruta óptima:")); cardRuta.add(btnRuta);
        cardRuta.add(lblResumenRuta); cardRuta.add(new JLabel(""));

        PanelTarjeta cardCircuito = new PanelTarjeta();
        cardCircuito.setLayout(new BorderLayout(8, 8));

        JPanel headC = new JPanel(new BorderLayout(4, 6));
        headC.setOpaque(false);
        JLabel lblC = new JLabel("Circuito Cultural (Multi-Evento)");
        lblC.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        comboEventoCircuito = new JComboBox<>();
        comboEventoCircuito.addActionListener(e -> actualizarCircuitoEventos());
        headC.add(lblC, BorderLayout.NORTH);
        headC.add(comboEventoCircuito, BorderLayout.SOUTH);

        panelTarjetasCircuito = new JPanel();
        panelTarjetasCircuito.setOpaque(false);
        panelTarjetasCircuito.setLayout(new BoxLayout(panelTarjetasCircuito, BoxLayout.Y_AXIS));

        JScrollPane scrollCircuito = new JScrollPane(panelTarjetasCircuito);
        scrollCircuito.setBorder(null);
        scrollCircuito.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollCircuito.setOpaque(false);
        scrollCircuito.getViewport().setOpaque(false);

        cardCircuito.add(headC, BorderLayout.NORTH);
        cardCircuito.add(scrollCircuito, BorderLayout.CENTER);

        derecha.add(cardRuta);
        derecha.add(Box.createVerticalStrut(12));
        derecha.add(cardCircuito);

        panel.add(mapaCard, BorderLayout.CENTER);
        panel.add(derecha, BorderLayout.EAST);
        return panel;
    }

    private void abrirEnMapaYCircuito(CampaniaDrop c) {
        seleccionarNodoEnCombo(comboOrigenMapa, facade.getEstudianteActual().getNodoSectorId());
        seleccionarNodoEnCombo(comboDestinoMapa, c.getComercio().getNodoSectorId());
        comboEventoCircuito.setSelectedItem(c);
        navegarA(VISTA_MAPA);
    }

    private void seleccionarNodoEnCombo(JComboBox<NodoUbicacion> combo, String nodoId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId().equals(nodoId)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // ==================== MIS PASES QR & WAITLIST ====================

    private JPanel construirVistaMisPases() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 0));
        panel.setOpaque(false);

        panelListaPases = new JPanel();
        panelListaPases.setOpaque(false);
        panelListaPases.setLayout(new BoxLayout(panelListaPases, BoxLayout.Y_AXIS));

        panelListaWaitlist = new JPanel();
        panelListaWaitlist.setOpaque(false);
        panelListaWaitlist.setLayout(new BoxLayout(panelListaWaitlist, BoxLayout.Y_AXIS));

        JScrollPane s1 = new JScrollPane(panelListaPases);
        s1.setBorder(BorderFactory.createTitledBorder("Mis pases QR activos"));
        s1.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s1.setOpaque(false);
        s1.getViewport().setOpaque(false);

        JScrollPane s2 = new JScrollPane(panelListaWaitlist);
        s2.setBorder(BorderFactory.createTitledBorder("Lista de espera inteligente (Max-Heap)"));
        s2.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s2.setOpaque(false);
        s2.getViewport().setOpaque(false);

        panel.add(s1);
        panel.add(s2);
        return panel;
    }

    private JPanel crearTarjetaPaseApp(PaseQR p, LocalDateTime ahora) {
        PanelTarjeta card = new PanelTarjeta();
        card.setLayout(new BorderLayout(14, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

        QrVisualPanel qr = new QrVisualPanel(p.getToken(), 120);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel pillEstado = TemaQuitoDrop.crearPill(
                p.getToken() + "  ·  " + p.getEstado().getEtiqueta(),
                p.getEstado() == EstadoPase.ACTIVO ? new Color(209, 250, 229) : new Color(241, 245, 249),
                p.getEstado() == EstadoPase.ACTIVO ? TemaQuitoDrop.ESMERALDA_EXITO : TemaQuitoDrop.TEXTO_SECUNDARIO);
        pillEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCamp = new JLabel("<html><body style='width:270px'>" + p.getCampania().getTitulo() + "</body></html>");
        lblCamp.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        lblCamp.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRecinto = new JLabel(p.getCampania().getComercio().getNombre() + " · " + p.getCampania().getHorarioEvento());
        lblRecinto.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
        lblRecinto.setForeground(TemaQuitoDrop.TEXTO_SECUNDARIO);
        lblRecinto.setAlignmentX(Component.LEFT_ALIGNMENT);

        String txtPago = p.getCampania().esGratuito()
                ? String.format("<html>Acceso gratuito · Cupo #%d · Vence en %d min</html>",
                        p.getNumeroCupo(), p.minutosRestantesParaCanje(ahora))
                : String.format("<html>Pagas: <b>$%.2f</b> · Ahorras: <b>$%.2f</b> · Vence en %d min</html>",
                        p.getCampania().getPrecioConPase(), p.getCampania().getAhorroPorPase(),
                        p.minutosRestantesParaCanje(ahora));
        JLabel lblPago = new JLabel(txtPago);
        lblPago.setFont(TemaQuitoDrop.FUENTE_PEQUENA);
        lblPago.setForeground(TemaQuitoDrop.INDIGO_PRIMARIO);
        lblPago.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(pillEstado);
        info.add(Box.createVerticalStrut(6));
        info.add(lblCamp);
        info.add(Box.createVerticalStrut(2));
        info.add(lblRecinto);
        info.add(Box.createVerticalStrut(6));
        info.add(lblPago);

        if (p.getEstado() == EstadoPase.ACTIVO) {
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            btns.setOpaque(false);
            btns.setAlignmentX(Component.LEFT_ALIGNMENT);
            JButton btnRuta = TemaQuitoDrop.botonPill("Cómo llegar", new Color(238, 242, 255), TemaQuitoDrop.INDIGO_PRIMARIO);
            btnRuta.addActionListener(e -> abrirEnMapaYCircuito(p.getCampania()));

            JButton btnCancelar = TemaQuitoDrop.botonPill(
                    "No podré ir · liberar", new Color(254, 226, 226), TemaQuitoDrop.CORAL_URGENCIA);
            btnCancelar.addActionListener(e -> {
                PaseQR promovido = facade.getReservasService().cancelarYPromover(p.getToken(), LocalDateTime.now());
                refrescarTodo();
                String msg = promovido != null
                        ? "Cupo liberado y reasignado automáticamente a " + promovido.getEstudiante().getNombre()
                        : "Cupo liberado y devuelto al evento.";
                JOptionPane.showMessageDialog(this, msg, "Cupo Liberado", JOptionPane.INFORMATION_MESSAGE);
            });
            btns.add(btnRuta);
            btns.add(btnCancelar);
            info.add(Box.createVerticalStrut(8));
            info.add(btns);
        }

        card.add(qr, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    // ==================== PERFIL & RANKING VIP ====================

    private JPanel construirVistaPerfil() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        PanelTarjeta headerPerfil = new PanelTarjeta();
        headerPerfil.setLayout(new BorderLayout(16, 12));

        JPanel userLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        userLeft.setOpaque(false);
        lblAvatarPerfil = TemaQuitoDrop.crearPill("CR", TemaQuitoDrop.INDIGO_PRIMARIO, Color.WHITE);
        lblAvatarPerfil.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNombrePerfil = new JLabel();
        lblNombrePerfil.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        userLeft.add(lblAvatarPerfil);
        userLeft.add(lblNombrePerfil);

        JPanel kpis = new JPanel(new GridLayout(1, 3, 12, 0));
        kpis.setOpaque(false);
        lblKpiAhorro = crearTileKpi();
        lblKpiReputacion = crearTileKpi();
        lblKpiFaltas = crearTileKpi();
        kpis.add(lblKpiAhorro);
        kpis.add(lblKpiReputacion);
        kpis.add(lblKpiFaltas);

        headerPerfil.add(userLeft, BorderLayout.NORTH);
        headerPerfil.add(kpis, BorderLayout.CENTER);

        panelListaRanking = new JPanel();
        panelListaRanking.setOpaque(false);
        panelListaRanking.setLayout(new BoxLayout(panelListaRanking, BoxLayout.Y_AXIS));

        JScrollPane scrollRank = new JScrollPane(panelListaRanking);
        scrollRank.setBorder(BorderFactory.createTitledBorder("Ranking VIP de asistentes (QuickSort)"));
        scrollRank.setOpaque(false);
        scrollRank.getViewport().setOpaque(false);

        panel.add(headerPerfil, BorderLayout.NORTH);
        panel.add(scrollRank, BorderLayout.CENTER);
        return panel;
    }

    private JLabel crearTileKpi() {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(248, 250, 252));
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaQuitoDrop.BORDE_SUAVE, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        return lbl;
    }

    // ==================== VISTAS ORGANIZADOR ====================

    private JPanel construirVistaOrganizadorPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        PanelTarjeta top = new PanelTarjeta();
        top.setLayout(new BorderLayout(12, 8));
        comboOrganizador = new JComboBox<>();
        for (ComercioOrganizador c : facade.getComercios()) {
            comboOrganizador.addItem(c);
        }
        comboOrganizador.addActionListener(e -> {
            facade.setComercioActual((ComercioOrganizador) comboOrganizador.getSelectedItem());
            refrescarVistaOrganizador();
        });

        panelKpisOrganizador = new JPanel(new GridLayout(1, 4, 10, 0));
        panelKpisOrganizador.setOpaque(false);

        top.add(comboOrganizador, BorderLayout.WEST);
        top.add(panelKpisOrganizador, BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 14, 0));
        centro.setOpaque(false);

        PanelTarjeta simCard = new PanelTarjeta();
        simCard.setLayout(new BorderLayout(8, 10));
        JPanel formSim = new JPanel(new GridLayout(6, 2, 8, 6));
        formSim.setOpaque(false);
        txtSimCosto = new JTextField("2.50");
        txtSimPrecioNormal = new JTextField("10.00");
        txtSimDescuento = new JTextField("35");
        txtSimCupos = new JTextField("15");
        txtSimCostosFijos = new JTextField("18.00");
        JButton btnSim = TemaQuitoDrop.botonGradiente("Simular punto de equilibrio");
        btnSim.addActionListener(e -> ejecutarSimuladorRentabilidad());

        formSim.add(new JLabel("Costo operativo/asistente ($):")); formSim.add(txtSimCosto);
        formSim.add(new JLabel("Entrada normal ($):")); formSim.add(txtSimPrecioNormal);
        formSim.add(new JLabel("Descuento (%):")); formSim.add(txtSimDescuento);
        formSim.add(new JLabel("Cupos VIP (K):")); formSim.add(txtSimCupos);
        formSim.add(new JLabel("Costos fijos evento ($):")); formSim.add(txtSimCostosFijos);
        formSim.add(new JLabel("Comisión: $0.50/canje")); formSim.add(btnSim);

        lblResultadoSimulador = new JLabel();
        lblResultadoSimulador.setFont(TemaQuitoDrop.FUENTE_NORMAL);

        simCard.add(new JLabel("Simulador de Viabilidad para Organizadores (Módulo 5)"), BorderLayout.NORTH);
        simCard.add(formSim, BorderLayout.CENTER);
        simCard.add(lblResultadoSimulador, BorderLayout.SOUTH);

        PanelTarjeta audCard = new PanelTarjeta();
        audCard.setLayout(new BorderLayout(8, 8));
        lblAuditoriaResumen = new JLabel();
        lblAuditoriaResumen.setVerticalAlignment(SwingConstants.TOP);
        JButton btnVerVF = TemaQuitoDrop.botonPill("Ejecutar Verificación VF01 - VF06", new Color(238, 242, 255), TemaQuitoDrop.INDIGO_PRIMARIO);
        btnVerVF.addActionListener(e -> abrirDialogoVerificacion());
        audCard.add(new JLabel("Estado de Estructuras en Memoria"), BorderLayout.NORTH);
        audCard.add(lblAuditoriaResumen, BorderLayout.CENTER);
        audCard.add(btnVerVF, BorderLayout.SOUTH);

        centro.add(simCard);
        centro.add(audCard);

        panel.add(top, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirVistaValidarQR() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        PanelTarjeta scannerCard = new PanelTarjeta();
        scannerCard.setLayout(new BoxLayout(scannerCard, BoxLayout.Y_AXIS));

        JLabel lblTit = new JLabel("Validar entrada QR en puerta del evento (TablaHash O(1))");
        lblTit.setFont(TemaQuitoDrop.FUENTE_SUBTITULO);
        lblTit.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filaInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filaInput.setOpaque(false);
        filaInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtTokenQR = new JTextField(14);
        txtTokenQR.setFont(new Font("Consolas", Font.BOLD, 18));
        JButton btnValidar = TemaQuitoDrop.botonGradiente("Validar entrada");
        btnValidar.addActionListener(e -> {
            ResultadoValidacionQR res = facade.getReservasService().validarYCanjearQR(txtTokenQR.getText(), LocalDateTime.now());
            lblResultadoValidacion.setText(res.getMensaje());
            lblResultadoValidacion.setForeground(res.isValido() ? TemaQuitoDrop.ESMERALDA_EXITO : TemaQuitoDrop.CORAL_URGENCIA);
            refrescarTodo();
        });

        JButton btnBarrido = TemaQuitoDrop.botonPill("Barrido expiración por lotes", TemaQuitoDrop.AMBAR_ALERTA, Color.WHITE);
        btnBarrido.addActionListener(e -> {
            int n = facade.getReservasService().barridoExpiracionPorLotes(LocalDateTime.now());
            refrescarTodo();
            JOptionPane.showMessageDialog(this, "Barrido completado: " + n + " pases vencidos reasignados.", "Barrido por Lotes", JOptionPane.INFORMATION_MESSAGE);
        });

        filaInput.add(txtTokenQR);
        filaInput.add(btnValidar);
        filaInput.add(btnBarrido);

        lblResultadoValidacion = new JLabel("Toca cualquier pase abajo para copiar su token QR al lector.");
        lblResultadoValidacion.setFont(TemaQuitoDrop.FUENTE_NEGRITA);
        lblResultadoValidacion.setAlignmentX(Component.LEFT_ALIGNMENT);

        scannerCard.add(lblTit);
        scannerCard.add(Box.createVerticalStrut(6));
        scannerCard.add(filaInput);
        scannerCard.add(lblResultadoValidacion);

        panelChipsTokens = new JPanel();
        panelChipsTokens.setOpaque(false);
        panelChipsTokens.setLayout(new BoxLayout(panelChipsTokens, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(panelChipsTokens);
        scroll.setBorder(BorderFactory.createTitledBorder("Pases emitidos en TablaHash"));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        panel.add(scannerCard, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirVistaCrearEvento() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 140, 10, 140));

        PanelTarjeta form = new PanelTarjeta();
        form.setLayout(new GridLayout(9, 2, 12, 10));

        txtNuevoTitulo = new JTextField("Noche Acústica & Serenata Quiteña");
        txtNuevaDesc = new JTextField("Concierto cultural de fin de semana con aforo prioritario por pases QR.");
        comboNuevaCategoria = new JComboBox<>(CategoriaDrop.values());
        txtNuevoPrecio = new JTextField("10.00");
        txtNuevoCosto = new JTextField("2.50");
        txtNuevoDescuento = new JTextField("30");
        spinnerNuevosCupos = new JSpinner(new SpinnerNumberModel(15, 5, 50, 1));
        spinnerNuevaDuracion = new JSpinner(new SpinnerNumberModel(60, 15, 240, 5));

        JButton btnPublicar = TemaQuitoDrop.botonGradiente("Publicar evento");
        btnPublicar.addActionListener(e -> publicarNuevoEventoDesdeFormulario());

        form.add(new JLabel("Nombre del evento:")); form.add(txtNuevoTitulo);
        form.add(new JLabel("Descripción / Artistas:")); form.add(txtNuevaDesc);
        form.add(new JLabel("Categoría:")); form.add(comboNuevaCategoria);
        form.add(new JLabel("Precio normal ($0 = gratis):")); form.add(txtNuevoPrecio);
        form.add(new JLabel("Costo operativo ($):")); form.add(txtNuevoCosto);
        form.add(new JLabel("Descuento (mín. 15% si es pago):")); form.add(txtNuevoDescuento);
        form.add(new JLabel("Cupos iniciales (mín. 5):")); form.add(spinnerNuevosCupos);
        form.add(new JLabel("Duración ventana (min):")); form.add(spinnerNuevaDuracion);
        form.add(new JLabel("Publicar en agenda:")); form.add(btnPublicar);

        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    // ==================== REFRESCO DE DATOS ====================

    private void refrescarTodo() {
        EstudianteUsuario est = facade.getEstudianteActual();
        lblSaludoHero.setText("Hola, " + est.getNombre());

        int pasesActivos = 0;
        for (PaseQR p : facade.getReservasService().obtenerPasesDeEstudiante(est.getId())) {
            if (p.getEstado() == EstadoPase.ACTIVO) {
                pasesActivos++;
            }
        }
        JButton btnPases = botonesNav.get(VISTA_PASES);
        if (btnPases != null) {
            btnPases.setText(pasesActivos > 0 ? "Mis pases (" + pasesActivos + ")" : "Mis pases");
        }

        refrescarCatalogo();
        refrescarCombosMapa();
        refrescarMisPases();
        refrescarPerfil();
        refrescarVistaOrganizador();
    }

    private void refrescarCatalogo() {
        LocalDateTime ahora = LocalDateTime.now();
        double precioMax = ((Number) spinnerPrecioMax.getValue()).doubleValue();
        CriterioOrden criterio = (CriterioOrden) comboOrden.getSelectedItem();

        List<CampaniaDrop> lista = facade.getCatalogoService().buscarYOrdenar(
                categoriaSeleccionada, 0.0, precioMax, criterio,
                facade.getEstudianteActual().getNodoSectorId(),
                facade.getGrafo(), ahora);

        lblSubtituloHero.setText(lista.size() + " eventos disponibles en Quito (4–6 dic) desde "
                + facade.getGrafo().obtenerNodo(facade.getEstudianteActual().getNodoSectorId()).getNombre());
        lblTituloFeed.setText("Eventos (" + lista.size() + ")");

        gridEventos.removeAll();
        for (CampaniaDrop c : lista) {
            gridEventos.add(crearTarjetaEventoApp(c, ahora));
        }
        gridEventos.revalidate();
        gridEventos.repaint();
    }

    private void refrescarCombosMapa() {
        NodoUbicacion selOrigen = (NodoUbicacion) comboOrigenMapa.getSelectedItem();
        NodoUbicacion selDestino = (NodoUbicacion) comboDestinoMapa.getSelectedItem();
        CampaniaDrop selCircuito = (CampaniaDrop) comboEventoCircuito.getSelectedItem();

        comboOrigenMapa.removeAllItems();
        comboDestinoMapa.removeAllItems();
        for (NodoUbicacion n : facade.getGrafo().obtenerTodosLosNodos()) {
            comboOrigenMapa.addItem(n);
            comboDestinoMapa.addItem(n);
        }
        seleccionarNodoEnCombo(comboOrigenMapa, selOrigen != null ? selOrigen.getId() : facade.getEstudianteActual().getNodoSectorId());
        seleccionarNodoEnCombo(comboDestinoMapa, selDestino != null ? selDestino.getId() : "N_CCE");

        comboEventoCircuito.removeAllItems();
        for (CampaniaDrop c : facade.getCatalogoService().obtenerTodas()) {
            comboEventoCircuito.addItem(c);
        }
        if (selCircuito != null) {
            comboEventoCircuito.setSelectedItem(selCircuito);
        }
        recalcularRutaMapa();
        actualizarCircuitoEventos();
    }

    private void recalcularRutaMapa() {
        NodoUbicacion origen = (NodoUbicacion) comboOrigenMapa.getSelectedItem();
        NodoUbicacion destino = (NodoUbicacion) comboDestinoMapa.getSelectedItem();
        if (origen == null || destino == null) {
            return;
        }
        int saltos = ((Number) spinnerSaltosBFS.getValue()).intValue();
        RutaOptima ruta = facade.getRutasService().calcularRuta(origen.getId(), destino.getId());
        List<NodoUbicacion> vecinosBFS = facade.getRutasService().buscarNodosCercanosBFS(origen.getId(), saltos);

        mapaGrafoPanel.actualizarVista(facade.getGrafo(), ruta, vecinosBFS, origen.getId(), destino.getId());
        lblResumenRuta.setText(String.format("<html><b>%d min</b> (%.1f km) · %d cerca (BFS)</html>",
                ruta.getTiempoTotalMinutos(), ruta.getDistanciaTotalMetros() / 1000.0, vecinosBFS.size()));
    }

    private void actualizarCircuitoEventos() {
        CampaniaDrop base = (CampaniaDrop) comboEventoCircuito.getSelectedItem();
        if (base == null) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();
        List<SugerenciaPlanCruzado> sugerencias = facade.getRutasService()
                .recomendarPlanCruzado(base, facade.getCatalogoService().obtenerTodas(), 3, ahora);

        panelTarjetasCircuito.removeAll();
        if (sugerencias.isEmpty()) {
            panelTarjetasCircuito.add(new JLabel("Sin otros eventos alcanzables a tiempo desde aquí."));
        } else {
            for (SugerenciaPlanCruzado s : sugerencias) {
                CampaniaDrop c = s.getCampaniaSugerida();
                JPanel item = new JPanel(new BorderLayout(6, 2));
                item.setBackground(new Color(248, 250, 255));
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(TemaQuitoDrop.BORDE_SUAVE, 1, true),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

                String precioTxt = c.esGratuito() ? "Gratis" : String.format("$%.2f (-%d%%)", c.getPrecioConPase(), (int) c.getPorcentajeDescuento());
                JLabel lbl = new JLabel(String.format(
                        "<html><body style='width:175px'><b>%s</b> (%s)<br><span style='color:#4F46E5'>%s</span> · %d min · Margen %d min</body></html>",
                        c.getTitulo(), c.getComercio().getNombre(),
                        precioTxt, s.getRuta().getTiempoTotalMinutos(), s.getMinutosMargenLlegada()));
                lbl.setFont(TemaQuitoDrop.FUENTE_PEQUENA);

                JButton btnVer = TemaQuitoDrop.botonPill("Ir", TemaQuitoDrop.INDIGO_PRIMARIO, Color.WHITE);
                btnVer.addActionListener(e -> {
                    seleccionarNodoEnCombo(comboOrigenMapa, base.getComercio().getNodoSectorId());
                    seleccionarNodoEnCombo(comboDestinoMapa, c.getComercio().getNodoSectorId());
                    recalcularRutaMapa();
                });

                item.add(lbl, BorderLayout.CENTER);
                item.add(btnVer, BorderLayout.EAST);
                panelTarjetasCircuito.add(item);
                panelTarjetasCircuito.add(Box.createVerticalStrut(6));
            }
        }
        panelTarjetasCircuito.revalidate();
        panelTarjetasCircuito.repaint();
    }

    private void refrescarMisPases() {
        LocalDateTime ahora = LocalDateTime.now();
        EstudianteUsuario est = facade.getEstudianteActual();

        panelListaPases.removeAll();
        List<PaseQR> pases = facade.getReservasService().obtenerPasesDeEstudiante(est.getId());
        if (pases.isEmpty()) {
            JLabel vacio = new JLabel("Aún no tienes pases activos. Reserva una entrada en Eventos.");
            vacio.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
            panelListaPases.add(vacio);
        } else {
            for (PaseQR p : pases) {
                panelListaPases.add(crearTarjetaPaseApp(p, ahora));
                panelListaPases.add(Box.createVerticalStrut(10));
            }
        }
        panelListaPases.revalidate();
        panelListaPases.repaint();

        panelListaWaitlist.removeAll();
        boolean tieneWaitlist = false;
        for (CampaniaDrop c : facade.getCatalogoService().obtenerTodas()) {
            int pos = c.getLote().obtenerPosicionEnWaitlist(est.getId());
            if (pos > 0) {
                tieneWaitlist = true;
                PanelTarjeta cardW = new PanelTarjeta();
                cardW.setLayout(new BorderLayout(8, 6));
                cardW.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

                JLabel lblW = new JLabel(String.format(
                        "<html><b>%s</b> · %s<br>Posición en Max-Heap: <b style='color:#4F46E5'>#%d</b> de %d en espera</html>",
                        c.getTitulo(), c.getComercio().getNombre(), pos, c.getLote().tamanioWaitlist()));
                JButton btnSalir = TemaQuitoDrop.botonPill("Salir", new Color(254, 226, 226), TemaQuitoDrop.CORAL_URGENCIA);
                btnSalir.addActionListener(e -> {
                    c.getLote().salirDeWaitlist(est.getId());
                    refrescarTodo();
                });

                cardW.add(lblW, BorderLayout.CENTER);
                cardW.add(btnSalir, BorderLayout.EAST);
                panelListaWaitlist.add(cardW);
                panelListaWaitlist.add(Box.createVerticalStrut(10));
            }
        }
        if (!tieneWaitlist) {
            JLabel vacioW = new JLabel("No estás en ninguna lista de espera.");
            vacioW.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
            panelListaWaitlist.add(vacioW);
        }
        panelListaWaitlist.revalidate();
        panelListaWaitlist.repaint();
    }

    private void refrescarPerfil() {
        LocalDateTime ahora = LocalDateTime.now();
        EstudianteUsuario est = facade.getEstudianteActual();
        String[] partes = est.getNombre().split(" ");
        String iniciales = partes.length >= 2
                ? ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase()
                : est.getNombre().substring(0, Math.min(2, est.getNombre().length())).toUpperCase();
        lblAvatarPerfil.setText(iniciales);

        String estadoTxt = est.estaBloqueado(ahora) ? "Bloqueado" : (est.estaDegradado(ahora) ? "Prioridad degradada (7d)" : "Confiable");
        lblNombrePerfil.setText(String.format("<html><b>%s</b><br><span style='color:#64748B;font-size:11px'>%s · %s</span></html>",
                est.getNombre(), est.getSemestre(), estadoTxt));

        lblKpiAhorro.setText(String.format("<html><center><b style='font-size:16px;color:#059669'>$%.2f</b><br>Ahorro en entradas</center></html>", est.getAhorroAcumulado()));
        lblKpiReputacion.setText(String.format("<html><center><b style='font-size:16px;color:#4F46E5'>%d pts</b><br>Reputación</center></html>", est.getPuntajeReputacion()));
        lblKpiFaltas.setText(String.format("<html><center><b style='font-size:16px;color:#D97706'>%d / 3</b><br>Inasistencias</center></html>", est.getInasistenciasConsecutivas()));

        panelListaRanking.removeAll();
        List<EstudianteUsuario> ranking = facade.getReputacionService().obtenerRankingVIP(facade.getEstudiantes());
        int pos = 1;
        for (EstudianteUsuario u : ranking) {
            if (u.getAsistenciasTotales() == 0 && u.getInasistenciasTotales() == 0 && pos > 6) {
                continue;
            }
            PanelTarjeta fila = new PanelTarjeta();
            fila.setLayout(new BorderLayout(10, 0));
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

            JLabel lblIzq = new JLabel(String.format("#%d  %s (%s)", pos++, u.getNombre(), u.getSemestre()));
            lblIzq.setFont(TemaQuitoDrop.FUENTE_NEGRITA);
            JLabel lblDer = TemaQuitoDrop.crearPill(
                    u.getPuntajeReputacion() + " pts · " + u.getAsistenciasTotales() + " eventos",
                    new Color(238, 242, 255), TemaQuitoDrop.INDIGO_PRIMARIO);

            fila.add(lblIzq, BorderLayout.CENTER);
            fila.add(lblDer, BorderLayout.EAST);
            panelListaRanking.add(fila);
            panelListaRanking.add(Box.createVerticalStrut(6));
        }
        panelListaRanking.revalidate();
        panelListaRanking.repaint();
    }

    private void refrescarVistaOrganizador() {
        ComercioOrganizador org = facade.getComercioActual();
        int res = 0;
        int can = 0;
        int wait = 0;
        for (CampaniaDrop c : facade.getCatalogoService().obtenerTodas()) {
            if (c.getComercio().getId().equals(org.getId())) {
                res += c.getLote().getCuposOcupados();
                wait += c.getLote().tamanioWaitlist();
                for (PaseQR p : c.getLote().getGanadores()) {
                    if (p.getEstado() == EstadoPase.CANJEADO) {
                        can++;
                    }
                }
            }
        }
        double pct = res > 0 ? (can * 100.0 / res) : 0.0;

        panelKpisOrganizador.removeAll();
        panelKpisOrganizador.add(crearTileTexto("Pases emitidos", String.valueOf(res), TemaQuitoDrop.INDIGO_PRIMARIO));
        panelKpisOrganizador.add(crearTileTexto("Asistieron", String.valueOf(can), TemaQuitoDrop.ESMERALDA_EXITO));
        panelKpisOrganizador.add(crearTileTexto("Waitlist", String.valueOf(wait), TemaQuitoDrop.AMBAR_ALERTA));
        panelKpisOrganizador.add(crearTileTexto("Asistencia", String.format("%.0f%%", pct), TemaQuitoDrop.VIOLETA_ACENTO));
        panelKpisOrganizador.revalidate();
        panelKpisOrganizador.repaint();

        lblAuditoriaResumen.setText(String.format(
                "<html>• <b>ArbolBST</b>: %d eventos indexados (rango O(log n))<br><br>"
                        + "• <b>TablaHash</b>: %d tokens QR (validación O(1))<br><br>"
                        + "• <b>Max-Heap</b>: promoción automática por reputación (O(log n))<br><br>"
                        + "• <b>GrafoSectorQuito</b>: %d recintos en Quito (Dijkstra + BFS)<br><br>"
                        + "• <b>MergeSort / QuickSort</b>: agenda y ranking VIP (O(n log n))</html>",
                facade.getCatalogoService().cantidadEnBST(),
                facade.getReservasService().cantidadTokensEnHash(),
                facade.getGrafo().cantidadNodos()));

        ejecutarSimuladorRentabilidad();

        panelChipsTokens.removeAll();
        for (PaseQR p : facade.getReservasService().obtenerTodosLosPases()) {
            PanelTarjeta row = new PanelTarjeta();
            row.setLayout(new BorderLayout(8, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

            JLabel lbl = new JLabel(String.format(
                    "<html><b>%s</b> · %s (%s) · %s</html>",
                    p.getToken(), p.getEstudiante().getNombre(), p.getCampania().getTitulo(), p.getEstado().getEtiqueta()));
            JButton btnCopiar = TemaQuitoDrop.botonPill("Usar token", new Color(238, 242, 255), TemaQuitoDrop.INDIGO_PRIMARIO);
            btnCopiar.addActionListener(e -> txtTokenQR.setText(p.getToken()));

            row.add(lbl, BorderLayout.CENTER);
            row.add(btnCopiar, BorderLayout.EAST);
            panelChipsTokens.add(row);
            panelChipsTokens.add(Box.createVerticalStrut(6));
        }
        panelChipsTokens.revalidate();
        panelChipsTokens.repaint();
    }

    private JLabel crearTileTexto(String titulo, String valor, Color color) {
        JLabel l = crearTileKpi();
        l.setText(String.format("<html><center><b style='font-size:14px;color:%s'>%s</b><br>%s</center></html>",
                String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()),
                valor, titulo));
        return l;
    }

    private void ejecutarSimuladorRentabilidad() {
        try {
            double costo = Double.parseDouble(txtSimCosto.getText().trim());
            double precioNormal = Double.parseDouble(txtSimPrecioNormal.getText().trim());
            double desc = Double.parseDouble(txtSimDescuento.getText().trim());
            int cupos = Integer.parseInt(txtSimCupos.getText().trim());
            double costosFijos = Double.parseDouble(txtSimCostosFijos.getText().trim());

            SimulacionRentabilidad sim = facade.getReputacionService().simularRentabilidad(
                    costo, precioNormal, desc, cupos, 20, costosFijos, 0.50);

            String eqTexto = sim.getPuntoEquilibrioCanjes() == Integer.MAX_VALUE
                    ? "Inalcanzable" : sim.getPuntoEquilibrioCanjes() + " entradas";
            lblResultadoSimulador.setText(String.format(
                    "<html><b>Precio pase:</b> $%.2f · <b>Equilibrio:</b> %s · <b>Utilidad 80%%:</b> $%.2f<br><span style='color:#4F46E5'>%s</span></html>",
                    sim.getPrecioConPase(), eqTexto, sim.getUtilidadProyectada80(), sim.getVeredicto()));
        } catch (NumberFormatException ex) {
            lblResultadoSimulador.setText("Ingresa valores numéricos válidos.");
        }
    }

    private void publicarNuevoEventoDesdeFormulario() {
        try {
            String titulo = txtNuevoTitulo.getText().trim();
            String desc = txtNuevaDesc.getText().trim();
            CategoriaDrop cat = (CategoriaDrop) comboNuevaCategoria.getSelectedItem();
            double precio = Double.parseDouble(txtNuevoPrecio.getText().trim());
            double costo = Double.parseDouble(txtNuevoCosto.getText().trim());
            double descuento = Double.parseDouble(txtNuevoDescuento.getText().trim());
            int cupos = ((Number) spinnerNuevosCupos.getValue()).intValue();
            int duracion = ((Number) spinnerNuevaDuracion.getValue()).intValue();

            CampaniaDrop creado = facade.publicarNuevoDrop(
                    titulo, desc, facade.getComercioActual(), cat,
                    precio, costo, descuento, cupos, duracion, 0);

            refrescarTodo();
            String txtPrecio = creado.esGratuito() ? "Gratuito" : "$" + creado.getPrecioConPase();
            JOptionPane.showMessageDialog(this,
                    "Evento publicado en ArbolBST: " + creado.getTitulo() + " (" + txtPrecio + ")",
                    "Evento Publicado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al publicar: " + ex.getMessage(),
                    "Reglas de Negocio", JOptionPane.ERROR_MESSAGE);
        }
    }
}
