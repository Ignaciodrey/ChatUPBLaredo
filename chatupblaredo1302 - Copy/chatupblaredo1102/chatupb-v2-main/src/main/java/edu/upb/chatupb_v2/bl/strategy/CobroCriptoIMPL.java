package edu.upb.chatupb_v2.bl.strategy;

import java.awt.Component;

public class CobroCriptoIMPL implements ICobros {

    @Override
    public void cobrar(Component ventanaPadre, double importe) {
        // En CRIPTO, la red TIENE un valor (Ej: TRC20, BEP20, ERC20)
        String red = "TRC20 (Tron)";

        // Llamamos a nuestro dibujante de QR
        PantallaQR.mostrarQR(ventanaPadre, "Cobro con CRYPTO (Wallet QR)", importe, red);
    }
}