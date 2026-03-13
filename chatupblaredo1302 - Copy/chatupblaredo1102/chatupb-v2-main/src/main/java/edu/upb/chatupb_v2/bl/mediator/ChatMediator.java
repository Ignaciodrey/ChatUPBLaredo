package edu.upb.chatupb_v2.bl.mediator;

import edu.upb.chatupb_v2.bl.message.*;
import edu.upb.chatupb_v2.bl.observer.AbstractObservable;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;
import edu.upb.chatupb_v2.bl.server.SocketClient;
import edu.upb.chatupb_v2.bl.db.BlacklistDao;
import edu.upb.chatupb_v2.bl.db.ContactDao;
import edu.upb.chatupb_v2.bl.db.MessageDao;

import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatMediator extends AbstractObservable {

    private static ChatMediator instance;
    private SocketClient clienteActivo;
    private final Set<String> listaNegra;

    // Mapa para saber quién está conectado automáticamente
    private final Map<String, Boolean> contactosOnline = new ConcurrentHashMap<>();

    private ChatMediator() {
        edu.upb.chatupb_v2.bl.db.ProfileDao.createTable();
        BlacklistDao.createTable();
        ContactDao.createTable();
        MessageDao.createTable();
        listaNegra = BlacklistDao.getBlacklistedIps();
    }

    public static synchronized ChatMediator getInstance() {
        if (instance == null) {
            instance = new ChatMediator();
        }
        return instance;
    }

    //  PING AUTOMÁTICO AL INICIAR
    public void iniciarCargaContactos(String miNombre) {
        notificarEstadoContactos();

        // En cuanto arranca, busca automáticamente quién de tus amigos está online (004)
        List<Contact> contactos = ContactDao.getAllContacts();
        contactosOnline.clear();

        for (Contact c : contactos) {
            new Thread(() -> {
                try {
                    SocketClient socketPing = new SocketClient(c.getIp());
                    suscribirseAlSocket(socketPing);
                    socketPing.start();
                    socketPing.send(new SaludoAmigo("ID").generarTrama());
                } catch (Exception e) {
                    // Si falla, significa que el amigo está desconectado. Lo ignoramos en silencio.
                }
            }).start();
        }
    }

    public void conectarEInvitar(String ip, String miNombre) throws Exception {
        if (clienteActivo != null) {
            clienteActivo.close();
        }
        clienteActivo = new SocketClient(ip);
        suscribirseAlSocket(clienteActivo);
        clienteActivo.start();

        boolean esAmigo = false;
        for (Contact c : ContactDao.getAllContacts()) {
            if (c.getIp().equals(ip)) {
                esAmigo = true;
                break;
            }
        }

        if (esAmigo) {
            // Si es amigo, enviamos un 004 y esperamos automáticamente su 005 para conectarnos
            clienteActivo.send(new SaludoAmigo("ID").generarTrama());
        } else {
            // Si es un extraño, le mandamos la invitación 001
            clienteActivo.send(new Invitacion("ID", miNombre).generarTrama());
        }
    }

    public void registrarClienteEntrante(SocketClient clienteEntrante) {
        suscribirseAlSocket(clienteEntrante);
        clienteEntrante.start();
    }

    private void suscribirseAlSocket(SocketClient socket) {
        socket.agregarObservador(new AbstractObserver() {
            @Override
            public void update(Object event) {
                if (event instanceof String) {
                    procesarMensajeEntrante((String) event, socket);
                }
            }
        });
    }

    private void notificarEstadoContactos() {
        List<Contact> contactos = ContactDao.getAllContacts();
        for (Contact c : contactos) {
            c.setOnline(contactosOnline.getOrDefault(c.getIp(), false));
        }
        notificarObservadores(contactos);
    }

    public void responderInvitacion(boolean aceptar, String miNombre, Invitacion inv) throws Exception {
        if (clienteActivo != null) {
            if (aceptar) {
                clienteActivo.send(new AceptacionInvitacion("ID", miNombre).generarTrama());
                ContactDao.addOrUpdateContact(clienteActivo.getIp(), inv.getNombre());
                contactosOnline.put(clienteActivo.getIp(), true);
                notificarEstadoContactos();
            } else {
                listaNegra.add(clienteActivo.getIp());
                clienteActivo.send(new Rechazo().generarTrama());
                clienteActivo.close();
                clienteActivo = null;
            }
        }
    }

    public void enviarTexto(String texto, String miIdUsuario) throws Exception {
        if (clienteActivo != null) {
            MensajeTexto msg = new MensajeTexto(miIdUsuario, texto);
            clienteActivo.send(msg.generarTrama());
        }
    }

    private void procesarMensajeEntrante(String trama, SocketClient sender) {
        if (trama.equals("DESCONEXION")) {
            if (clienteActivo != null && clienteActivo.getIp().equals(sender.getIp())) {
                this.clienteActivo = null;
            }
            contactosOnline.put(sender.getIp(), false);
            notificarEstadoContactos();
            return;
        }


        Message msg = MessageFactory.crearMensaje(trama);

        if (msg instanceof Invitacion) {
            if (listaNegra.contains(sender.getIp())) {
                try { sender.send(new Rechazo().generarTrama()); sender.close(); } catch (Exception e) {}
                return;
            }
            this.clienteActivo = sender;
            Invitacion inv = (Invitacion) msg;

            boolean esAmigo = false;
            for (edu.upb.chatupb_v2.bl.message.Contact c : edu.upb.chatupb_v2.bl.db.ContactDao.getAllContacts()) {
                if (c.getIp().equals(sender.getIp())) {
                    esAmigo = true;
                    break;
                }
            }

            if (esAmigo) {

                edu.upb.chatupb_v2.bl.db.ContactDao.addOrUpdateContact(sender.getIp(), inv.getNombre());
                try {
                    String miNombre = edu.upb.chatupb_v2.bl.db.ProfileDao.getName();
                    if (miNombre == null || miNombre.isEmpty()) miNombre = "MiNombre";

                    sender.send(new AceptacionInvitacion("ID", miNombre).generarTrama());
                    contactosOnline.put(sender.getIp(), true);
                    notificarEstadoContactos();
                    notificarObservadores(new AceptacionInvitacion("ID", sender.getIp()));
                } catch (Exception e) {}
                return; // Cortamos aquí para que la ventana de "Aceptar" no salga en pantalla
            }

        } else if (msg instanceof AceptacionInvitacion) {
            // ... (el resto de tu código sigue normal a partir de aquí)
            this.clienteActivo = sender;
            ContactDao.addOrUpdateContact(sender.getIp(), ((AceptacionInvitacion)msg).getNombre());
            contactosOnline.put(sender.getIp(), true);
            notificarEstadoContactos();

        } else if (msg instanceof SaludoAmigo) {
            this.clienteActivo = sender;

            contactosOnline.put(sender.getIp(), true);
            try {
                sender.send(new AceptacionSaludo("ID").generarTrama());
            } catch (Exception e) {}
            notificarEstadoContactos();
            return; // Proceso silencioso, no molesta la pantalla

        } else if (msg instanceof AceptacionSaludo) {
            this.clienteActivo = sender;

            contactosOnline.put(sender.getIp(), true);
            notificarEstadoContactos();
            notificarObservadores(msg); // Le avisa a la pantalla para abrir el chat
            return;

        } else if (msg instanceof MensajeTexto) {
            this.clienteActivo = sender;
            MensajeTexto txtMsg = (MensajeTexto) msg;

            // Guardamos el mensaje usando estrictamente el ID que viaja en el protocolo 007
            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    sender.getIp(),
                    txtMsg.getIdUsuario(),
                    txtMsg.getTexto(),
                    false
            );

            System.out.println(sender.getIp() + txtMsg.getIdUsuario() + txtMsg.getTexto() + "ESTO ESTOY ENVIANDO");
        } else if (msg instanceof MensajeImagen) {
            this.clienteActivo = sender;
            MensajeImagen imgMsg = (MensajeImagen) msg;

            // ¡NUEVO! Guardamos la imagen en el historial del amigo con la etiqueta [IMG]
            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    sender.getIp(),
                    imgMsg.getIdUsuario(),
                    "[IMG]" + imgMsg.getBase64Image(),
                    false
            );

            notificarObservadores(msg); // Avisa a la pantalla que llegó una imagen
            return;
        }

        notificarObservadores(msg);
    }

    public void enviarConfirmacion(String idMensajeOriginal) throws Exception {
        if (clienteActivo != null) {
            // Obtenemos tu nombre/ID
            String miNombre = edu.upb.chatupb_v2.bl.db.ProfileDao.getName();
            if (miNombre == null || miNombre.isEmpty()) miNombre = "ID";

            // Generamos el protocolo 012: id_user, id_run (el id del msj), y la palabra "Mensaje" (o "Leido")
            ConfirmacionLectura conf = new ConfirmacionLectura(miNombre, idMensajeOriginal, "Leido");
            clienteActivo.send(conf.generarTrama());
        }
    }
    public void enviarMensajeImagen(MensajeImagen msg) throws Exception {
        if (clienteActivo != null) {
            clienteActivo.send(msg.generarTrama());

            // ¡NUEVO! Guardamos NUESTRA propia imagen en el historial
            String miNombre = edu.upb.chatupb_v2.bl.db.ProfileDao.getName();
            if (miNombre == null || miNombre.isEmpty()) miNombre = "ID";

            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    clienteActivo.getIp(),
                    miNombre,
                    "[IMG]" + msg.getBase64Image(),
                    true
            );
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

}