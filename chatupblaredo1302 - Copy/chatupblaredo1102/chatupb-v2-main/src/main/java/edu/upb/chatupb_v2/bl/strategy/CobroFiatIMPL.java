package edu.upb.chatupb_v2.bl.strategy;

import java.awt.Component;

public class CobroFiatIMPL implements ICobros {

    @Override
    public void cobrar(Component ventanaPadre, double importe) {
        // En FIAT, la red es nula
        String red = null;

        // Llamamos a nuestro dibujante de QR
        PantallaQR.mostrarQR(ventanaPadre, "Cobro con FIAT (QR Simple)", importe, red);
    }
}