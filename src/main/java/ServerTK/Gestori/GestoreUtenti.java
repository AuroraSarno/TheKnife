/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ServerTK.Gestori;

import java.sql.*;
import java.util.Date;
import org.mindrot.jbcrypt.BCrypt;
import ServerTK.Modelli.Utente;
import ServerTK.Modelli.Utente.Ruolo;

/**
 * Gestisce la logica della tabella <code>utenti</code> interfacciandosi con il database
 * @author Aurora Sarno
 */
public class GestoreUtenti {

    //metodo per inserire utente nella tabella Utenti

    /**
     * Aggiunge un'entità <code>Utente</code> alla tabella <code>utenti</code>, permettendo all'utente di registrarsi al server.
     * <p>Per fornire sicurezza, la password non viene salvata in chiaro, ma viene cryptata tramite <code>BCrypt</code></p>
     * @param username Lo username dell'utente
     * @param nome Il nome dell'utente
     * @param cognome Il cognome dell'utente
     * @param password La password dell'utente
     * @param domicilio L'indirizzo dell'utente
     * @param data La data di nascita dell'utente, può essere passata come valore <code>NULL</code>
     * @param ruolo Il ruolo dell'utente all'interno dell'applicazione, può essere <code>CLIENTE</code> o <code>RISTORATORE</code>
     * @return Restituisce un <code>boolean</code> per confermare se la registrazione è andata a buon fine (<code>true</code>) o qualcosa è andato storto (<code>false</code>)
     */
    public boolean registrazione(String username, String nome, String cognome, String password, String domicilio, Date data, Ruolo ruolo) {
        if (username == null || username.isBlank() || password == null || password.isBlank() || ruolo == null){
        return false;
        }
        String hashPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));
        String query= "INSERT into Utenti VALUES(?,?,?,?,?,?,?)";
        try(Connection connection= ConnessioneDatabase.getConnection();
            PreparedStatement statement=connection.prepareStatement(query);) {
            statement.setString(1, username);
            statement.setString(2, nome);
            statement.setString(3, cognome);
            statement.setString(4, hashPassword);
            statement.setString(5, domicilio);
            if(data == null){
                statement.setNull(6, Types.DATE);
            }else{
            statement.setDate(6, new java.sql.Date(data.getTime()));
            }
            statement.setString(7, ruolo.name());
            int righeModificate = statement.executeUpdate();
            return righeModificate > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }

    }

    /**
     * Verifica le credenziali passate dall'utente per accedere all'applicazione.
     * <p>Tramite una query ricerca se esiste un'utente che rispetti le credenziali passate</p>
     * @param username Lo username dell'utente che prova ad accedere
     * @param password La password dell'utente che prova ad accedere
     * @return Restituisce l'<code>Utente</code> che corrisponde ai parametri passati, in caso non ci sia corrispondenza viene restituito il valore <code>NULL</code>
     */
    public Utente login(String username, String password) {
        if(username == null || username.isBlank() || password == null){
            return null;
        }
        String query= "SELECT * FROM Utenti WHERE username = ?";
        try(Connection connection= ConnessioneDatabase.getConnection();
            PreparedStatement statement= connection.prepareStatement(query);){
            statement.setString(1,username);
            try(ResultSet resultSet= statement.executeQuery();) {
                if (resultSet.next()) {
                    String hashSalvato = resultSet.getString("password");
                    if (password != null && hashSalvato != null && BCrypt.checkpw(password, hashSalvato)) {
                        java.sql.Date dataSQL = resultSet.getDate("data_nascita");
                        Date dataNascita = (dataSQL != null) ? new Date(dataSQL.getTime()) : null;
                        return new Utente(resultSet.getString("username"),
                                null,
                                resultSet.getString("nome"),
                                resultSet.getString("cognome"),
                                resultSet.getString("domicilio"),
                                dataNascita,
                                Ruolo.valueOf(resultSet.getString("ruolo")));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }
}
