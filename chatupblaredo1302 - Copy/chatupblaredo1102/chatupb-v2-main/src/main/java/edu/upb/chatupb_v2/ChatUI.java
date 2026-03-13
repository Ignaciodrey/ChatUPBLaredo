package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.bl.mediator.ChatMediator;
import edu.upb.chatupb_v2.bl.message.*;
import edu.upb.chatupb_v2.bl.message.Contact;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ChatUI extends JFrame {

    // --- COLORES UNIVERSITARIOS Y PROFESIONALES (Azul Oscuro y Blanco) ---
    private final Color COLOR_PRIMARIO_BLUE = new Color(0, 43, 92); // Azul Marino Oscuro (Institucional)
    private final Color COLOR_SECUNDARIO_WHITE = Color.WHITE;
    private final Color COLOR_BG_LIGHT = new Color(240, 244, 248); // Grisáceo muy claro para el fondo
    private final Color COLOR_BURBUJA_MIA = new Color(210, 230, 255); // Azul muy claro para tus mensajes
    private final Color COLOR_BURBUJA_OTRO = COLOR_SECUNDARIO_WHITE; // Blanco para la otra persona
    private final Color COLOR_TEXT_BLUE = new Color(0, 30, 70);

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
        //  PERSISTENCIA DEL NOMBRE ANTES DE DIBUJAR LA UI
        String nombreGuardado = edu.upb.chatupb_v2.bl.db.ProfileDao.getName();

        if (nombreGuardado == null || nombreGuardado.trim().isEmpty()) {
            nombreGuardado = JOptionPane.showInputDialog(this,
                    "¡Bienvenido a ChatUPB!\nPor favor, ingresa tu nombre de usuario:",
                    "Registro Inicial",
                    JOptionPane.QUESTION_MESSAGE);

            if (nombreGuardado == null || nombreGuardado.trim().isEmpty()) {
                nombreGuardado = "Usuario_" + (int)(Math.random() * 1000);
            }
            edu.upb.chatupb_v2.bl.db.ProfileDao.saveName(nombreGuardado);
        }

        configurarVentana(nombreGuardado);
        System.out.println("CARPETA SECRETA DEL PROGRAMA: " + new java.io.File(".").getAbsolutePath());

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

    private void configurarVentana(String miNombreStr) {
        setTitle("Chat P2P - Profesional");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ==========================================
        // PANEL IZQUIERDO (Contactos y Conexión)
        // ==========================================
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setPreferredSize(new Dimension(320, 0));
        panelIzquierdo.setBorder(new MatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));

        // --- HEADER IZQUIERDO (Logo y Perfil) ---
        JPanel headerIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        headerIzq.setBackground(COLOR_PRIMARIO_BLUE);
        headerIzq.setPreferredSize(new Dimension(320, 70));
        headerIzq.setBorder(new EmptyBorder(5, 5, 5, 5));

        // LOGO
        JLabel lblLogo = new JLabel();
        try {
            java.net.URL imgURL = ChatUI.class.getResource("logo.png");
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image scaledImage = icon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
                lblLogo.setIcon(new ImageIcon(scaledImage));
            } else {
                lblLogo.setIcon(new AvatarIcon(miNombreStr));
            }
        } catch (Exception e) {
            lblLogo.setIcon(new AvatarIcon(miNombreStr));
        }

        txtMiNombre = new JTextField(miNombreStr);
        txtMiNombre.setEditable(false);
        txtMiNombre.setBorder(null);
        txtMiNombre.setOpaque(false);
        txtMiNombre.setForeground(COLOR_SECUNDARIO_WHITE);
        txtMiNombre.setFont(new Font("SansSerif", Font.BOLD, 18));

        headerIzq.add(lblLogo);
        headerIzq.add(txtMiNombre);
        panelIzquierdo.add(headerIzq, BorderLayout.NORTH);

        // --- CENTRO IZQUIERDO (Lista de Contactos) ---
        modeloContactos = new DefaultListModel<>();
        listaContactos = new JList<>(modeloContactos);
        listaContactos.setCellRenderer(new ContactoRenderer());
        listaContactos.setBackground(COLOR_SECUNDARIO_WHITE);
        listaContactos.setSelectionBackground(new Color(220, 235, 250));
        listaContactos.setSelectionForeground(COLOR_PRIMARIO_BLUE);

        listaContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Contact contactoSeleccionado = listaContactos.getSelectedValue();
                    if (contactoSeleccionado != null) {
                        txtIpDestino.setText(contactoSeleccionado.getIp());
                        lblEstado.setText(contactoSeleccionado.getNombre() + " (" + contactoSeleccionado.getIp() + ")");
                        cargarHistorialDeChat(contactoSeleccionado.getIp());
                        new Thread(() -> {
                            try {
                                // ChatMediator.getInstance().conectar(contactoSeleccionado.getIp());
                            } catch (Exception ex) {
                                System.out.println("El contacto está offline, pero el historial está disponible.");
                            }
                        }).start();
                    }
                }
            }
        });

        JScrollPane scrollContactos = new JScrollPane(listaContactos);
        scrollContactos.setBorder(null);
        panelIzquierdo.add(scrollContactos, BorderLayout.CENTER);

        // --- SUR IZQUIERDO (Nueva Conexión) ---
        JPanel panelConexion = new JPanel(new BorderLayout(5, 5));
        panelConexion.setBackground(COLOR_BG_LIGHT);
        panelConexion.setBorder(new EmptyBorder(15, 15, 15, 15));

        txtIpDestino = new JTextField();
        txtIpDestino.setToolTipText("IP del contacto");
        txtIpDestino.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, Color.LIGHT_GRAY),
                new EmptyBorder(5, 5, 5, 5)));

        btnConectar = new JButton("Conectar");
        btnConectar.setBackground(COLOR_PRIMARIO_BLUE);
        btnConectar.setForeground(COLOR_SECUNDARIO_WHITE);
        btnConectar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConectar.setFocusPainted(false);

        panelConexion.add(new JLabel("Añadir IP:"), BorderLayout.WEST);
        panelConexion.add(txtIpDestino, BorderLayout.CENTER);
        panelConexion.add(btnConectar, BorderLayout.EAST);
        panelIzquierdo.add(panelConexion, BorderLayout.SOUTH);

        add(panelIzquierdo, BorderLayout.WEST);

        // ==========================================
        // PANEL DERECHO (Chat)
        // ==========================================
        JPanel panelDerecho = new JPanel(new BorderLayout());

        // --- HEADER DERECHO (Info del Chat Actual) ---
        JPanel headerDer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        headerDer.setBackground(COLOR_SECUNDARIO_WHITE);
        headerDer.setPreferredSize(new Dimension(0, 70));
        headerDer.setBorder(new MatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        lblEstado = new JLabel("Selecciona un contacto para iniciar...");
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblEstado.setForeground(COLOR_PRIMARIO_BLUE);
        headerDer.add(lblEstado);
        panelDerecho.add(headerDer, BorderLayout.NORTH);

        // --- CENTRO DERECHO (Área de Mensajes) ---
        panelMensajes = new JPanel();
        panelMensajes.setLayout(new BoxLayout(panelMensajes, BoxLayout.Y_AXIS));
        panelMensajes.setBackground(COLOR_BG_LIGHT);
        panelMensajes.setBorder(new EmptyBorder(10, 10, 10, 10));

        scrollChat = new JScrollPane(panelMensajes);
        scrollChat.setBorder(null);
        scrollChat.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panelDerecho.add(scrollChat, BorderLayout.CENTER);

        // --- SUR DERECHO (Input y Botones) ---
        JPanel panelInf = new JPanel(new BorderLayout(10, 10));
        panelInf.setBackground(COLOR_SECUNDARIO_WHITE);
        panelInf.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                new EmptyBorder(10, 15, 10, 15)));

        JButton btnCobrar = new JButton("💰 Cobrar");
        btnCobrar.setFocusPainted(false);
        btnCobrar.setBackground(new Color(245, 245, 245));
        btnCobrar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCobrar.addActionListener(e -> iniciarFlujoCobro());

        txtMensaje = new JTextField();
        txtMensaje.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtMensaje.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, Color.LIGHT_GRAY),
                new EmptyBorder(8, 12, 8, 12)));

        btnEnviar = new JButton("Enviar");
        btnEnviar.setBackground(COLOR_PRIMARIO_BLUE);
        btnEnviar.setForeground(COLOR_SECUNDARIO_WHITE);
        btnEnviar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnEnviar.setEnabled(false);
        btnEnviar.setFocusPainted(false);

        // NUEVO: BOTÓN DE ADJUNTAR IMAGEN
        JButton btnAdjuntar = new JButton("📷");
        btnAdjuntar.setFocusPainted(false);
        btnAdjuntar.setBackground(COLOR_PRIMARIO_BLUE);
        btnAdjuntar.setForeground(COLOR_SECUNDARIO_WHITE);
        btnAdjuntar.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnAdjuntar.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    edu.upb.chatupb_v2.bl.command.ICommand comando =
                            new edu.upb.chatupb_v2.bl.command.EnviarImagenCommand(fileChooser.getSelectedFile(), "ID");
                    comando.execute(); // Se ejecuta toda la lógica oscura de Base64

                    // Mostramos la imagen en nuestra propia pantalla usando ImageIO
                    Image imgOriginal = javax.imageio.ImageIO.read(fileChooser.getSelectedFile());
                    agregarBurbujaImagen(imgOriginal, 1, txtMiNombre.getText());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al enviar imagen: " + ex.getMessage());
                }
            }
        });

        // Agrupamos el botón adjuntar y el de enviar
        JPanel panelBotonesDer = new JPanel(new BorderLayout(5, 0));
        panelBotonesDer.setOpaque(false);
        panelBotonesDer.add(btnAdjuntar, BorderLayout.WEST);
        panelBotonesDer.add(btnEnviar, BorderLayout.EAST);

        panelInf.add(btnCobrar, BorderLayout.WEST);
        panelInf.add(txtMensaje, BorderLayout.CENTER);
        panelInf.add(panelBotonesDer, BorderLayout.EAST);

        panelDerecho.add(panelInf, BorderLayout.SOUTH);

        add(panelDerecho, BorderLayout.CENTER);

        // --- EVENTOS DE BOTONES ---
        btnConectar.addActionListener(e -> {
            try {
                ChatMediator.getInstance().conectarEInvitar(txtIpDestino.getText(), txtMiNombre.getText());
                lblEstado.setText("Conectando con: " + txtIpDestino.getText() + "...");
                btnEnviar.setEnabled(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo conectar: " + ex.getMessage());
            }
        });

        // Evento Enviar (Click en botón o presionando ENTER en el teclado)
        Action accionEnviar = new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String texto = txtMensaje.getText();
                if (texto.trim().isEmpty() || !btnEnviar.isEnabled()) return;

                try {
                    String miNombre = txtMiNombre.getText();
                    String ipDestino = txtIpDestino.getText();

                    ChatMediator.getInstance().enviarTexto(texto, "ID");
                    edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(ipDestino, miNombre, texto, true);

                    agregarBurbuja(texto, 1, miNombre);
                    txtMensaje.setText("");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ChatUI.this, "Error al enviar mensaje");
                }
            }
        };
        btnEnviar.addActionListener(accionEnviar);
        txtMensaje.addActionListener(accionEnviar); // Permite enviar con la tecla Enter
    }

    private void agregarBurbuja(String texto, int tipo, String nombreUsuario) {
        String horaActual = new SimpleDateFormat("HH:mm").format(new Date());

        int alineacion = (tipo == 1) ? FlowLayout.RIGHT : (tipo == 0 ? FlowLayout.LEFT : FlowLayout.CENTER);
        JPanel linea = new JPanel(new FlowLayout(alineacion));
        linea.setOpaque(false); // Transparente para que se vea el fondo claro del chat

        if (tipo == 2) {
            JLabel lblSistema = new JLabel(texto + " (" + horaActual + ")");
            lblSistema.setForeground(Color.GRAY);
            lblSistema.setFont(new Font("SansSerif", Font.ITALIC, 12));
            linea.add(lblSistema);
        } else {
            // USAMOS NUESTRO PANEL REDONDEADO PARA BURBUJAS OVALADAS
            RoundedPanel panelBurbuja = new RoundedPanel(20, (tipo == 1) ? COLOR_BURBUJA_MIA : COLOR_BURBUJA_OTRO);
            panelBurbuja.setLayout(new BoxLayout(panelBurbuja, BoxLayout.Y_AXIS));
            panelBurbuja.setBorder(new EmptyBorder(10, 15, 10, 15)); // Espaciado interno de la burbuja

            JLabel lblTexto = new JLabel("<html><p style=\"width: 220px;\">" + texto + "</p></html>");
            lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 15));
            lblTexto.setForeground((tipo == 1) ? COLOR_TEXT_BLUE : Color.BLACK);

            JLabel lblHora = new JLabel(horaActual);
            lblHora.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblHora.setForeground(Color.GRAY);

            JPanel panelHoraYCheck = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            panelHoraYCheck.setOpaque(false);
            panelHoraYCheck.add(lblHora);

            if (tipo == 1) {
                boolean estaLeido = true;
                JLabel lblCheck = new JLabel(estaLeido ? "✓✓" : "✓");
                lblCheck.setForeground(estaLeido ? new Color(52, 183, 241) : Color.GRAY);
                lblCheck.setFont(new Font("SansSerif", Font.BOLD, 12));
                panelHoraYCheck.add(lblCheck);
            }
            panelHoraYCheck.setAlignmentX(Component.RIGHT_ALIGNMENT);

            panelBurbuja.add(lblTexto);
            panelBurbuja.add(Box.createVerticalStrut(4));
            panelBurbuja.add(panelHoraYCheck);

            if (tipo == 1) {
                linea.add(panelBurbuja);
            } else {
                String nombreParaAvatar = (nombreUsuario == null || nombreUsuario.trim().isEmpty()) ? "Amigo" : nombreUsuario;
                JLabel lblAvatar = new JLabel(new AvatarIcon(nombreParaAvatar));
                linea.add(lblAvatar);
                linea.add(Box.createHorizontalStrut(8));
                linea.add(panelBurbuja);
            }
        }

        panelMensajes.add(linea);
        panelMensajes.add(Box.createVerticalStrut(5));
        panelMensajes.revalidate();
        panelMensajes.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollChat.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void agregarBurbujaImagen(Image imgOriginal, int tipo, String nombreUsuario) {
        String horaActual = new SimpleDateFormat("HH:mm").format(new Date());
        int alineacion = (tipo == 1) ? FlowLayout.RIGHT : FlowLayout.LEFT;
        JPanel linea = new JPanel(new FlowLayout(alineacion));
        linea.setOpaque(false);

        // Escalamos la imagen para que no ocupe toda la pantalla (Max 250px de ancho)
        int width = imgOriginal.getWidth(null);
        int height = imgOriginal.getHeight(null);
        if (width > 250) {
            height = (height * 250) / width;
            width = 250;
        }
        Image scaledImg = imgOriginal.getScaledInstance(width, height, Image.SCALE_SMOOTH);

        RoundedPanel panelBurbuja = new RoundedPanel(20, (tipo == 1) ? COLOR_BURBUJA_MIA : COLOR_BURBUJA_OTRO);
        panelBurbuja.setLayout(new BoxLayout(panelBurbuja, BoxLayout.Y_AXIS));
        panelBurbuja.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Metemos la imagen en un JLabel
        JLabel lblImagen = new JLabel(new ImageIcon(scaledImg));

        JLabel lblHora = new JLabel(horaActual);
        lblHora.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblHora.setForeground(Color.GRAY);
        JPanel panelHora = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        panelHora.setOpaque(false);
        panelHora.add(lblHora);
        panelHora.setAlignmentX(Component.RIGHT_ALIGNMENT);

        panelBurbuja.add(lblImagen);
        panelBurbuja.add(Box.createVerticalStrut(4));
        panelBurbuja.add(panelHora);

        if (tipo == 1) {
            linea.add(panelBurbuja);
        } else {
            String nombreParaAvatar = (nombreUsuario == null || nombreUsuario.trim().isEmpty()) ? "Amigo" : nombreUsuario;
            JLabel lblAvatar = new JLabel(new AvatarIcon(nombreParaAvatar));
            linea.add(lblAvatar);
            linea.add(Box.createHorizontalStrut(8));
            linea.add(panelBurbuja);
        }

        panelMensajes.add(linea);
        panelMensajes.add(Box.createVerticalStrut(5));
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

            if (texto != null && texto.startsWith("[IMG]")) {
                String base64 = texto.substring(5);
                try {
                    byte[] imageBytes = java.util.Base64.getDecoder().decode(base64);
                    java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                    java.awt.Image imgDecodificada = javax.imageio.ImageIO.read(bis);

                    String nombreAUsar = esMio ? txtMiNombre.getText() : (nombreBD != null ? nombreBD : "Amigo");

                    agregarBurbujaImagen(imgDecodificada, esMio ? 1 : 0, nombreAUsar);

                } catch (Exception e) {
                    String nombreAUsar = esMio ? txtMiNombre.getText() : (nombreBD != null ? nombreBD : "Amigo");
                    agregarBurbuja("📷 [Imagen ya no disponible]", esMio ? 1 : 0, nombreAUsar);
                }
            } else {
                if (esMio) {
                    agregarBurbuja(texto, 1, txtMiNombre.getText());
                } else {
                    agregarBurbuja(texto, 0, nombreBD != null ? nombreBD : "Amigo");
                }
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
                    lblEstado.setText(inv.getNombre() + " (Conectado)");
                    btnEnviar.setEnabled(true);
                    cargarHistorialChat(txtIpDestino.getText());
                }
            } catch (Exception e) {}

        } else if (msg instanceof AceptacionInvitacion) {
            AceptacionInvitacion acc = (AceptacionInvitacion) msg;
            lblEstado.setText(acc.getNombre() + " (Conectado)");
            btnEnviar.setEnabled(true);
            cargarHistorialChat(txtIpDestino.getText());

        } else if (msg instanceof AceptacionSaludo) {
            AceptacionSaludo acc = (AceptacionSaludo) msg;
            lblEstado.setText(acc.getNombre() + " (Reconectado)");
            btnEnviar.setEnabled(true);
            cargarHistorialChat(txtIpDestino.getText());

        } else if (msg instanceof Rechazo || msg instanceof RechazoSaludo) {
            lblEstado.setText("Desconectado");
            btnEnviar.setEnabled(false);
            agregarBurbuja("La otra persona ha rechazado o cerrado la conexión.", 2, "");

        } else if (msg instanceof MensajeTexto) {
            MensajeTexto msj = (MensajeTexto) msg;
            String ipActual = txtIpDestino.getText();
            if (!ipActual.isEmpty()) {
                cargarHistorialChat(ipActual);
                try {
                    ChatMediator.getInstance().enviarConfirmacion(msj.getIdMensaje());
                } catch (Exception ex) {}
            }

        } else if (msg instanceof ConfirmacionLectura) {
            ConfirmacionLectura conf = (ConfirmacionLectura) msg;
            edu.upb.chatupb_v2.bl.db.MessageDao.marcarComoLeido(conf.getIdMensaje());
            String ipActual = txtIpDestino.getText();
            if (!ipActual.isEmpty()) {
                cargarHistorialChat(ipActual);
            }

            // NUEVO: RECEPCIÓN DE IMAGEN
        } else if (msg instanceof MensajeImagen) {
            MensajeImagen msgImg = (MensajeImagen) msg;
            try {
                // Decodificamos el Base64 que llegó por la red y lo convertimos a Imagen real
                byte[] imageBytes = java.util.Base64.getDecoder().decode(msgImg.getBase64Image());
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                Image imgDecodificada = javax.imageio.ImageIO.read(bis);

                String nombreRemitente = msgImg.getIdUsuario();
                if (nombreRemitente == null || nombreRemitente.isEmpty()) nombreRemitente = "Amigo";

                agregarBurbujaImagen(imgDecodificada, 0, nombreRemitente);
            } catch (Exception e) {
                System.out.println("Error decodificando la imagen entrante.");
            }
        }
    }

    private void cargarHistorialDeChat(String ipContacto) {
        cargarHistorialChat(ipContacto);
    }

    // ==========================================
    // CLASES DE UI PERSONALIZADAS
    // ==========================================

    private class RoundedPanel extends JPanel {
        private int radius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(radius, radius);
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(backgroundColor);
            graphics.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arcs.width, arcs.height);
        }
    }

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
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            FontMetrics fm = g2.getFontMetrics();
            int stringWidth = fm.stringWidth(letra);
            int stringAscent = fm.getAscent();
            int xPos = x + (getIconWidth() - stringWidth) / 2;
            int yPos = y + (getIconHeight() - stringAscent) / 2 + stringAscent - 2;
            g2.drawString(letra, xPos, yPos);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 45; }
        @Override public int getIconHeight() { return 45; }
    }

    private class ContactoRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Contact) {
                Contact c = (Contact) value;
                label.setText(c.getNombre() + " (" + c.getIp() + ")");
                label.setIcon(new CirculoIcono(c.isOnline() ? new Color(0, 200, 80) : Color.RED));
                label.setBorder(new EmptyBorder(12, 15, 12, 15));
                label.setFont(new Font("SansSerif", Font.PLAIN, 15));
            }
            return label;
        }
    }

    private class CirculoIcono implements Icon {
        private final Color color;
        public CirculoIcono(Color color) { this.color = color; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 2, 12, 12);
        }
        @Override public int getIconWidth() { return 15; }
        @Override public int getIconHeight() { return 15; }
    }

    public void iniciarFlujoCobro() {
        String[] opciones = {"FIAT (Bs / USD)", "CRYPTO"};
        int eleccion = JOptionPane.showOptionDialog(this,
                "¿Qué método de cobro deseas generar?",
                "Elegir Método de Cobro",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);

        if (eleccion == -1) return;

        String importeStr = JOptionPane.showInputDialog(this,
                "Ingresa el importe a cobrar:",
                "Monto del Cobro",
                JOptionPane.QUESTION_MESSAGE);

        if (importeStr == null || importeStr.trim().isEmpty()) return;

        double importe = 0;
        try {
            importe = Double.parseDouble(importeStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor, ingresa un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        edu.upb.chatupb_v2.bl.strategy.ICobros estrategiaDeCobro;

        if (eleccion == 0) {
            estrategiaDeCobro = new edu.upb.chatupb_v2.bl.strategy.CobroFiatIMPL();
        } else {
            estrategiaDeCobro = new edu.upb.chatupb_v2.bl.strategy.CobroCriptoIMPL();
        }

        estrategiaDeCobro.cobrar(this, importe);
    }
}