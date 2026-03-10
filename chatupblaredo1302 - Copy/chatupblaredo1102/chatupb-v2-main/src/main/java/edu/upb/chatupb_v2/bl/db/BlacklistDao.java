package edu.upb.chatupb_v2.bl.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

public class BlacklistDao {

    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS blacklist (ip TEXT PRIMARY KEY);";
        try (Statement stmt = ConnectionDB.getInstance().createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Error al crear tabla: " + e.getMessage());
        }
    }

    //Bloquea automaticamente
    public static void addIp(String ip) {
        String sql = "INSERT OR IGNORE INTO blacklist(ip) VALUES(?)";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, ip);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al insertar IP: " + e.getMessage());
        }
    }
    //guarda todas las ip y devuelve
    public static Set<String> getBlacklistedIps() {
        Set<String> ips = new HashSet<>();
        String sql = "SELECT ip FROM blacklist";
        try (Statement stmt = ConnectionDB.getInstance().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ips.add(rs.getString("ip"));
            }
        } catch (SQLException e) {
            System.out.println("Error al leer IPs: " + e.getMessage());
        }
        return ips;
    }
}