package com.quitodrop.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Sistema de diseño visual inspirado en la app móvil/web Quickito:
 * fondo pastel lavanda-rosa, cabecera índigo-violeta, chips tipo píldora y tarjetas limpias.
 */
public final class TemaQuitoDrop {

    public static final Color FONDO_PASTEL_TOP = new Color(235, 238, 255);
    public static final Color FONDO_PASTEL_BOTTOM = new Color(252, 234, 246);
    public static final Color FONDO_APP = new Color(243, 244, 253);

    public static final Color TARJETA_BLANCA = Color.WHITE;
    public static final Color BORDE_SUAVE = new Color(228, 231, 245);

    public static final Color INDIGO_PRIMARIO = new Color(79, 70, 229);
    public static final Color VIOLETA_ACENTO = new Color(124, 58, 237);
    public static final Color NAVY_PILL = new Color(17, 24, 39);
    public static final Color CORAL_URGENCIA = new Color(239, 68, 68);
    public static final Color ROSA_TIMER_BG = new Color(254, 226, 236);
    public static final Color ROSA_TIMER_FG = new Color(190, 24, 93);
    public static final Color AMBAR_ALERTA = new Color(245, 158, 11);
    public static final Color AMBAR_BANNER_BG = new Color(254, 243, 199);
    public static final Color AMBAR_BANNER_FG = new Color(146, 64, 14);
    public static final Color ESMERALDA_EXITO = new Color(16, 185, 129);
    public static final Color CIAN_RUTA = new Color(6, 182, 212);

    public static final Color TEXTO_OSCURO = new Color(17, 24, 39);
    public static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);

    public static final Font FUENTE_HERO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 11);

    private TemaQuitoDrop() {
    }

    public static JButton botonGradiente(String texto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(new Color(203, 213, 225));
                } else {
                    Color c1 = getModel().isRollover() ? new Color(67, 56, 202) : INDIGO_PRIMARIO;
                    Color c2 = getModel().isRollover() ? new Color(109, 40, 217) : VIOLETA_ACENTO;
                    g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), 0, c2));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        estilizarBotonBase(btn, Color.WHITE, 9, 18);
        return btn;
    }

    public static JButton botonPill(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isRollover() ? fondo.darker() : fondo;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                if (fondo.equals(Color.WHITE)) {
                    g2.setColor(BORDE_SUAVE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        estilizarBotonBase(btn, textoColor, 7, 14);
        return btn;
    }

    public static JButton botonPrimario(String texto) {
        return botonGradiente(texto);
    }

    public static JButton botonSecundario(String texto, Color fondo, Color textoColor) {
        return botonPill(texto, fondo, textoColor);
    }

    private static void estilizarBotonBase(JButton btn, Color fg, int padV, int padH) {
        btn.setFont(FUENTE_NEGRITA);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
    }

    public static JLabel crearPill(String texto, Color fondo, Color textoColor) {
        JLabel lbl = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setOpaque(false);
        lbl.setBackground(fondo);
        lbl.setForeground(textoColor);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    public static JLabel crearBadge(String texto, Color fondo, Color textoColor) {
        return crearPill(texto, fondo, textoColor);
    }

    public static Border bordeTarjeta() {
        return BorderFactory.createEmptyBorder(14, 16, 14, 16);
    }

    /**
     * Fondo degradado pastel suave estilo Quickito.
     */
    public static class PanelFondoPastel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, FONDO_PASTEL_TOP, getWidth(), getHeight(), FONDO_PASTEL_BOTTOM));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tarjeta blanca moderna con sombra difusa y esquinas redondeadas de 18px.
     */
    public static class PanelTarjeta extends JPanel {
        private final Color fondo;
        private final Color borde;
        private final int radio;

        public PanelTarjeta() {
            this(TARJETA_BLANCA, BORDE_SUAVE, 18);
        }

        public PanelTarjeta(Color fondo, Color borde, int radio) {
            this.fondo = fondo;
            this.borde = borde;
            this.radio = radio;
            setOpaque(false);
            setBorder(bordeTarjeta());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(79, 70, 229, 16));
            g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 5, radio, radio);

            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 4, radio, radio);
            if (borde != null) {
                g2.setColor(borde);
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 5, radio, radio);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Barra de progreso redondeada y estilizada para mostrar cupos restantes.
     */
    public static class BarraCuposApp extends JPanel {
        private int ocupados;
        private int capacidad = 15;
        private Color colorBarra = INDIGO_PRIMARIO;

        public BarraCuposApp() {
            setOpaque(false);
            setPreferredSize(new java.awt.Dimension(120, 8));
        }

        public void setValores(int ocupados, int capacidad, Color color) {
            this.ocupados = ocupados;
            this.capacidad = Math.max(1, capacidad);
            this.colorBarra = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(0, 0, w, h, h, h);

            int fillW = (int) Math.round((double) ocupados / capacidad * w);
            fillW = Math.max(h, Math.min(w, fillW));
            g2.setColor(colorBarra);
            g2.fillRoundRect(0, 0, fillW, h, h, h);
            g2.dispose();
        }
    }
}
