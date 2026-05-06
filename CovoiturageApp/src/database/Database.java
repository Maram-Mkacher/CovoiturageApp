package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String NOM_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL_DB =
        "jdbc:mysql://localhost:3306/covoiturage_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(NOM_DRIVER);
                connection = DriverManager.getConnection(URL_DB, USER, PASSWORD);
                System.out.println("[DB] Connexion réussie ✓");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("[ERREUR] Driver introuvable");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("[ERREUR] Connexion échouée : " + e.getMessage());
        }
        return connection;
    }

    public static void fermer() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Fermée ✓");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}