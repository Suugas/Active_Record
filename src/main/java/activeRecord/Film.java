package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Active Record pour la table film.
 * Attention : la colonne en base s'appelle id_rea (l'attribut Java id_real).
 */
public class Film {

    private String titre;
    private int id;
    private int id_real;

    // nouveau film, pas encore en base
    public Film(String titre, Personne realisateur) {
        this.id = -1;
        this.titre = titre;
        this.id_real = realisateur.getId();   // vaut -1 si le réalisateur n'est pas en base
    }

    // pour reconstruire un film depuis un ResultSet
    private Film(int id, String titre, int id_real) {
        this.id = id;
        this.titre = titre;
        this.id_real = id_real;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String toString() {
        return "Film [id=" + id + ", titre=" + titre + ", id_real=" + id_real + "]";
    }

    public Personne getRealisateur() throws SQLException {
        return Personne.findById(this.id_real);
    }

    // ---------- DDL ----------

    public static void createTable() throws SQLException {
        Connection c = DBConnection.getConnection();
        String sql = "CREATE TABLE film ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "titre VARCHAR(40) NOT NULL, "
                + "id_rea INT, "
                + "FOREIGN KEY (id_rea) REFERENCES personne(id))";
        Statement st = c.createStatement();
        st.executeUpdate(sql);
        st.close();
    }

    public static void deleteTable() throws SQLException {
        Connection c = DBConnection.getConnection();
        Statement st = c.createStatement();
        st.executeUpdate("DROP TABLE IF EXISTS film");
        st.close();
    }

    // ---------- Recherches ----------

    // retourne null si le film n'existe pas
    public static Film findById(int id) throws SQLException {
        Film resultat = null;
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT * FROM film WHERE id = ?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            resultat = new Film(rs.getInt("id"), rs.getString("titre"), rs.getInt("id_rea"));
        }
        rs.close();
        ps.close();
        return resultat;
    }

    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException {
        ArrayList<Film> liste = new ArrayList<Film>();
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT * FROM film WHERE id_rea = ?");
        ps.setInt(1, p.getId());
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            liste.add(new Film(rs.getInt("id"), rs.getString("titre"), rs.getInt("id_rea")));
        }
        rs.close();
        ps.close();
        return liste;
    }

    // ---------- Persistance ----------

    public void save() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException(
                    "Le réalisateur du film \"" + this.titre + "\" n'est pas enregistré en base");
        }
        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException {
        Connection c = DBConnection.getConnection();
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO film (titre, id_rea) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, this.titre);
        ps.setInt(2, this.id_real);
        ps.executeUpdate();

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
                "UPDATE film SET titre = ?, id_rea = ? WHERE id = ?");
        ps.setString(1, this.titre);
        ps.setInt(2, this.id_real);
        ps.setInt(3, this.id);
        ps.executeUpdate();
        ps.close();
    }

    public void delete() throws SQLException {
        if (this.id != -1) {
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("DELETE FROM film WHERE id = ?");
            ps.setInt(1, this.id);
            ps.executeUpdate();
            ps.close();
            this.id = -1;
        }
    }
}