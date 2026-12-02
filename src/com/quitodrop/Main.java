package com.quitodrop;

import com.quitodrop.service.QuitoDropFacade;
import com.quitodrop.ui.QuitoDropFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicación QuitoDrop.
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // Usa el LookAndFeel por defecto si Nimbus no está disponible
            }

            QuitoDropFacade facade = new QuitoDropFacade();
            QuitoDropFrame frame = new QuitoDropFrame(facade);
            frame.setVisible(true);
        });
    }
}
