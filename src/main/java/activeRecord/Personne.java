package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Patron Active Record : un objet Personne correspond à une ligne
 * de la table personne.
 */
public class Personne {

    private int id;
    private String nom;
    private String prenom;

    // nouvelle personne, pas encore en base
    public Personne(String nom, String prenom) {
        this.id = -1;
        this.nom = nom;
        this.prenom = prenom;
    }

    // utilisé pour reconstruire une personne depuis un ResultSet
    private Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String toString() {
        return "Personne [id=" + id + ", nom=" + nom + ", prenom=" + prenom + "]";
    }

    // ---------- DDL ----------

    public static void createTable() throws SQLException {
        Connection c = DBConnection.getConnection();
        String sql = "CREATE TABLE personne ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nom VARCHAR(40) NOT NULL, "
                + "prenom VARCHAR(40) NOT NULL)";
        Statement st = c.createStatement();
        st.executeUpdate(sql);
        st.close();
    }

    public static void deleteTable() throws SQLException {
        Connection c = DBConnection.getConnection();
        Statement st = c.createStatement();
        st.executeUpdate("DROP TABLE IF EXISTS personne");
        st.close();
    }

    // ---------- Recherches ----------

    public static ArrayList<Personne> findAll() throws SQLException {
        ArrayList<Personne> liste = new ArrayList<Personne>();
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT * FROM personne");
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            liste.add(new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom")));
        }
        rs.close();
        ps.close();
        return liste;
    }

    // retourne null si l'id n'existe pas
    public static Personne findById(int id) throws SQLException {
        Personne resultat = null;
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT * FROM personne WHERE id = ?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            resultat = new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"));
        }
        rs.close();
        ps.close();
        return resultat;
    }

    public static ArrayList<Personne> findByName(String name) throws SQLException {
        ArrayList<Personne> liste = new ArrayList<Personne>();
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT * FROM personne WHERE nom = ?");
        ps.setString(1, name);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            liste.add(new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom")));
        }
        rs.close();
        ps.close();
        return liste;
    }

    // ---------- Persistance ----------

    // insertion si la personne n'est pas en base (id == -1), sinon mise à jour
    public void save() throws SQLException {
        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException {
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO personne (nom, prenom) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, this.nom);
        ps.setString(2, this.prenom);
        ps.executeUpdate();

        // on récupère l'id généré par la base
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            this.id = rs.getInt(1);
        }
        rs.close();
        ps.close();
    }

    private void update() throws SQLException {
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(
                "UPDATE personne SET nom = ?, prenom = ? WHERE id = ?");
        ps.setString(1, this.nom);
        ps.setString(2, this.prenom);
        ps.setInt(3, this.id);
        ps.executeUpdate();
        ps.close();
    }

    public void delete() throws SQLException {
        if (this.id != -1) {
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("DELETE FROM personne WHERE id = ?");
            ps.setInt(1, this.id);
            ps.executeUpdate();
            ps.close();
            this.id = -1;
        }
    }
}