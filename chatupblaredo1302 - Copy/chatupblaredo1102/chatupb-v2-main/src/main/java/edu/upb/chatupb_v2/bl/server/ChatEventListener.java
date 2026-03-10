//package edu.upb.chatupb_v2.bl.server;
//
//import edu.upb.chatupb_v2.bl.message.AceptacionInvitacion;
//import edu.upb.chatupb_v2.bl.message.Invitacion;
//import edu.upb.chatupb_v2.bl.message.MensajeTexto;
//
//public interface ChatEventListener {
//    void onInvitacionRecibida(Invitacion inv, SocketClient sender);
//    void onAceptacionRecibida(AceptacionInvitacion acc, SocketClient sender);
//
//    // NUEVOS MÉTODOS OFICIALES
//    void onMensajeTextoRecibido(MensajeTexto mensaje, SocketClient sender);
//    void onRechazoRecibido();
//}