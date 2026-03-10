package edu.upb.chatupb_v2.bl.message;

import java.util.regex.Pattern;

public class ConfirmacionLectura extends Message {
    private String idMensaje;

    public ConfirmacionLectura(String idMensaje) {
        super("008");
        this.idMensaje = idMensaje;
    }

    public static ConfirmacionLectura parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 2);
        String idM = (split.length > 1) ? split[1] : "";
        return new ConfirmacionLectura(idM);
    }

    @Override
    public String generarTrama() {
        return "008|" + idMensaje;
    }

    public String getIdMensaje() {
        return idMensaje;
    }
}