package edu.upb.chatupb_v2.bl.message;
public class RechazoSaludo extends Message {
    public RechazoSaludo() { super("006"); }
    public static RechazoSaludo parse(String trama) { return new RechazoSaludo(); }
    @Override public String generarTrama() { return "006"; }
}