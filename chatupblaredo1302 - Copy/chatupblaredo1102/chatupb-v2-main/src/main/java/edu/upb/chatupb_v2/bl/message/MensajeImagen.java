package edu.upb.chatupb_v2.bl.message;
import java.util.UUID;
import java.util.regex.Pattern;

public class MensajeImagen extends Message {
    private String idUsuario;
    private String idMensaje;
    private String base64Image;

    // Cuando TÚ envías la imagen
    public MensajeImagen(String idUsuario, String base64Image) {
        super("021");
        this.idUsuario = idUsuario;
        this.idMensaje = UUID.randomUUID().toString();
        this.base64Image = base64Image;
    }

    // Cuando RECIBES la imagen
    private MensajeImagen(String idUsuario, String idMensaje, String base64Image) {
        super("021");
        this.idUsuario = idUsuario;
        this.idMensaje = idMensaje;
        this.base64Image = base64Image;
    }

    public static MensajeImagen parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 4);
        String idU = (split.length > 1 && !split[1].isEmpty()) ? split[1] : "ID_Desc";
        String idM = (split.length > 2 && !split[2].isEmpty()) ? split[2] : "ID_Msg";
        String base64 = (split.length > 3) ? split[3] : "";
        return new MensajeImagen(idU, idM, base64);
    }

    public String getBase64Image() { return base64Image; }
    public String getIdUsuario() { return idUsuario; }

    @Override
    public String generarTrama() {
        return "021|" + idUsuario + "|" + idMensaje + "|" + base64Image;
    }
}