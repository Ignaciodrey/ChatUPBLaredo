package edu.upb.chatupb_v2.bl.server;

import edu.upb.chatupb_v2.bl.observer.AbstractObservable;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;
import edu.upb.chatupb_v2.bl.security.CryptoUtil;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class SocketClient extends Thread {
    private final Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;
    private final AbstractObservable publicadorEventos = new AbstractObservable() {};

    // AQUÍ LLAVE
    private String llaveSecreta = null;

    private final boolean esServidor;
    private final List<String> colaMensajes = new ArrayList<>();

    // Constructor SERVIDOR
    public SocketClient(Socket socket) throws IOException {
        this.socket = socket;
        this.esServidor = true;
        inicializarFlujos();
    }

    // Constructor CLIENTE
    public SocketClient(String ip) throws IOException {
        this.socket = new Socket(ip, 1900);
        this.esServidor = false;
        inicializarFlujos();

        salida.println("014|Aes128,Aes256");
    }

    private void inicializarFlujos() throws IOException {
        this.salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
    }

    public String getIp() {
        if (socket != null && socket.getInetAddress() != null) {
            return socket.getInetAddress().getHostAddress();
        }
        return "";
    }

    public void agregarObservador(AbstractObserver observador) {
        publicadorEventos.agregarObservador(observador);
    }

    //Canal seguro
    public void send(String trama) throws Exception {
        if (socket != null && !socket.isClosed() && salida != null) {
            if (llaveSecreta == null) {
                colaMensajes.add(trama);
            } else {
                String cifrado = CryptoUtil.encriptar(trama, llaveSecreta);
                salida.println(cifrado);
            }
        }
    }

    private void enviarPendientes() throws Exception {
        for (String msg : colaMensajes) {
            send(msg);
        }
        colaMensajes.clear();
    }

    @Override
    public void run() {
        try {
            String tramaEntrante;
            while ((tramaEntrante = entrada.readLine()) != null) {

                // LA LLAVE
                if (llaveSecreta == null) {

                    if (esServidor && tramaEntrante.startsWith("014|")) {
                        System.out.println("Servidor: Recibí oferta de seguridad: " + tramaEntrante);

                        llaveSecreta = CryptoUtil.generarLlaveBase64(256);

                        String respuesta = "015|Aes256|" + llaveSecreta;
                        salida.println(respuesta);

                        //IMPRIMIMOS LA LLAVE GENERADA EN EL SERVIDOR

                        System.out.println(" SERVIDOR - LLAVE GENERADA: " + llaveSecreta);


                        enviarPendientes();
                        continue;

                    } else if (!esServidor && tramaEntrante.startsWith("015|")) {
                        String[] partes = tramaEntrante.split("\\|");
                        String protocoloElegido = partes[1];

                        llaveSecreta = partes[2];

                        // IMPRIMIMOS LA LLAVE RECIBIDA EN EL CLIENTE

                        System.out.println(" CLIENTE - LLAVE RECIBIDA: " + llaveSecreta);
                        System.out.println("Protocolo usado: " + protocoloElegido);


                        enviarPendientes();
                        continue;
                    }
                }

                // CHAT SEGURO
                String tramaLimpia = CryptoUtil.desencriptar(tramaEntrante, llaveSecreta);

                //cómo se ve encriptado vs desencriptado
                System.out.println(" Recibido cifrado: " + tramaEntrante);
               // System.out.println(" Desencriptado a: " + tramaLimpia);

                try {
                    publicadorEventos.notificarObservadores(tramaLimpia);
                } catch (Exception errorDeParseo) {
                    System.err.println("Trama corrupta: " + tramaLimpia);
                }
            }
        } catch (Exception e) {
            publicadorEventos.notificarObservadores("DESCONEXION");
            close();
        }
    }

    public void close() {
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();
        } catch (Exception e) {}
    }
}