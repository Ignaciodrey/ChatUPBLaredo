package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.bl.mediator.ChatMediator;
import edu.upb.chatupb_v2.bl.message.*;
import edu.upb.chatupb_v2.bl.message.Contact;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ChatUI extends JFrame {

    private JTextField txtIpDestino;
    private JTextField txtMiNombre;
    private JButton btnConectar;
    private JLabel lblEstado;

    private JPanel panelMensajes;
    private JScrollPane scrollChat;

    private JTextField txtMensaje;
    private JButton btnEnviar;

    private DefaultListModel<Contact> modeloContactos;
    private JList<Contact> listaContactos;

    public ChatUI() {
        configurarVentana();
        System.out.println("CARPETA SECRETA DEL PROGRAMA: " + new java.io.File(".").getAbsolutePath());

        //  PERSISTENCIA DEL NOMBRE
        String nombreGuardado = edu.upb.chatupb_v2.bl.db.ProfileDao.getName();

        // Si el nombre es nulo te lo pide
        if (nombreGuardado == null || nombreGuardado.trim().isEmpty()) {
            nombreGuardado = JOptionPane.showInputDialog(this,
                    "¡Bienvenido a ChatUPB!\nPor favor, ingresa tu nombre de usuario para continuar:",
                    "Registro Inicial",
                    JOptionPane.QUESTION_MESSAGE);

            // Si el usuario le da a cancelar o lo deja en blanco, le ponemos uno por defecto
            if (nombreGuardado == null || nombreGuardado.trim().isEmpty()) {
                nombreGuardado = "Usuario_" + (int)(Math.random() * 1000);
            }

            // Lo guardamos en la BD para que NO te lo vuelva a pedir la próxima vez
            edu.upb.chatupb_v2.bl.db.ProfileDao.saveName(nombreGuardado);
        }

        // Ponemos el nombre Texto
        txtMiNombre.setText(nombreGuardado);
        txtMiNombre.setEditable(false); //
        // ----------------------------------------

        ChatMediator.getInstance().agregarObservador(new AbstractObserver() {
            @Override
            public void update(Object event) {
                SwingUtilities.invokeLater(() -> {
                    if (event instanceof Message) {
                        procesarMensajeNotificado((Message) event);
                    } else if (event instanceof List) {
                        actualizarListaContactos((List<Contact>) event);
                    }
                });
            }
        });

        // Dispara el ping automático
        ChatMediator.getInstance().iniciarCargaContactos(txtMiNombre.getText());
    }

    private void configurarVentana() {
        setTitle("Chat P2P - AutoConexión 005");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- PANEL SUPERIOR ---
        JPanel panelSup = new JPanel(new GridLayout(2, 3, 5, 5));
        panelSup.setBorder(BorderFactory.createTitledBorder("Conexión"));

        panelSup.add(new JLabel("IP Destino:"));
        txtIpDestino = new JTextField();
        panelSup.add(txtIpDestino);

        btnConectar = new JButton("Conectar");
        panelSup.add(btnConectar);

        panelSup.add(new JLabel("Tu Nombre:"));
        txtMiNombre = new JTextField("Nasho"); // Puedes cambiar tu nombre aquí por defecto
        panelSup.add(txtMiNombre);

        lblEstado = new JLabel("Listo...");
        panelSup.add(lblEstado);

        add(panelSup, BorderLayout.NORTH);

        // --- PANEL IZQUIERDO ---
        modeloContactos = new DefaultListModel<>();
        listaContactos = new JList<>(modeloContactos);
        listaContactos.setCellRenderer(new ContactoRenderer());

        listaContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Contact contactoSeleccionado = listaContactos.getSelectedValue();
                    if (contactoSeleccionado != null) {

                        // 1. MAGIA VISUAL: Abrimos el chat y cargamos historial AL INSTANTE
                        // (Pon aquí los métodos que uses para actualizar tu pantalla)
                        txtIpDestino.setText(contactoSeleccionado.getIp());
                        cargarHistorialDeChat(contactoSeleccionado.getIp());

                        // 2. CONEXIÓN INVISIBLE: Intentamos conectar sin congelar la pantalla
                        new Thread(() -> {
                            try {
                                // Aquí llamas al método de tu Mediator que intenta la conexión.
                                // Por ejemplo: ChatMediator.getInstance().conectar(contactoSeleccionado.getIp());

                                // Si conecta, genial.
                            } catch (Exception ex) {
                                // Si lanza error porque el amigo está apagado, ¡no pasa nada!
                                // La excepción se queda en este hilo fantasma y tu pantalla
                                // sigue abierta mostrando el historial antiguo sin problemas.
                                System.out.println("El contacto está offline, pero el historial está disponible.");
                            }
                        }).start(); // ¡El .start() es clave para que corra en segundo plano!
                    }
                }
            }
        });

        JPanel panelContactos = new JPanel(new BorderLayout());
        panelContactos.setBorder(BorderFactory.createTitledBorder("Tus Amigos (Auto)"));
        panelContactos.setPreferredSize(new Dimension(180, 0));
        panelContactos.add(new JScrollPane(listaContactos), BorderLayout.CENTER);
        add(panelContactos, BorderLayout.WEST);

        // --- PANEL CENTRAL ---
        panelMensajes = new JPanel();
        panelMensajes.setLayout(new BoxLayout(panelMensajes, BoxLayout.Y_AXIS));
        panelMensajes.setBackground(Color.WHITE);

        scrollChat = new JScrollPane(panelMensajes);
        scrollChat.setBorder(BorderFactory.createTitledBorder("Chat Privado"));
        add(scrollChat, BorderLayout.CENTER);

        // --- PANEL INFERIOR ---
        JPanel panelInf = new JPanel(new BorderLayout(5, 5));
        txtMensaje = new JTextField();
        btnEnviar = new JButton("Enviar Mensaje");
        btnEnviar.setEnabled(false);

        // Aquí creamos tu nuevo botón de cobro
        JButton btnCobrar = new JButton("Generar Cobro");
        btnCobrar.addActionListener(e -> iniciarFlujoCobro());

        panelInf.add(btnCobrar, BorderLayout.WEST);

        panelInf.add(txtMensaje, BorderLayout.CENTER);
        panelInf.add(btnEnviar, BorderLayout.EAST);
        add(panelInf, BorderLayout.SOUTH);

        // --- EVENTOS ---
        btnConectar.addActionListener(e -> {
            try {
                ChatMediator.getInstance().conectarEInvitar(txtIpDestino.getText(), txtMiNombre.getText());
                lblEstado.setText("Conectando / Listo...");
                btnEnviar.setEnabled(true); // <--- FORZAMOS A QUE TE DEJE ESCRIBIR AQUÍ
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo conectar: " + ex.getMessage());
            }
        });

        btnEnviar.addActionListener(e -> {
            String texto = txtMensaje.getText();
            if (texto.trim().isEmpty()) return;

            try {
                String miNombre = txtMiNombre.getText();
                String ipDestino = txtIpDestino.getText();

                ChatMediator.getInstance().enviarTexto(texto, "ID");
                edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(ipDestino, miNombre, texto, true);

                agregarBurbuja(texto, 1, miNombre);
                txtMensaje.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al enviar mensaje");
            }
        });
    }

    private void agregarBurbuja(String texto, int tipo, String nombreUsuario) {
        String horaActual = new SimpleDateFormat("HH:mm").format(new Date());

        int alineacion = (tipo == 1) ? FlowLayout.RIGHT : (tipo == 0 ? FlowLayout.LEFT : FlowLayout.CENTER);
        JPanel linea = new JPanel(new FlowLayout(alineacion));
        linea.setBackground(Color.WHITE);

        if (tipo == 2) {
            JLabel lblSistema = new JLabel(texto + " (" + horaActual + ")");
            lblSistema.setForeground(Color.GRAY);
            lblSistema.setFont(new Font("SansSerif", Font.ITALIC, 11));
            linea.add(lblSistema);
        } else {
            JPanel panelBurbuja = new JPanel();
            panelBurbuja.setLayout(new BoxLayout(panelBurbuja, BoxLayout.Y_AXIS));
            panelBurbuja.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            panelBurbuja.setBackground((tipo == 1) ? new Color(220, 248, 198) : new Color(240, 240, 240));

            JLabel lblTexto = new JLabel(texto);
            lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 13));

            JLabel lblHora = new JLabel(horaActual);
            lblHora.setFont(new Font("SansSerif", Font.PLAIN, 9));
            lblHora.setForeground(Color.GRAY);

            // --- MAGIA DEL DOBLE CHECK (Se alinea a la derecha junto a la hora) ---
            JPanel panelHoraYCheck = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
            panelHoraYCheck.setOpaque(false); // Transparente para no tapar la burbuja verde
            panelHoraYCheck.add(lblHora);

            if (tipo == 1) {
                // Cuando actualices tu base de datos, cámbialo por la variable de tu BD.
                boolean estaLeido = true;

                JLabel lblCheck = new JLabel(estaLeido ? "✓✓" : "✓");
                // Azul estilo WhatsApp si está leído, gris si no
                lblCheck.setForeground(estaLeido ? new Color(52, 183, 241) : Color.GRAY);
                lblCheck.setFont(new Font("SansSerif", Font.BOLD, 10));

                panelHoraYCheck.add(lblCheck);
            }
            panelHoraYCheck.setAlignmentX(Component.RIGHT_ALIGNMENT);
            // ----------------------------------------------------------------------

            panelBurbuja.add(lblTexto);
            panelBurbuja.add(panelHoraYCheck); // Agregamos el panel combinado de hora + check

            if (tipo == 1) {
                linea.add(panelBurbuja);
            } else {
                String nombreParaAvatar = (nombreUsuario == null || nombreUsuario.trim().isEmpty()) ? "Amigo" : nombreUsuario;
                JLabel lblAvatar = new JLabel(new AvatarIcon(nombreParaAvatar));
                linea.add(lblAvatar);
                linea.add(Box.createHorizontalStrut(5));
                linea.add(panelBurbuja);
            }
        }

        panelMensajes.add(linea);
        panelMensajes.revalidate();
        panelMensajes.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollChat.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void actualizarListaContactos(List<Contact> contactos) {
        modeloContactos.clear();
        for (Contact c : contactos) {
            modeloContactos.addElement(c);
        }
    }

    private void cargarHistorialChat(String ip) {
        panelMensajes.removeAll();
        List<String[]> historial = edu.upb.chatupb_v2.bl.db.MessageDao.getHistory(ip);

        for (String[] fila : historial) {
            String nombreBD = fila[0];
            String texto = fila[1];
            boolean esMio = fila[2].equals("true");

            if (esMio) {
                agregarBurbuja(texto, 1, txtMiNombre.getText());
            } else {
                agregarBurbuja(texto, 0, nombreBD != null ? nombreBD : "Amigo");
            }
        }

        panelMensajes.revalidate();
        panelMensajes.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollChat.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void procesarMensajeNotificado(Message msg) {
        if (msg instanceof Invitacion) {
            Invitacion inv = (Invitacion) msg;
            int resp = JOptionPane.showConfirmDialog(this, inv.getNombre() + " te invita (001). ¿Aceptar?", "Invitación", JOptionPane.YES_NO_OPTION);
            try {
                ChatMediator.getInstance().responderInvitacion(resp == JOptionPane.YES_OPTION, txtMiNombre.getText(), inv);
                if (resp == JOptionPane.YES_OPTION) {
                    lblEstado.setText("Conectado con: " + inv.getNombre());
                    btnEnviar.setEnabled(true);
                    cargarHistorialChat(txtIpDestino.getText());
                }
            } catch (Exception e) {}

        } else if (msg instanceof AceptacionInvitacion) {
            AceptacionInvitacion acc = (AceptacionInvitacion) msg;
            lblEstado.setText("Conectado con: " + acc.getNombre());
            btnEnviar.setEnabled(true);
            cargarHistorialChat(txtIpDestino.getText());

        } else if (msg instanceof AceptacionSaludo) {
            AceptacionSaludo acc = (AceptacionSaludo) msg;
            lblEstado.setText("Conectado (Vía 005) con: " + acc.getNombre());
            btnEnviar.setEnabled(true);
            cargarHistorialChat(txtIpDestino.getText());

        } else if (msg instanceof Rechazo || msg instanceof RechazoSaludo) {
            lblEstado.setText("Desconectado");
            btnEnviar.setEnabled(false);
            agregarBurbuja("La otra persona ha rechazado o cerrado la conexión.", 2, "");

        } else if (msg instanceof MensajeTexto) {
            MensajeTexto msj = (MensajeTexto) msg;
            System.out.println(msj.getIdMensaje());
            System.out.println(msj.getIdUsuario());
            // Si estamos mirando el chat AHORITA, enviamos el 008 de inmediato (Leído en tiempo real)
            String ipActual = txtIpDestino.getText();
            if (!ipActual.isEmpty()) {
                cargarHistorialChat(ipActual);
                try {
                    // ¡Enviamos el doble check azul a tu amigo!
                    ChatMediator.getInstance().enviarConfirmacion(msj.getIdMensaje());
                } catch (Exception ex) {}
            }

        } else if (msg instanceof ConfirmacionLectura) {
            ConfirmacionLectura conf = (ConfirmacionLectura) msg;

            edu.upb.chatupb_v2.bl.db.MessageDao.marcarComoLeido(conf.getIdMensaje());

            // Recargamos el chat ||
            String ipActual = txtIpDestino.getText();
            if (!ipActual.isEmpty()) {
                cargarHistorialChat(ipActual);
            }
        }
    }

    //RENDERIZADORES DE DISEÑO

    private class AvatarIcon implements Icon {
        private final String letra;
        private final Color colorFondo;

        public AvatarIcon(String nombre) {
            String nombreSeguro = (nombre != null && !nombre.trim().isEmpty()) ? nombre : "A";
            this.letra = nombreSeguro.substring(0, 1).toUpperCase();
            int hash = Math.abs(nombreSeguro.hashCode());
            this.colorFondo = new Color((hash & 0xFF0000) >> 16, (hash & 0x00FF00) >> 8, hash & 0x0000FF).brighter();
        }

        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(colorFondo);
            g2.fillOval(x, y, getIconWidth(), getIconHeight());
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            FontMetrics fm = g2.getFontMetrics();
            int stringWidth = fm.stringWidth(letra);
            int stringAscent = fm.getAscent();
            int xPos = x + (getIconWidth() - stringWidth) / 2;
            int yPos = y + (getIconHeight() - stringAscent) / 2 + stringAscent - 2;
            g2.drawString(letra, xPos, yPos);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 35; }
        @Override public int getIconHeight() { return 35; }
    }

    private class ContactoRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Contact) {
                Contact c = (Contact) value;
                label.setText(c.getNombre());
                label.setIcon(new CirculoIcono(c.isOnline() ? Color.GREEN : Color.RED));
            }
            return label;
        }
    }
    private void cargarHistorialDeChat(String ipContacto) {
        panelMensajes.removeAll();
        List<String[]> historial = edu.upb.chatupb_v2.bl.db.MessageDao.getHistory(ipContacto);

        for (String[] fila : historial) {
            String nombre = fila[0];
            String texto = fila[1];
            boolean esMio = Boolean.parseBoolean(fila[2]);

            int tipoBurbuja = esMio ? 1 : 0;

            agregarBurbuja(texto, tipoBurbuja, nombre);
        }

        panelMensajes.revalidate();
        panelMensajes.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollChat.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }


    private class CirculoIcono implements Icon {
        private final Color color;
        public CirculoIcono(Color color) { this.color = color; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 2, 10, 10);
        }
        @Override public int getIconWidth() { return 15; }
        @Override public int getIconHeight() { return 15; }
    }

    // (PATRÓN STRATEGY)
    public void iniciarFlujoCobro() {
        // VENTANA 1: Preguntar metodo de cobro
        String[] opciones = {"FIAT (Bs / USD)", "CRYPTO"};
        int eleccion = JOptionPane.showOptionDialog(this,
                "¿Qué método de cobro deseas generar?",
                "Elegir Método de Cobro",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);

        if (eleccion == -1) return; // Si el usuario cierra la ventana, cancelamos

        // VENTANA 2: Preguntar el importe
        String importeStr = JOptionPane.showInputDialog(this,
                "Ingresa el importe a cobrar:",
                "Monto del Cobro",
                JOptionPane.QUESTION_MESSAGE);

        if (importeStr == null || importeStr.trim().isEmpty()) return; // Canceló o dejó vacío

        // Convertir el texto a número
        double importe = 0;
        try {
            importe = Double.parseDouble(importeStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor, ingresa un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // APLICAMOS LA ESTRATEGIA SEGÚN LA ELECCIÓN
        edu.upb.chatupb_v2.bl.strategy.ICobros estrategiaDeCobro;

        if (eleccion == 0) { // Eligió FIAT
            estrategiaDeCobro = new edu.upb.chatupb_v2.bl.strategy.CobroFiatIMPL();
        } else { // Eligió CRYPTO
            estrategiaDeCobro = new edu.upb.chatupb_v2.bl.strategy.CobroCriptoIMPL();
        }

        // VENTANA 3: Ejecutar el cobro (El Strategy se encarga de mostrar el QR con o sin red)
        estrategiaDeCobro.cobrar(this, importe);
    }

}