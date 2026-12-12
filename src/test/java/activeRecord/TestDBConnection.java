package activeRecord;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class TestDBConnection {

    // après chaque test, on remet la base d'origine pour ne pas gêner les autres tests
    @AfterEach
    public void remiseEnEtat() {
        DBConnection.setNomDB("testpersonne");
    }

    @Test
    public void testMemeInstance() throws SQLException {
        Connection c1 = DBConnection.getConnection();
        Connection c2 = DBConnection.getConnection();
        assertSame(c1, c2, "getConnection doit toujours retourner la même connexion");
    }

    @Test
    public void testTypeConnection() throws SQLException {
        Connection c = DBConnection.getConnection();
        assertNotNull(c);
        assertTrue(c instanceof Connection, "l'objet retourné doit être une java.sql.Connection");
    }

    @Test
    public void testChangementDeBase() throws SQLException {
        Connection avant = DBConnection.getConnection();

        // information_schema existe toujours sous MySQL
        DBConnection.setNomDB("information_schema");
        Connection apres = DBConnection.getConnection();

        assertNotSame(avant, apres, "après setNomDB on doit avoir une nouvelle connexion");
        assertTrue(avant.isClosed(), "l'ancienne connexion doit être fermée");
    }
}