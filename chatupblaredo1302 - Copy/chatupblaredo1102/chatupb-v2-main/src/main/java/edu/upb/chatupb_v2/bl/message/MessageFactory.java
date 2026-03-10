package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class MessageFactory {
    public static Message crearMensaje(String trama) {

        // buscamos dónde empieza realmente el protocolo "00" y cortamos la basura.
        int inicio = trama.indexOf("00");
        if (inicio > 0) {
            trama = trama.substring(inicio);
        }

        // ------------------------------------
        trama = trama.replace("\0", "");
        trama = trama.replaceAll("[\\x00-\\x09\\x0B\\x0C\\x0E-\\x1F\\x7F]", "").trim();


        String[] split = trama.split(Pattern.quote("|"));
        // El trim() elimina espacios invisibles que también suelen causar errores
        String codigo = split[0].trim();

        switch (codigo) {
            case "001": return Invitacion.parse(trama);
            case "002": return AceptacionInvitacion.parse(trama);
            case "003": return Rechazo.parse(trama);
            case "004": return SaludoAmigo.parse(trama);
            case "005": return AceptacionSaludo.parse(trama);
            case "006": return RechazoSaludo.parse(trama);
            case "007": return MensajeTexto.parse(trama);
            case "008": return ConfirmacionLectura.parse(trama); // <--- ¡NUEVA LÍNEA!
            default: throw new IllegalArgumentException("Código desconocido o basura: " + codigo);
        }
    }
}