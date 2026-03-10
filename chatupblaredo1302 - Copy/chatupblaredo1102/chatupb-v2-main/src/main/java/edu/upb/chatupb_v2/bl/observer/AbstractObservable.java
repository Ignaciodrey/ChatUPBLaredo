package edu.upb.chatupb_v2.bl.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractObservable {

    private final List<AbstractObserver> observadores = new ArrayList<>();

    public void agregarObservador(AbstractObserver observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void notificarObservadores(Object evento) {
        for (AbstractObserver observador : observadores) {
            observador.update(evento);
        }
    }
}