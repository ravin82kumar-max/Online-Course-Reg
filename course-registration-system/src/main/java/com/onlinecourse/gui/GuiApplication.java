package com.onlinecourse.gui;

import javax.swing.SwingUtilities;

public class GuiApplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}
