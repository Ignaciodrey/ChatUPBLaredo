package edu.upb.chatupb_v2.bl.db;

import java.sql.*;

public class ProfileDao {

    public static void createTable() {
        // Creamos una tabla pequeñita solo para guardar tu perfil
        String sql = "CREATE TABLE IF NOT EXISTS profile (" +
                "id INTEGER PRIMARY KEY, " +
                "mi_nombre TEXT);";
        try (Statement stmt = ConnectionDB.getInstance().createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear tabla profile: " + e.getMessage());
        }
    }

    public static void saveName(String name) {
        // 'INSERT OR REPLACE' asegura que siempre actualicemos el id 1 sin duplicar filas
        String sql = "INSERT OR REPLACE INTO profile (id, mi_nombre) VALUES (1, ?)";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar tu nombre: " + e.getMessage());
        }
    }

    public static String getName() {
        String sql = "SELECT mi_nombre FROM profile WHERE id = 1";
        try (Statement stmt = ConnectionDB.getInstance().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("mi_nombre");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el nombre: " + e.getMessage());
        }
        return null; // Retorna null si la base de datos está vacía
    }
}