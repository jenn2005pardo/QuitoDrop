package com.quitodrop.ui;

import com.quitodrop.model.CategoriaDrop;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;

/**
 * Iconos vectoriales nítidos dibujados con Graphics2D para evitar fallos de fuentes emoji en Swing.
 */
public final class IconosVectoriales {

    private IconosVectoriales() {
    }

    public static Icon paraCategoria(CategoriaDrop cat, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (cat) {
                    case COMIDA_RAPIDA -> {
                        // Hamburguesa estilizada
                        g2.fill(new Arc2D.Double(2, 2, size - 4, size * 0.55, 0, 180, Arc2D.CHORD));
                        g2.fillRoundRect(2, (int) (size * 0.52), size - 4, 3, 2, 2);
                        g2.drawLine(2, (int) (size * 0.72), size - 2, (int) (size * 0.72));
                        g2.fillRoundRect(3, (int) (size * 0.76), size - 6, 3, 2, 2);
                    }
                    case COMIDA_SALUDABLE -> {
                        // Bowl saludable
                        g2.fill(new Arc2D.Double(2, size * 0.25, size - 4, size * 0.75, 180, 180, Arc2D.CHORD));
                        g2.drawOval((int) (size * 0.28), 3, 5, 5);
                        g2.drawOval((int) (size * 0.52), 2, 5, 5);
                    }
                    case VEGETARIANA -> {
                        // Hoja ecológica
                        GeneralPath hoja = new GeneralPath();
                        hoja.moveTo(size * 0.25, size * 0.8);
                        hoja.quadTo(size * 0.2, size * 0.2, size * 0.85, size * 0.15);
                        hoja.quadTo(size * 0.8, size * 0.75, size * 0.25, size * 0.8);
                        g2.fill(hoja);
                        g2.setColor(Color.WHITE);
                        g2.drawLine((int) (size * 0.32), (int) (size * 0.74), (int) (size * 0.72), (int) (size * 0.28));
                    }
                    case CAFE -> {
                        // Taza de café
                        g2.fillRoundRect(3, (int) (size * 0.35), size - 8, (int) (size * 0.52), 4, 4);
                        g2.drawArc(size - 7, (int) (size * 0.4), 5, 6, -90, 180);
                        g2.drawLine((int) (size * 0.35), 2, (int) (size * 0.35), (int) (size * 0.25));
                        g2.drawLine((int) (size * 0.58), 2, (int) (size * 0.58), (int) (size * 0.25));
                    }
                    case EVENTO_CULTURAL -> {
                        // Estrella / evento
                        int[] xs = {size / 2, (int) (size * 0.62), size - 2, (int) (size * 0.7), (int) (size * 0.8),
                                size / 2, (int) (size * 0.2), (int) (size * 0.3), 2, (int) (size * 0.38)};
                        int[] ys = {2, (int) (size * 0.36), (int) (size * 0.38), (int) (size * 0.62), size - 2,
                                (int) (size * 0.78), size - 2, (int) (size * 0.62), (int) (size * 0.38), (int) (size * 0.36)};
                        g2.fillPolygon(xs, ys, 10);
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon iconoNav(String tipo, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (tipo) {
                    case "INICIO" -> {
                        int[] xs = {2, size / 2, size - 2};
                        int[] ys = {(int) (size * 0.45), 2, (int) (size * 0.45)};
                        g2.drawPolyline(xs, ys, 3);
                        g2.drawRoundRect(4, (int) (size * 0.42), size - 8, (int) (size * 0.48), 3, 3);
                    }
                    case "MAPA" -> {
                        g2.drawPolygon(
                                new int[]{2, size / 3, (size * 2) / 3, size - 2, size - 2, (size * 2) / 3, size / 3, 2},
                                new int[]{4, 2, 5, 2, size - 4, size - 2, size - 5, size - 2}, 8);
                        g2.drawLine(size / 3, 2, size / 3, size - 5);
                        g2.drawLine((size * 2) / 3, 5, (size * 2) / 3, size - 2);
                    }
                    case "PASES" -> {
                        g2.drawRoundRect(2, 4, size - 4, size - 8, 5, 5);
                        g2.drawLine(size / 2, 5, size / 2, size - 5);
                        g2.fillOval(5, size / 2 - 2, 4, 4);
                    }
                    case "PERFIL" -> {
                        g2.drawOval(size / 2 - 3, 2, 6, 6);
                        g2.drawArc(3, (int) (size * 0.52), size - 6, size / 2, 0, 180);
                    }
                    case "PANEL" -> {
                        g2.drawLine(2, size - 3, size - 2, size - 3);
                        g2.fillRect(4, size / 2, 3, size / 2 - 3);
                        g2.fillRect(size / 2 - 1, 4, 3, size - 7);
                        g2.fillRect(size - 7, size / 3, 3, (size * 2) / 3 - 3);
                    }
                    case "QR" -> {
                        g2.drawRect(2, 2, 6, 6);
                        g2.drawRect(size - 8, 2, 6, 6);
                        g2.drawRect(2, size - 8, 6, 6);
                        g2.fillRect(size - 7, size - 7, 5, 5);
                    }
                    case "CREAR" -> {
                        g2.drawOval(2, 2, size - 4, size - 4);
                        g2.drawLine(size / 2, 6, size / 2, size - 6);
                        g2.drawLine(6, size / 2, size - 6, size / 2);
                    }
                    default -> g2.drawOval(3, 3, size - 6, size - 6);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /**
     * Dibuja un banner ilustrado atractivo para la cabecera de cada tarjeta de Flash Drop.
     */
    public static void pintarBannerDrop(Graphics2D g2, int w, int h, CategoriaDrop cat, String titulo, String descuentoText, String urgenciaText, Color colorUrgencia) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color c1;
        Color c2;
        switch (cat) {
            case COMIDA_RAPIDA -> {
                c1 = new Color(251, 146, 60);
                c2 = new Color(239, 68, 68);
            }
            case COMIDA_SALUDABLE -> {
                c1 = new Color(16, 185, 129);
                c2 = new Color(6, 182, 212);
            }
            case VEGETARIANA -> {
                c1 = new Color(34, 197, 94);
                c2 = new Color(21, 128, 61);
            }
            case CAFE -> {
                c1 = new Color(120, 53, 15);
                c2 = new Color(217, 119, 6);
            }
            default -> {
                c1 = new Color(99, 102, 241);
                c2 = new Color(168, 85, 247);
            }
        }

        RoundRectangle2D clip = new RoundRectangle2D.Double(0, 0, w, h + 14, 16, 16);
        g2.setClip(clip);
        g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g2.fillRect(0, 0, w, h);

        // Círculos decorativos suaves estilo app moderna
        g2.setColor(new Color(255, 255, 255, 32));
        g2.fill(new Ellipse2D.Double(w - 95, -25, 120, 120));
        g2.fill(new Ellipse2D.Double(-25, h - 45, 90, 90));
        g2.setColor(new Color(255, 255, 255, 20));
        g2.fill(new Ellipse2D.Double(w * 0.38, 10, 65, 65));

        // Icono grande centrado a la derecha como ilustración
        Icon bigIcon = paraCategoria(cat, 44, new Color(255, 255, 255, 210));
        bigIcon.paintIcon(null, g2, w - 66, (h - 44) / 2);

        g2.setClip(null);
    }
}
