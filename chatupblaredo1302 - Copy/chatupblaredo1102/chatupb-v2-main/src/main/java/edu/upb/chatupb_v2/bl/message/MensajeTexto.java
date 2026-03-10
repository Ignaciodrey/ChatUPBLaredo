package edu.upb.chatupb_v2.bl.message;
import java.util.UUID;
import java.util.regex.Pattern;

public class MensajeTexto extends Message {
    private String idUsuario;
    private String idMensaje;
    private String texto;

    // Constructor para cuando TÚ envías el mensaje
    public MensajeTexto(String idUsuario, String texto) {
        super("007");
        this.idUsuario = idUsuario;
        this.idMensaje = UUID.randomUUID().toString(); // Genera un ID único automáticamente
        this.texto = texto;
    }

    // Constructor para cuando RECIBES el mensaje
    private MensajeTexto(String idUsuario, String idMensaje, String texto) {
        super("007");
        this.idUsuario = idUsuario;
        this.idMensaje = idMensaje;
        this.texto = texto;
    }

    public static MensajeTexto parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 4);
        String idU = (split.length > 1 && !split[1].isEmpty()) ? split[1] : "ID_Desc";
        String idM = (split.length > 2 && !split[2].isEmpty()) ? split[2] : "ID_Msg";
        String txt = (split.length > 3) ? split[3] : ""; // Aquí se guardará el texto completo
        return new MensajeTexto(idU, idM, txt);
    }

    public String getIdMensaje() {
        return idMensaje;
    }

    @Override
    public String generarTrama() {
        return "007|" + idUsuario + "|" + idMensaje + "|" + texto;
    }

    public String getNombre() { return idUsuario; } // Para que la base de datos sepa de quién es
    public String getTexto() { return texto; }
    public String getIdUsuario() {
        return idUsuario;
    }
}