package activeRecord;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestFilm {

    private Personne spielberg;
    private Personne scott;
    private Personne kubrick;
    private Personne fincher;

    private Film requin;
    private Film alien;
    private Film bladeRunner;
    private Film seven;

    @BeforeEach
    public void preparation() throws SQLException, RealisateurAbsentException {
        // on supprime d'abord (film avant personne à cause de la clé étrangère)
        Film.deleteTable();
        Personne.deleteTable();

        Personne.createTable();
        Film.createTable();

        spielberg = new Personne("Spielberg", "Steven");
        spielberg.save();
        scott = new Personne("Scott", "Ridley");
        scott.save();
        kubrick = new Personne("Kubrick", "Stanley");
        kubrick.save();
        fincher = new Personne("Fincher", "David");
        fincher.save();

        requin = new Film("Les Dents de la mer", spielberg);
        requin.save();
        alien = new Film("Alien", scott);
        alien.save();
        bladeRunner = new Film("Blade Runner", scott);
        bladeRunner.save();
        seven = new Film("Seven", fincher);
        seven.save();
    }

    @AfterEach
    public void nettoyage() throws SQLException {
        // film d'abord, sinon la clé étrangère bloque la suppression de personne
        Film.deleteTable();
        Personne.deleteTable();
    }

    @Test
    public void testFindByIdExistant() throws SQLException {
        Film f = Film.findById(alien.getId());
        assertNotNull(f);
        assertEquals("Alien", f.getTitre());
    }

    @Test
    public void testFindByIdInexistant() throws SQLException {
        assertNull(Film.findById(9999));
    }

    @Test
    public void testGetRealisateur() throws SQLException {
        Personne r = seven.getRealisateur();
        assertNotNull(r);
        assertEquals(fincher.getId(), r.getId());
        assertEquals("Fincher", r.getNom());
    }

    @Test
    public void testFindByRealisateur() throws SQLException {
        ArrayList<Film> filmsScott = Film.findByRealisateur(scott);
        assertEquals(2, filmsScott.size());

        ArrayList<Film> filmsSpielberg = Film.findByRealisateur(spielberg);
        assertEquals(1, filmsSpielberg.size());
        assertEquals("Les Dents de la mer", filmsSpielberg.get(0).getTitre());
    }

    @Test
    public void testFindByRealisateurSansFilm() throws SQLException {
        ArrayList<Film> films = Film.findByRealisateur(kubrick);
        assertEquals(0, films.size());
    }

    @Test
    public void testSaveNouveauFilm() throws SQLException, RealisateurAbsentException {
        Film shining = new Film("Shining", kubrick);
        assertEquals(-1, shining.getId());

        shining.save();

        assertTrue(shining.getId() > 0);
        Film relu = Film.findById(shining.getId());
        assertEquals("Shining", relu.getTitre());
        assertEquals(kubrick.getId(), relu.getRealisateur().getId());
    }

    @Test
    public void testSaveModification() throws SQLException, RealisateurAbsentException {
        int idAvant = seven.getId();
        seven.setTitre("Se7en");
        seven.save();

        assertEquals(idAvant, seven.getId());
        Film relu = Film.findById(idAvant);
        assertEquals("Se7en", relu.getTitre());
        // pas de doublon créé
        assertEquals(1, Film.findByRealisateur(fincher).size());
    }

    @Test
    public void testDelete() throws SQLException {
        int idSupprime = alien.getId();
        alien.delete();

        assertEquals(-1, alien.getId());
        assertNull(Film.findById(idSupprime));
        assertEquals(1, Film.findByRealisateur(scott).size());
    }

    // cas de la question 12.4 : réalisateur créé hors base (id == -1)
    @Test
    public void testSaveRealisateurAbsent() {
        Personne inconnu = new Personne("Inconnu", "Test");
        assertEquals(-1, inconnu.getId());

        Film orphelin = new Film("Film orphelin", inconnu);

        assertThrows(RealisateurAbsentException.class, () -> {
            orphelin.save();
        });
    }
}