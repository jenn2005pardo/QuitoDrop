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
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Iconos vectoriales nítidos para categorías de eventos culturales, música, teatro, desfiles y ferias.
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
                    case MUSICA -> {
                        // Nota musical doble
                        g2.fillOval(2, size - 7, 5, 4);
                        g2.fillOval(size - 8, size - 8, 5, 4);
                        g2.drawLine(6, size - 5, 6, 3);
                        g2.drawLine(size - 4, size - 6, size - 4, 2);
                        g2.drawLine(6, 3, size - 4, 2);
                    }
                    case TEATRO -> {
                        // Máscara / escenario teatral
                        g2.drawRoundRect(2, 3, size - 4, size - 6, 6, 6);
                        g2.fillOval(5, 6, 2, 2);
                        g2.fillOval(size - 7, 6, 2, 2);
                        g2.drawArc(5, size / 2, size - 10, 4, 180, 180);
                    }
                    case CULTURA -> {
                        // Estrella cultural / festival
                        int[] xs = {size / 2, (int) (size * 0.62), size - 2, (int) (size * 0.7), (int) (size * 0.8),
                                size / 2, (int) (size * 0.2), (int) (size * 0.3), 2, (int) (size * 0.38)};
                        int[] ys = {2, (int) (size * 0.36), (int) (size * 0.38), (int) (size * 0.62), size - 2,
                                (int) (size * 0.78), size - 2, (int) (size * 0.62), (int) (size * 0.38), (int) (size * 0.36)};
                        g2.fillPolygon(xs, ys, 10);
                    }
                    case DESFILES -> {
                        // Bandera / recorrido festivo
                        g2.drawLine(4, 2, 4, size - 2);
                        g2.fillPolygon(new int[]{4, size - 2, 4}, new int[]{2, 6, 10}, 3);
                    }
                    case FERIAS -> {
                        // Columnas de museo / feria cultural
                        g2.drawPolygon(new int[]{2, size / 2, size - 2}, new int[]{6, 2, 6}, 3);
                        g2.drawLine(4, 6, 4, size - 3);
                        g2.drawLine(size / 2, 6, size / 2, size - 3);
                        g2.drawLine(size - 4, 6, size - 4, size - 3);
                        g2.drawLine(2, size - 3, size - 2, size - 3);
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
                    case "WHATSAPP" -> {
                        g2.drawOval(2, 2, size - 4, size - 5);
                        g2.fillPolygon(new int[]{4, 3, 8}, new int[]{size - 6, size - 2, size - 4}, 3);
                        g2.drawArc(5, 5, size - 10, size - 11, 200, 140);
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

    public static void pintarBannerDrop(Graphics2D g2, int w, int h, CategoriaDrop cat, String titulo, String descuentoText, String urgenciaText, Color colorUrgencia) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color c1;
        Color c2;
        switch (cat) {
            case MUSICA -> {
                c1 = new Color(99, 102, 241);
                c2 = new Color(168, 85, 247);
            }
            case TEATRO -> {
                c1 = new Color(190, 24, 93);
                c2 = new Color(124, 58, 237);
            }
            case CULTURA -> {
                c1 = new Color(217, 119, 6);
                c2 = new Color(239, 68, 68);
            }
            case DESFILES -> {
                c1 = new Color(14, 165, 233);
                c2 = new Color(79, 70, 229);
            }
            default -> {
                c1 = new Color(16, 185, 129);
                c2 = new Color(6, 182, 212);
            }
        }

        RoundRectangle2D clip = new RoundRectangle2D.Double(0, 0, w, h + 14, 16, 16);
        g2.setClip(clip);
        g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(255, 255, 255, 32));
        g2.fill(new Ellipse2D.Double(w - 95, -25, 120, 120));
        g2.fill(new Ellipse2D.Double(-25, h - 45, 90, 90));

        Icon bigIcon = paraCategoria(cat, 44, new Color(255, 255, 255, 210));
        bigIcon.paintIcon(null, g2, w - 66, (h - 44) / 2);

        g2.setClip(null);
    }
}
