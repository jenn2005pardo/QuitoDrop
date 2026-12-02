package com.quitodrop.ui;

import com.quitodrop.model.GrafoSectorQuito;
import com.quitodrop.model.GrafoSectorQuito.Arista;
import com.quitodrop.model.GrafoSectorQuito.RutaOptima;
import com.quitodrop.model.NodoUbicacion;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Lienzo de mapa vectorial moderno estilo OpenStreetMap/Leaflet para GrafoSectorQuito.
 * Clic izquierdo = Destino | Clic derecho (o Shift+clic) = Origen.
 */
public class MapaGrafoPanel extends JPanel {

    private GrafoSectorQuito grafo;
    private RutaOptima rutaResaltada;
    private Set<String> nodosBFS = new HashSet<>();
    private String nodoOrigenId;
    private String nodoDestinoId;
    private String nodoHoverId;
    private final Map<String, Point> posicionesPantalla = new HashMap<>();
    private BiConsumer<String, Boolean> onNodoSeleccionado;

    public MapaGrafoPanel(GrafoSectorQuito grafo) {
        this.grafo = grafo;
        setPreferredSize(new Dimension(620, 420));
        setBackground(new Color(243, 246, 249));
        setOpaque(false);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                String cercano = encontrarNodoEn(e.getX(), e.getY());
                if ((cercano == null && nodoHoverId != null) || (cercano != null && !cercano.equals(nodoHoverId))) {
                    nodoHoverId = cercano;
                    setCursor(Cursor.getPredefinedCursor(cercano != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String nodoId = encontrarNodoEn(e.getX(), e.getY());
                if (nodoId != null && onNodoSeleccionado != null) {
                    boolean comoOrigen = (e.getButton() == MouseEvent.BUTTON3) || e.isShiftDown();
                    onNodoSeleccionado.accept(nodoId, comoOrigen);
                }
            }
        });
    }

    public void setOnNodoSeleccionado(BiConsumer<String, Boolean> onNodoSeleccionado) {
        this.onNodoSeleccionado = onNodoSeleccionado;
    }

    public void actualizarVista(
            GrafoSectorQuito grafo,
            RutaOptima rutaResaltada,
            List<NodoUbicacion> vecinosBFS,
            String nodoOrigenId,
            String nodoDestinoId) {
        this.grafo = grafo;
        this.rutaResaltada = rutaResaltada;
        this.nodoOrigenId = nodoOrigenId;
        this.nodoDestinoId = nodoDestinoId;
        this.nodosBFS = new HashSet<>();
        if (vecinosBFS != null) {
            for (NodoUbicacion n : vecinosBFS) {
                nodosBFS.add(n.getId());
            }
        }
        repaint();
    }

