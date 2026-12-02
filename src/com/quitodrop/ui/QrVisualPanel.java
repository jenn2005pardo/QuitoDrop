package com.quitodrop.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Renderiza una matriz QR determinística en Swing a partir del token único (ej. QD-1001).
 */
public class QrVisualPanel extends JPanel {

    private static final int TAMANIO_MATRIZ = 21;
    private final String token;

    public QrVisualPanel(String token, int tamanioPx) {
        this.token = token == null ? "QD-0000" : token;
        setPreferredSize(new Dimension(tamanioPx, tamanioPx));
        setMinimumSize(new Dimension(tamanioPx, tamanioPx));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int lado = Math.min(getWidth(), getHeight());
        int margen = 8;
        int celda = Math.max(2, (lado - 2 * margen) / TAMANIO_MATRIZ);
        int offsetX = (getWidth() - celda * TAMANIO_MATRIZ) / 2;
        int offsetY = (getHeight() - celda * TAMANIO_MATRIZ) / 2;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        boolean[][] matriz = generarMatriz(token);
        g2.setColor(TemaQuitoDrop.TEXTO_OSCURO);
        for (int fila = 0; fila < TAMANIO_MATRIZ; fila++) {
            for (int col = 0; col < TAMANIO_MATRIZ; col++) {
                if (matriz[fila][col]) {
                    g2.fillRect(offsetX + col * celda, offsetY + fila * celda, celda, celda);
                }
            }
        }
        g2.dispose();
    }

    private boolean[][] generarMatriz(String semilla) {
        boolean[][] m = new boolean[TAMANIO_MATRIZ][TAMANIO_MATRIZ];
        dibujarPatronLocalizacion(m, 0, 0);
        dibujarPatronLocalizacion(m, 0, TAMANIO_MATRIZ - 7);
        dibujarPatronLocalizacion(m, TAMANIO_MATRIZ - 7, 0);

        long hash = 1125899906842597L;
        for (int i = 0; i < semilla.length(); i++) {
            hash = 31 * hash + semilla.charAt(i);
        }

        for (int r = 0; r < TAMANIO_MATRIZ; r++) {
            for (int c = 0; c < TAMANIO_MATRIZ; c++) {
                if (enZonaLocalizacion(r, c)) {
                    continue;
                }
                hash ^= (hash << 13);
                hash ^= (hash >>> 7);
                hash ^= (hash << 17);
                m[r][c] = ((hash + r * 17L + c * 31L) & 1L) == 0;
            }
        }
        return m;
    }

    private boolean enZonaLocalizacion(int r, int c) {
        boolean topLeft = r < 8 && c < 8;
        boolean topRight = r < 8 && c >= TAMANIO_MATRIZ - 8;
        boolean bottomLeft = r >= TAMANIO_MATRIZ - 8 && c < 8;
        return topLeft || topRight || bottomLeft;
    }

    private void dibujarPatronLocalizacion(boolean[][] m, int filaInicio, int colInicio) {
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                boolean bordeExterno = r == 0 || r == 6 || c == 0 || c == 6;
                boolean centro = r >= 2 && r <= 4 && c >= 2 && c <= 4;
                m[filaInicio + r][colInicio + c] = bordeExterno || centro;
            }
        }
    }
}
