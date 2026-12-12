package activeRecord;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestPersonne {

    private Personne spielberg;
    private Personne scott;
    private Personne kubrick;
    private Personne fincher;

    @BeforeEach
    public void preparation() throws SQLException {
        // on supprime d'abord au cas où un test précédent aurait planté
        Personne.deleteTable();
        Personne.createTable();

        spielberg = new Personne("Spielberg", "Steven");
        spielberg.save();
        scott = new Personne("Scott", "Ridley");
        scott.save();
        kubrick = new Personne("Kubrick", "Stanley");
        kubrick.save();
        fincher = new Personne("Fincher", "David");
        fincher.save();
    }

    @AfterEach
    public void nettoyage() throws SQLException {
        Personne.deleteTable();
    }

    @Test
    public void testFindAll() throws SQLException {
        ArrayList<Personne> liste = Personne.findAll();
        assertEquals(4, liste.size());
    }

    @Test
    public void testFindByIdExistant() throws SQLException {
        Personne p = Personne.findById(kubrick.getId());
        assertNotNull(p);
        assertEquals("Kubrick", p.getNom());
        assertEquals("Stanley", p.getPrenom());
    }

    @Test
    public void testFindByIdInexistant() throws SQLException {
        Personne p = Personne.findById(9999);
        assertNull(p);
    }

    @Test
    public void testFindByName() throws SQLException {
        ArrayList<Personne> liste = Personne.findByName("Scott");
        assertEquals(1, liste.size());
        assertEquals("Ridley", liste.get(0).getPrenom());
    }

    @Test
    public void testFindByNameInconnu() throws SQLException {
        ArrayList<Personne> liste = Personne.findByName("Inconnu");
        assertEquals(0, liste.size());
    }

    @Test
    public void testSaveNouvellePersonne() throws SQLException {
        Personne nolan = new Personne("Nolan", "Christopher");
        assertEquals(-1, nolan.getId());

        nolan.save();

        assertTrue(nolan.getId() > 0, "l'id doit être généré par la base");
        assertEquals(5, Personne.findAll().size());

        Personne relue = Personne.findById(nolan.getId());
        assertEquals("Nolan", relue.getNom());
    }

    @Test
    public void testSaveMiseAJour() throws SQLException {
        int idAvant = fincher.getId();
        fincher.setNom("F_I_N_C_H_E_R");
        fincher.setPrenom("Davif");
        fincher.save();

        // l'id ne change pas et il n'y a pas de nouvelle ligne
        assertEquals(idAvant, fincher.getId());
        assertEquals(4, Personne.findAll().size());

        Personne relue = Personne.findById(idAvant);
        assertEquals("F_I_N_C_H_E_R", relue.getNom());
        assertEquals("Davif", relue.getPrenom());
    }

    @Test
    public void testDelete() throws SQLException {
        int idSupprime = spielberg.getId();
        spielberg.delete();

        assertEquals(-1, spielberg.getId());
        assertNull(Personne.findById(idSupprime));
        assertEquals(3, Personne.findAll().size());
    }
}