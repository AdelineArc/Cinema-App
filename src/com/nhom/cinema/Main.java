package com.nhom.cinema;

import javax.swing.SwingUtilities;
import com.nhom.cinema.view.LoginFrame;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}