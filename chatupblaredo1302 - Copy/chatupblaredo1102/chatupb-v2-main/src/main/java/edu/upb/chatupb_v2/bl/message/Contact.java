package edu.upb.chatupb_v2.bl.message;

public class Contact {
    private String ip;
    private String nombre;
    private boolean online;

    public Contact(String ip, String nombre) {
        this.ip = ip;
        this.nombre = nombre;
        this.online = false;
    }

    public String getIp() { return ip; }
    public String getNombre() { return nombre; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    @Override
    public String toString() {
        return nombre + " (" + ip + ")";
    }
}