package edu.upb.chatupb_v2.bl.server;

import edu.upb.chatupb_v2.bl.mediator.ChatMediator;
import java.io.IOException;
import java.net.ServerSocket;

public class ChatServer extends Thread {
    private final ServerSocket server;

    public ChatServer() throws IOException {
        this.server = new ServerSocket(1900);
    }

    @Override
    public void run() {
        while (true) {
            try {
                SocketClient socketClient = new SocketClient(this.server.accept());//
                ChatMediator.getInstance().registrarClienteEntrante(socketClient);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}