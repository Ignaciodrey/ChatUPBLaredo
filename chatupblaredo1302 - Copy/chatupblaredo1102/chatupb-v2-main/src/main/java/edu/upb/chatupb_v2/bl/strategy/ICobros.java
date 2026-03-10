package edu.upb.chatupb_v2.bl.strategy;

import java.awt.Component;

public interface ICobros {
    // Este método es el que las implementaciones deberán sobrescribir
    void cobrar(Component ventanaPadre, double importe);
}