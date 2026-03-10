//package edu.upb.chatupb_v2.db;
//
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.SQLException;
//
//public class ConnectionDB {
//
//    private static Connection instance = null;
//
//    private ConnectionDB() { }
//
//    public static synchronized Connection getInstance() {
//        if (instance == null) {
//            try {
//                String url = "jdbc:sqlite:chatp2p_blacklist.db";
//                instance = DriverManager.getConnection(url);
//            } catch (SQLException e) {
//                System.out.println("Error al conectar a la base de datos: " + e.getMessage());
//            }
//        }
//        return instance;
//    }
//}