    private String encontrarNodoEn(int x, int y) {
        for (Map.Entry<String, Point> entry : posicionesPantalla.entrySet()) {
            Point p = entry.getValue();
            if (p.distance(x, y) <= 20.0) {
                return entry.getKey();
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grafo == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setClip(new RoundRectangle2D.Double(0, 0, w, h, 16, 16));

        // Base mapa claro estilo Leaflet
        g2.setColor(new Color(241, 245, 249));
        g2.fillRect(0, 0, w, h);

        // Zonas verdes (parques / campus UDLA Park y El Batán)
        g2.setColor(new Color(209, 250, 229, 175));
        g2.fillRoundRect((int) (w * 0.65), (int) (h * 0.12), (int) (w * 0.28), (int) (h * 0.30), 28, 28);
        g2.fillRoundRect((int) (w * 0.08), (int) (h * 0.32), (int) (w * 0.20), (int) (h * 0.22), 24, 24);
        g2.fillRoundRect((int) (w * 0.12), (int) (h * 0.66), (int) (w * 0.24), (int) (h * 0.24), 26, 26);

        // Vías urbanas principales de fondo (Av. Granados, Eloy Alfaro, Redondel del Ciclista)
        g2.setColor(new Color(255, 255, 255, 220));
        g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) (w * 0.05), (int) (h * 0.44), (int) (w * 0.92), (int) (h * 0.30));
        g2.drawLine((int) (w * 0.15), (int) (h * 0.10), (int) (w * 0.22), (int) (h * 0.90));
        g2.drawLine((int) (w * 0.45), (int) (h * 0.12), (int) (w * 0.56), (int) (h * 0.88));
        g2.drawLine((int) (w * 0.72), (int) (h * 0.15), (int) (w * 0.88), (int) (h * 0.75));

        int padX = 72;
        int padY = 54;
        int anchoUtil = Math.max(120, w - 2 * padX);
        int altoUtil = Math.max(120, h - 2 * padY);

        posicionesPantalla.clear();
        for (NodoUbicacion n : grafo.obtenerTodosLosNodos()) {
            int cx = padX + (int) (n.getCoordX() * anchoUtil);
            int cy = padY + (int) (n.getCoordY() * altoUtil);
            posicionesPantalla.put(n.getId(), new Point(cx, cy));
        }

        Set<String> aristasEnRuta = construirParesRuta();
        Set<String> aristasDibujadas = new HashSet<>();

        // Aristas del grafo
        for (NodoUbicacion origen : grafo.obtenerTodosLosNodos()) {
            Point p1 = posicionesPantalla.get(origen.getId());
            for (Arista arista : grafo.obtenerVecinos(origen.getId())) {
                String parKey = clavePar(origen.getId(), arista.getDestinoId());
                if (aristasDibujadas.contains(parKey)) {
                    continue;
                }
                aristasDibujadas.add(parKey);

                Point p2 = posicionesPantalla.get(arista.getDestinoId());
                if (p2 == null) {
                    continue;
                }

                boolean esRuta = aristasEnRuta.contains(parKey);
                if (esRuta) {
                    g2.setColor(new Color(79, 70, 229, 55));
                    g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                    g2.setColor(TemaQuitoDrop.INDIGO_PRIMARIO);
                    g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                } else {
                    g2.setColor(new Color(148, 163, 184, 130));
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            1f, new float[]{4f, 4f}, 0f));
                }
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                int mx = (p1.x + p2.x) / 2;
                int my = (p1.y + p2.y) / 2;
                String etiqueta = arista.getMinutosCaminata() + " min";
                g2.setFont(new Font("Segoe UI", esRuta ? Font.BOLD : Font.PLAIN, 10));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(etiqueta) + 10;
                g2.setColor(esRuta ? TemaQuitoDrop.INDIGO_PRIMARIO : new Color(255, 255, 255, 230));
                g2.fillRoundRect(mx - tw / 2, my - 8, tw, 16, 10, 10);
                g2.setColor(esRuta ? Color.WHITE : TemaQuitoDrop.TEXTO_SECUNDARIO);
                g2.drawString(etiqueta, mx - tw / 2 + 5, my + 3);
            }
        }

        // Pines de ubicaciones
        for (NodoUbicacion nodo : grafo.obtenerTodosLosNodos()) {
            Point p = posicionesPantalla.get(nodo.getId());
            boolean esOrigen = nodo.getId().equals(nodoOrigenId);
            boolean esDestino = nodo.getId().equals(nodoDestinoId);
            boolean esHover = nodo.getId().equals(nodoHoverId);
            boolean enRuta = estaNodoEnRuta(nodo.getId());
            boolean enBFS = nodosBFS.contains(nodo.getId());

            if (enBFS) {
                g2.setColor(new Color(6, 182, 212, 48));
                g2.fillOval(p.x - 24, p.y - 24, 48, 48);
            }
            if (esOrigen || esDestino || esHover) {
                g2.setColor(new Color(79, 70, 229, 75));
                g2.fillOval(p.x - 20, p.y - 20, 40, 40);
            }

            Color colorNodo = switch (nodo.getTipo()) {
                case CAMPUS -> TemaQuitoDrop.INDIGO_PRIMARIO;
                case ESCENARIO -> TemaQuitoDrop.VIOLETA_ACENTO;
                case TEATRO -> TemaQuitoDrop.AMBAR_ALERTA;
                case FERIA_MUSEO -> TemaQuitoDrop.ESMERALDA_EXITO;
            };
            if (esDestino) {
                colorNodo = TemaQuitoDrop.CORAL_URGENCIA;
            }

            // Sombra pin
            int r = (esOrigen || esDestino || enRuta || esHover) ? 13 : 10;
            g2.setColor(new Color(15, 23, 42, 35));
            g2.fillOval(p.x - r + 1, p.y - r + 2, r * 2, r * 2);

            g2.setColor(colorNodo);
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            // Punto blanco interior
            g2.fillOval(p.x - 3, p.y - 3, 6, 6);

            String nombre = acortarNombre(nodo.getNombre());
            g2.setFont(new Font("Segoe UI", (esOrigen || esDestino || esHover) ? Font.BOLD : Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            int lw = fm.stringWidth(nombre) + 12;
            int lx = Math.max(6, Math.min(w - lw - 6, p.x - lw / 2));
            int ly = p.y + r + 16;

            g2.setColor(new Color(255, 255, 255, 240));
            g2.fillRoundRect(lx, ly - 12, lw, 17, 10, 10);
            g2.setColor(TemaQuitoDrop.TEXTO_OSCURO);
            g2.drawString(nombre, lx + 6, ly);
        }

        // Píldora de ayuda arriba
        g2.setColor(new Color(255, 255, 255, 235));
        g2.fillRoundRect(12, 10, 385, 24, 14, 14);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(TemaQuitoDrop.TEXTO_OSCURO);
        g2.drawString("Toca un pin: Clic izq = Destino  ·  Clic der / Shift+clic = Origen", 22, 26);

        dibujarLeyenda(g2, h);
        g2.setClip(null);
        g2.dispose();
    }

    private void dibujarLeyenda(Graphics2D g2, int h) {
        g2.setColor(new Color(255, 255, 255, 235));
        g2.fillRoundRect(12, h - 34, 415, 24, 14, 14);
        int x = 22;
        int y = h - 18;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dibujarItemLeyenda(g2, x, y, TemaQuitoDrop.INDIGO_PRIMARIO, "Campus");
        dibujarItemLeyenda(g2, x + 76, y, TemaQuitoDrop.VIOLETA_ACENTO, "Escenario");
        dibujarItemLeyenda(g2, x + 158, y, TemaQuitoDrop.AMBAR_ALERTA, "Teatro");
        dibujarItemLeyenda(g2, x + 220, y, TemaQuitoDrop.ESMERALDA_EXITO, "Feria");
        dibujarItemLeyenda(g2, x + 276, y, TemaQuitoDrop.CORAL_URGENCIA, "Destino");
        dibujarItemLeyenda(g2, x + 345, y, TemaQuitoDrop.CIAN_RUTA, "BFS");
    }

    private void dibujarItemLeyenda(Graphics2D g2, int x, int y, Color color, String texto) {
        g2.setColor(color);
        g2.fillOval(x, y - 9, 9, 9);
        g2.setColor(TemaQuitoDrop.TEXTO_OSCURO);
        g2.drawString(texto, x + 13, y);
    }

    private Set<String> construirParesRuta() {
        Set<String> pares = new HashSet<>();
        if (rutaResaltada == null || !rutaResaltada.isAlcanzable()) {
            return pares;
        }
        List<NodoUbicacion> rec = rutaResaltada.getRecorrido();
        for (int i = 0; i < rec.size() - 1; i++) {
            pares.add(clavePar(rec.get(i).getId(), rec.get(i + 1).getId()));
        }
        return pares;
    }

    private boolean estaNodoEnRuta(String nodoId) {
        if (rutaResaltada == null || !rutaResaltada.isAlcanzable()) {
            return false;
        }
        for (NodoUbicacion n : rutaResaltada.getRecorrido()) {
            if (n.getId().equals(nodoId)) {
                return true;
            }
        }
        return false;
    }

    private String clavePar(String a, String b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    private String acortarNombre(String nombre) {
        if (nombre.length() <= 21) {
            return nombre;
        }
        return nombre.substring(0, 19) + "…";
    }
}
