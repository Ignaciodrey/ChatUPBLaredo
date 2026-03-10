package edu.upb.chatupb_v2.bl.db;

import lombok.Getter;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Getter
public class MessageDao {

    public static void createTable() {
        // CAMBIO CLAVE: Cambiamos a 'messages_v2' para forzar una tabla fresca y evitar el error
        String sql = "CREATE TABLE IF NOT EXISTS messages_v2 (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_mensaje TEXT, " +
                "ip TEXT, " +
                "nombre TEXT, " +
                "texto TEXT, " +
                "es_mio BOOLEAN, " +
                "leido BOOLEAN DEFAULT 0);";
        try (Statement stmt = ConnectionDB.getInstance().createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear tabla mensajes: " + e.getMessage());
        }
    }

    public static void saveMessage(String idMensaje, String ip, String nombre, String texto, boolean esMio) {
        String sql = "INSERT INTO messages_v2(id_mensaje, ip, nombre, texto, es_mio, leido) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, idMensaje);
            pstmt.setString(2, ip);
            pstmt.setString(3, nombre);
            pstmt.setString(4, texto);
            pstmt.setBoolean(5, esMio);
            pstmt.setBoolean(6, false); // Inicia sin leer
            pstmt.executeUpdate();
        } catch (SQLException e) {}
    }

    public static void saveMessage(String ip, String nombre, String texto, boolean esMio) {
        saveMessage("SIN_ID", ip, nombre, texto, esMio);
    }

    public static List<String[]> getHistory(String ip) {
        List<String[]> history = new ArrayList<>();
        String sql = "SELECT nombre, texto, es_mio, leido FROM messages_v2 WHERE ip = ? ORDER BY id ASC";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, ip);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                history.add(new String[]{
                        rs.getString("nombre"),
                        rs.getString("texto"),
                        rs.getBoolean("es_mio") ? "true" : "false",
                        rs.getBoolean("leido") ? "true" : "false" // Ahora esta columna sí existe
                });
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar historial: " + e.getMessage());
        }
        return history;
    }

    public static void marcarComoLeido(String idMensaje) {
        String sql = "UPDATE messages_v2 SET leido = 1 WHERE id_mensaje = ?";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, idMensaje);
            pstmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al marcar como leído: " + e.getMessage());
        }
    }
}