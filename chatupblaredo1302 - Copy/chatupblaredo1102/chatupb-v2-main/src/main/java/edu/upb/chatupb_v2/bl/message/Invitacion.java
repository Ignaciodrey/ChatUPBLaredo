package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class Invitacion extends Message {
    private String idUsuario;
    private String nombre;

    public Invitacion(String idUsuario, String nombre) {
        super("001");
        this.idUsuario = idUsuario;
        this.nombre = nombre;
    }

    public static Invitacion parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 3);
        String id = (split.length > 1) ? split[1] : "ID";
        String nom = (split.length > 2) ? split[2] : "Desconocido";
        return new Invitacion(id, nom);
    }

    @Override public String generarTrama() { return "001|" + idUsuario + "|" + nombre; }
    public String getNombre() { return nombre; }
}