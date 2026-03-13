package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class ConfirmacionLectura extends Message {
    private String idUser;
    private String idRun;    // Este será el ID del mensaje que se está confirmando
    private String mensaje;  // Texto adicional requerido por tu protocolo

    public ConfirmacionLectura(String idUser, String idRun, String mensaje) {
        super("012");
        this.idUser = idUser;
        this.idRun = idRun;
        this.mensaje = mensaje;
    }

    public static ConfirmacionLectura parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 4);
        String u = (split.length > 1) ? split[1] : "ID";
        String r = (split.length > 2) ? split[2] : "ID_RUN";
        String m = (split.length > 3) ? split[3] : "Leido";
        return new ConfirmacionLectura(u, r, m);
    }

    @Override
    public String generarTrama() {
        return "012|" + idUser + "|" + idRun + "|" + mensaje;
    }

    public String getIdMensaje() {
        return idRun;
    }
}