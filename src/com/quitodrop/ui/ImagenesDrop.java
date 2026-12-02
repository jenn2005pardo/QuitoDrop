package com.quitodrop.ui;

import com.quitodrop.Main;
import com.quitodrop.model.CategoriaDrop;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga y cachea fotografías locales de los eventos de Quito en assets/images/,
 * dibujándolas con recorte proporcional (object-fit: cover) y esquinas redondeadas.
 */
public final class ImagenesDrop {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private ImagenesDrop() {
    }

    public static void limpiarCache() {
        CACHE.clear();
    }

    public static BufferedImage obtenerImagen(String campaniaId, CategoriaDrop categoria) {
        String nombreArchivo = resolverArchivo(campaniaId, categoria);
        if (CACHE.containsKey(nombreArchivo)) {
            return CACHE.get(nombreArchivo);
        }

        BufferedImage img = cargarPorNombre(nombreArchivo);
        if (img == null) {
            img = cargarPorNombre(fallbackPorCategoria(categoria));
        }
        CACHE.put(nombreArchivo, img);
        return img;
    }

    private static BufferedImage cargarPorNombre(String nombreArchivo) {
        try (InputStream is = ImagenesDrop.class.getResourceAsStream("/images/" + nombreArchivo)) {
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                if (img != null) {
                    return img;
                }
            }
        } catch (Exception ignored) {
        }

        File[] candidatos = new File[]{
                new File("assets/images/" + nombreArchivo),
                new File("QuitoDrop/assets/images/" + nombreArchivo),
                new File("../assets/images/" + nombreArchivo)
        };
        for (File f : candidatos) {
            if (f.exists() && f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        return img;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        try {
            URL loc = Main.class.getProtectionDomain().getCodeSource().getLocation();
            if (loc != null) {
                File base = new File(loc.toURI());
                File dir = base.isDirectory() ? base : base.getParentFile();
                for (int nivel = 0; nivel < 4 && dir != null; nivel++) {
                    File posible = new File(dir, "assets/images/" + nombreArchivo);
                    if (posible.exists() && posible.isFile()) {
                        BufferedImage img = ImageIO.read(posible);
                        if (img != null) {
                            return img;
                        }
                    }
                    dir = dir.getParentFile();
                }
            }
        } catch (Exception ignored) {
        }

        return null;
    }

    public static boolean pintarCoverRedondeado(Graphics2D g2, BufferedImage img, int w, int h, int radio) {
        if (img == null || w <= 0 || h <= 0) {
            return false;
        }
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double ratioImg = (double) img.getWidth() / img.getHeight();
        double ratioBox = (double) w / h;

        int sx1;
        int sy1;
        int sx2;
        int sy2;
        if (ratioImg > ratioBox) {
            int anchoRecorte = (int) Math.round(img.getHeight() * ratioBox);
            sx1 = (img.getWidth() - anchoRecorte) / 2;
            sx2 = sx1 + anchoRecorte;
            sy1 = 0;
            sy2 = img.getHeight();
        } else {
            int altoRecorte = (int) Math.round(img.getWidth() / ratioBox);
            sx1 = 0;
            sx2 = img.getWidth();
            sy1 = (img.getHeight() - altoRecorte) / 2;
            sy2 = sy1 + altoRecorte;
        }

        RoundRectangle2D clip = new RoundRectangle2D.Double(0, 0, w, h + radio, radio, radio);
        g2.setClip(clip);
        g2.drawImage(img, 0, 0, w, h, sx1, sy1, sx2, sy2, null);

        g2.setPaint(new GradientPaint(0, 0, new Color(15, 23, 42, 82), 0, h * 0.55f, new Color(15, 23, 42, 0)));
        g2.fillRect(0, 0, w, h);

        g2.setClip(null);
        return true;
    }

    private static String resolverArchivo(String campaniaId, CategoriaDrop cat) {
        if (campaniaId == null) {
            return fallbackPorCategoria(cat);
        }
        return switch (campaniaId) {
            case "DROP-01" -> "drop_01.jpg";
            case "DROP-02" -> "drop_02.jpg";
            case "DROP-03" -> "drop_03.jpg";
            case "DROP-04" -> "drop_04.jpg";
            case "DROP-05" -> "drop_05.jpg";
            case "DROP-06" -> "drop_06.jpg";
            case "DROP-07" -> "drop_07.jpg";
            case "DROP-08" -> "drop_08.jpg";
            case "DROP-09" -> "drop_09.jpg";
            case "DROP-10" -> "drop_10.jpg";
            default -> fallbackPorCategoria(cat);
        };
    }

    private static String fallbackPorCategoria(CategoriaDrop cat) {
        return switch (cat) {
            case MUSICA -> "drop_01.jpg";
            case TEATRO -> "drop_04.jpg";
            case CULTURA -> "drop_05.jpg";
            case DESFILES -> "drop_08.jpg";
            case FERIAS -> "drop_09.jpg";
        };
    }
}
