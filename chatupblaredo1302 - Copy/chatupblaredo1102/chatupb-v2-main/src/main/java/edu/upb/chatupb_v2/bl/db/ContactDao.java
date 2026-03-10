package edu.upb.chatupb_v2.bl.db;

import edu.upb.chatupb_v2.bl.message.Contact;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ContactDao {

    public static void createTable() {

        Connection conn = ConnectionDB.getInstance();
        if (conn == null) return;

        String sql = "CREATE TABLE IF NOT EXISTS contacts (ip TEXT PRIMARY KEY, nombre TEXT);";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear tabla contactos: " + e.getMessage());
        }
    }

    public static void addOrUpdateContact(String ip, String nombre) {
        Connection conn = ConnectionDB.getInstance();
        if (conn == null) return;

        String sql = "INSERT OR REPLACE INTO contacts(ip, nombre) VALUES(?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ip);
            pstmt.setString(2, nombre);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar contacto: " + e.getMessage());
        }
    }

    public static List<Contact> getAllContacts() {
        List<Contact> contactos = new ArrayList<>();
        Connection conn = ConnectionDB.getInstance();
        if (conn == null) return contactos;

        String sql = "SELECT ip, nombre FROM contacts";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                contactos.add(new Contact(rs.getString("ip"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.err.println("Error al leer contactos: " + e.getMessage());
        }
        return contactos;
    }


    public static String getContactNameByIp(String ip) {
        String nombreReal = null;
        String sql = "SELECT nombre FROM Contacts WHERE ip = ?";

        // ¡CORRECCIÓN!: Ya no cerramos la conexión (conn), solo el Statement y el ResultSet
        try {
            java.sql.Connection conn = edu.upb.chatupb_v2.bl.db.ConnectionDB.getInstance();

            try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, ip);

                try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        nombreReal = rs.getString("nombre");
                    }
                }
            }
        } catch (java.sql.SQLException e) {
            System.out.println("Error al buscar el nombre por IP: " + e.getMessage());
        }

        return nombreReal;
    }

}