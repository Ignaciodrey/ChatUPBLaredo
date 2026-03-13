package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class MessageFactory {
    public static Message crearMensaje(String trama) {
        if (trama == null || trama.isEmpty()) return null;

        // 1. Limpiamos caracteres invisibles que rompen la trama en la red
        trama = trama.replace("\0", "");
        trama = trama.replaceAll("[\\x00-\\x09\\x0B\\x0C\\x0E-\\x1F\\x7F]", "").trim();

        // 2. Buscamos el primer dígito "0" para cortar basura al inicio (Funciona para 007, 012, 021)
        int inicio = trama.indexOf("0");
        if (inicio > 0) {
            trama = trama.substring(inicio);
        }

        String[] split = trama.split(Pattern.quote("|"));
        String codigo = split[0].trim();

        // 3. Redirigimos al objeto correcto
        switch (codigo) {
            case "001": return Invitacion.parse(trama);
            case "002": return AceptacionInvitacion.parse(trama);
            case "003": return Rechazo.parse(trama);
            case "004": return SaludoAmigo.parse(trama);
            case "005": return AceptacionSaludo.parse(trama);
            case "006": return RechazoSaludo.parse(trama);
            case "007": return MensajeTexto.parse(trama);
            case "012": return ConfirmacionLectura.parse(trama);

            case "021": return MensajeImagen.parse(trama); // ¡AQUÍ ESTÁ LA MAGIA DE LA IMAGEN!

            default:
                // Si la trama está irreconocible, no rompemos el programa, solo devolvemos nulo
                System.err.println("Protocolo desconocido recibido: " + codigo);
                return null;
        }
    }
}