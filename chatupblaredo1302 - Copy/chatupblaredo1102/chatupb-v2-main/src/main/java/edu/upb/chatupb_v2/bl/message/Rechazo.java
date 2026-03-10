package edu.upb.chatupb_v2.bl.message;
public class Rechazo extends Message {
    public Rechazo() { super("003"); }
    public static Rechazo parse(String trama) { return new Rechazo(); }
    @Override public String generarTrama() { return "003"; }
}