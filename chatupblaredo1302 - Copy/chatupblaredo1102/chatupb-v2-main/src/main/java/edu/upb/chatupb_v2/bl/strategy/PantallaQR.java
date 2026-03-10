package edu.upb.chatupb_v2.bl.strategy;

import javax.swing.*;
import java.awt.*;

public class PantallaQR {

    // Metodo que dibuja la ventana final del QR
    public static void mostrarQR(Component padre, String titulo, double importe, String red) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10)); // Diseño en forma de lista vertical
        panel.add(new JLabel("Escanea el siguiente QR para realizar el pago:", SwingConstants.CENTER));

        // Simulamos un QR visualmente
        JLabel lblQR = new JLabel("[ IMAGEN DEL CÓDIGO QR ]", SwingConstants.CENTER);
        lblQR.setOpaque(true);
        lblQR.setBackground(Color.WHITE);
        lblQR.setPreferredSize(new Dimension(200, 200));
        lblQR.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        panel.add(lblQR);

        // Agregamos el importe
        JLabel lblImporte = new JLabel(" Importe: " + importe, SwingConstants.CENTER);
        lblImporte.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(lblImporte);

        // CONDICIÓN MÁGICA: Si la red NO es null, la mostramos. Si es null (FIAT), no se agrega al panel.
        if (red != null && !red.trim().isEmpty()) {
            JLabel lblRed = new JLabel(" Red: " + red, SwingConstants.CENTER);
            lblRed.setFont(new Font("Arial", Font.ITALIC, 12));
            lblRed.setForeground(Color.BLUE);
            panel.add(lblRed);
        }

        // Mostramos el panel en una ventana de diálogo
        JOptionPane.showMessageDialog(padre, panel, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}