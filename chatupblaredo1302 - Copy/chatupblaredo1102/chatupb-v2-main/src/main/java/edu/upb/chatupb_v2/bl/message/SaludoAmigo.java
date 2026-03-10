package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class SaludoAmigo extends Message {
    private String idUsuario;

    public SaludoAmigo(String idUsuario) {
        super("004");
        this.idUsuario = idUsuario;
    }

    public static SaludoAmigo parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 2);
        String id = (split.length > 1) ? split[1] : "ID_Desc";
        return new SaludoAmigo(id);
    }

    @Override public String generarTrama() { return "004|" + idUsuario; }
    public String getIdUsuario() { return idUsuario; }
    public String getNombre() { return idUsuario; } // Devuelve el ID como nombre temporal
}