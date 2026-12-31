/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ServerTK.Gestori;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Mantiene memoria delle credenziali del database per permettere ai metodi del server di connettersi al database.
 * @author Aurora Sarno
 */
public class ConnessioneDatabase {
    /**
     * L'indirizzo del database locale.
     * <p>Mantiene memoria di dove si trova il database</code></p>
     */
    private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
    /**
     * Lo username del database.
     * <p>Mantiene memoria dello username del database, viene impostato dal metodo <code>setCredenziali</code></></p>
     */
    private static String dbUser = "";
    /**
     * La password per accedere al database.
     * <p>Mantiene memoria della password per accedere al database, viene impostato dal metodo <code>setCredenziali</code></p>
     */
    private static String dbPassword = "";

    /**
     * Salva nell'istanza di <code>ConnessioneDatabase</code> il <code>dbUser</code> e la <code>dbPassword</code>
     * @param username Lo username del database
     * @param password La password per accedere al database
     */
    public static void setCredenziali(String username, String password) {
        dbUser = username;
        dbPassword = password;
    }
    /**
     * Apre e restituisce una connessione (<code>Connection</code>) al database.
     * @return La <code>Connection</code> attiva verso il database
     * @throws SQLException Se si verifica un errore di accesso al database
     * (ad esempio credenziali errate o non impostate, URL non valido o server PostgreSQL non raggiungibile)
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, dbUser, dbPassword);
    }
}
