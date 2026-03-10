package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.bl.server.ChatServer;

public class ChatUPB_V2 {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new ChatUI().setVisible(true);
        });
        try {
            new ChatServer().start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}