package ServerTK.Gestori;

import java.sql.*;
import java.util.Date;
import org.mindrot.jbcrypt.BCrypt;

import ServerTK.Modelli.Utente;
import ServerTK.Modelli.Utente.Ruolo;

public class GestoreUtenti {

    //metodi
    //metodo per inserire utente nella tabella Utenti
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
