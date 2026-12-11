package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Patron Singleton : une seule connexion partagée par toute l'application.
 */
public class DBConnection {

    // paramètres de connexion (à modifier selon ta machine)
    private static String userName = "root";
    private static String password = "";          // ou "root" selon ton installation
    private static String serverName = "127.0.0.1";
    private static String portNumber = "3306";
    private static String dbName = "testpersonne";

    // l'unique connexion
    private static Connection instance = null;

    // constructeur privé : personne ne doit faire new DBConnection()
    private DBConnection() {
    }

    /**
     * Retourne la connexion. Elle est créée seulement si elle n'existe pas
     * encore ou si elle a été fermée.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            String url = "jdbc:mysql://" + serverName + ":" + portNumber + "/" + dbName;
            instance = DriverManager.getConnection(url, userName, password);
        }
        return instance;
    }

    /**
     * Change de base de données : on ferme l'ancienne connexion et on la
     * remet à null, la prochaine connexion se fera sur la nouvelle base.
     */
    public static synchronized void setNomDB(String nomDB) {
        dbName = nomDB;
        if (instance != null) {
            try {
                instance.close();
            } catch (SQLException e) {
                System.out.println("Erreur à la fermeture de la connexion : " + e.getMessage());
            }
        }
        instance = null;
    }
}