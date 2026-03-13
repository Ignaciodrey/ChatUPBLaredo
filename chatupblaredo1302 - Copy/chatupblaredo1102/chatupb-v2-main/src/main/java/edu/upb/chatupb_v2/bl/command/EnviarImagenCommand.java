package edu.upb.chatupb_v2.bl.command;

import edu.upb.chatupb_v2.bl.mediator.ChatMediator;
import edu.upb.chatupb_v2.bl.message.MensajeImagen;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Base64;

public class EnviarImagenCommand implements ICommand {
    private File archivoImagen;
    private String idUsuario;

    public EnviarImagenCommand(File archivoImagen, String idUsuario) {
        this.archivoImagen = archivoImagen;
        this.idUsuario = idUsuario;
    }

    @Override
    public void execute() throws Exception {
        // 1. Leemos la imagen usando ImageIO para poder manipularla
        BufferedImage imagenOriginal = ImageIO.read(archivoImagen);
        if (imagenOriginal == null) {
            throw new Exception("El archivo seleccionado no es válido o está corrupto.");
        }

        // 2. Calculamos el nuevo tamaño (Máximo 600px de ancho para no saturar la red)
        int maxWidth = 600;
        int width = imagenOriginal.getWidth();
        int height = imagenOriginal.getHeight();

        if (width > maxWidth) {
            height = (height * maxWidth) / width;
            width = maxWidth;
        }

        // 3. Dibujamos la imagen en el nuevo tamaño más pequeño
        // Usamos TYPE_INT_RGB para evitar problemas con las transparencias de los PNG
        BufferedImage imagenEscalada = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = imagenEscalada.createGraphics();
        g2d.setColor(Color.WHITE); // Fondo blanco por si era un PNG transparente
        g2d.fillRect(0, 0, width, height);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(imagenOriginal, 0, 0, width, height, null);
        g2d.dispose();

        // 4. Convertimos la imagen ya achicada a bytes (en formato JPG comprimido)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(imagenEscalada, "jpg", baos);
        byte[] imageBytes = baos.toByteArray();

        // 5. Ahora sí, convertimos a texto Base64
        // El replaceAll quita saltos de línea fantasmas que rompen el println() del socket
        String base64Image = Base64.getEncoder().encodeToString(imageBytes).replaceAll("[\\n\\r]", "");

        // 6. Creamos la trama 021 y se la pasamos al Mediador para enviar
        MensajeImagen msg = new MensajeImagen(idUsuario, base64Image);
        ChatMediator.getInstance().enviarMensajeImagen(msg);

        System.out.println("Imagen comprimida y enviada con éxito. Tamaño Base64: " + base64Image.length() + " caracteres.");
    }
}