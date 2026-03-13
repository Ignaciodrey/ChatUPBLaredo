//package edu.upb.chatupb_v2.bl.security;
//
//import javax.crypto.Cipher;
//import javax.crypto.KeyGenerator;
//import javax.crypto.SecretKey;
//import javax.crypto.spec.SecretKeySpec;
//import java.util.Base64;
//
//public class CryptoUtil {
//
//    // Genera una llave FIJA
//    public static String generarLlaveBase64(int bits) throws Exception {
//
//        String miLlavePersonal = "HolaYoIgnaD";
//
//        // Usamos SHA-256 texto en bytes
//        java.security.MessageDigest sha = java.security.MessageDigest.getInstance("SHA-256");
//        byte[] hash = sha.digest(miLlavePersonal.getBytes("UTF-8"));
//
//        // 16-128  32-256)
//        byte[] keyBytes = java.util.Arrays.copyOf(hash, bits / 8);
//
//        return java.util.Base64.getEncoder().encodeToString(keyBytes);
//    }
//
//    // Encripta el texto plano
//    public static String encriptar(String textoPlano, String llaveBase64) throws Exception {
//        byte[] keyBytes = Base64.getDecoder().decode(llaveBase64);
//        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
//        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
//        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
//        byte[] cifrado = cipher.doFinal(textoPlano.getBytes("UTF-8"));
//        return Base64.getEncoder().encodeToString(cifrado);
//    }
//
//    // Desencripta para devolver a texto original
//    public static String desencriptar(String textoCifrado, String llaveBase64) throws Exception {
//        byte[] keyBytes = Base64.getDecoder().decode(llaveBase64);
//        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
//        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
//        cipher.init(Cipher.DECRYPT_MODE, keySpec);
//        byte[] decodificado = Base64.getDecoder().decode(textoCifrado);
//        byte[] descifrado = cipher.doFinal(decodificado);
//        return new String(descifrado, "UTF-8");
//    }
//}