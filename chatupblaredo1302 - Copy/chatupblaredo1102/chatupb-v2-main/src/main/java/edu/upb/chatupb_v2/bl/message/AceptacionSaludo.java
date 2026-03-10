package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class AceptacionSaludo extends Message {
    private String idUsuario;

    public AceptacionSaludo(String idUsuario) {
        super("005");
        this.idUsuario = idUsuario;
    }

    public static AceptacionSaludo parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 2);
        String id = (split.length > 1) ? split[1] : "ID_Desc";
        return new AceptacionSaludo(id);
    }

    @Override public String generarTrama() { return "005|" + idUsuario; }
    public String getIdUsuario() { return idUsuario; }
    public String getNombre() { return idUsuario; }
}