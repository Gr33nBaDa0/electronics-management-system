package main;

import gui.DangNhap_GUI;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(DangNhap_GUI::hienSplashVaMoDangNhap);
    }
}
