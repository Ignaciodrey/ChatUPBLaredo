package edu.upb.chatupb_v2.bl.server;

import edu.upb.chatupb_v2.bl.observer.AbstractObservable;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class SocketClient extends Thread {
    private final Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;
    private final AbstractObservable publicadorEventos = new AbstractObservable() {};

    private final boolean esServidor;
    private final List<String> colaMensajes = new ArrayList<>();

    // Constructor SERVIDOR (Cuando ellos se conectan a ti)
    public SocketClient(Socket socket) throws IOException {
        this.socket = socket;
        this.esServidor = true;
        inicializarFlujos();
    }

    // Constructor CLIENTE (Cuando tú te conectas a ellos para invitar)
    public SocketClient(String ip) throws IOException {
        this.socket = new Socket(ip, 1900);
        this.esServidor = false;
        inicializarFlujos();
    }

    private void inicializarFlujos() throws IOException {
        // UTF-8 para evitar errores de codificación
        this.salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
    }

    public String getIp() {
        return socket.getInetAddress().getHostAddress();
    }

    public void agregarObservador(AbstractObserver observador) {
        publicadorEventos.agregarObservador(observador);
    }

    public void send(String mensaje) {
        if (salida != null) {
            salida.println(mensaje);
            salida.flush(); // SEGURO EXTRA: Fuerza el envío inmediato del paquete por TCP
            System.out.println("-> ENVIADO (Texto plano): " + mensaje);
        } else {
            colaMensajes.add(mensaje);
        }
    }

    private void enviarPendientes() {
        for (String msg : colaMensajes) {
            send(msg);
        }
        colaMensajes.clear();
    }

    @Override
    public void run() {
        try {
            enviarPendientes();

            String tramaEntrante;
            // Bucle escuchando mensajes sin encriptación
            while ((tramaEntrante = entrada.readLine()) != null) {
                System.out.println("<- RECIBIDO (Texto plano): " + tramaEntrante);

                try {
                    publicadorEventos.notificarObservadores(tramaEntrante);
                } catch (Exception errorDeParseo) {
                    System.err.println("Error procesando trama: " + tramaEntrante);
                }
            }
        } catch (Exception e) {
            System.out.println("Conexión finalizada con: " + getIp());
            publicadorEventos.notificarObservadores("DESCONEXION");
            close();
        }
    }

    public void close() {
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception e) {
            System.out.println("Error cerrando los sockets: " + e.getMessage());
        }
    }
}