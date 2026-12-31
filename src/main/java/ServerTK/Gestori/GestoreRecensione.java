/**
 * Greta Giorgetti (761628, VA)
 */

package ServerTK.Gestori;

import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestoreRecensione {
    public GestoreRecensione() {
    }

    private Recensione estraiRec(ResultSet rs) throws SQLException {
        int id_recensione = rs.getInt("id_recensione");
        int id_ristorante = rs.getInt("id_ristorante");
        String testo = rs.getString("testo");
        int stelle = rs.getInt("stelle");
        String rispostaRecensione = rs.getString("risposta");
        String username = rs.getString("username");

        Recensione rec = new Recensione(id_recensione, id_ristorante, testo, stelle, rispostaRecensione, username);
        return rec;
    }

    public List<Recensione> getRecensioni() {
        List<Recensione> recensioni = new ArrayList<>();
        String query = "SELECT * FROM Recensioni";

        try (Connection conn = ConnessioneDatabase.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                recensioni.add(estraiRec(rs));
            }
        } catch (SQLException e) {
            System.out.println("Errore nel recupero delle recensioni: " + e.getMessage());
        }
        return recensioni;
    }

    public void modificaRecensione(Recensione rec, String testoMod, int stelleMod, Utente utente) throws IllegalArgumentException {
        if (utente == null || utente.getUsername() == null) {
            throw new IllegalArgumentException("Utente non valido");
        } else if(testoMod != null && testoMod.length()>250){
            throw new IllegalArgumentException("Testo recensione troppo lungo");
        } else if (stelleMod < 1 || stelleMod > 5) {
            throw new IllegalArgumentException("Valore stelle non valido");
        } else if (!utente.getUsername().equals(rec.getUsername())) {
            throw new IllegalArgumentException("Utente non autorizzato a modificare questa recensione");
        }

        boolean haTesto = (testoMod != null && !testoMod.trim().isEmpty());
        boolean haStelle = (stelleMod >= 1 && stelleMod <= 5);

        if (!haTesto && !haStelle) {
            return;
        }

        StringBuilder queryBuilder = new StringBuilder("UPDATE Recensioni SET ");
        if (haTesto) queryBuilder.append("testo = ?");
        if (haTesto && haStelle) queryBuilder.append(", ");
        if (haStelle) queryBuilder.append("stelle = ?");
        queryBuilder.append(" WHERE id_recensione = ? AND username = ?");

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(queryBuilder.toString())) {

            int paramIndex = 1;
            if (haTesto) pstmt.setString(paramIndex++, testoMod);
            if (haStelle) pstmt.setInt(paramIndex++, stelleMod);

            pstmt.setInt(paramIndex++, rec.getId_recensione());
            pstmt.setString(paramIndex, utente.getUsername());

            int righeMod = pstmt.executeUpdate();
            if (righeMod == 0) {
                throw new IllegalArgumentException("Recensione non trovata");
            }

            if(haStelle){

                aggiornaMediaStelle(conn, rec.getIdRistorante());

            }

        } catch (SQLException e) {
            System.out.println("Errore nella modifica della recensione: " + e.getMessage());
        }
    }

    public void rispondiRecensione(Recensione rec, String risposta) throws IllegalArgumentException {

        if (rec == null || risposta == null || risposta.isBlank() || risposta.length() > 250) {
            throw new IllegalArgumentException("Recensione o risposta non valida");
        }
        String query = "UPDATE Recensioni SET risposta = ? WHERE id_recensione = ?";

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, risposta);
            pstmt.setInt(2, rec.getId_recensione());

            int righeMod = pstmt.executeUpdate();
            if (righeMod == 0) {
                throw new IllegalArgumentException("Recensione non trovata nel database.");
            }

        } catch (SQLException e) {
            System.out.println("Errore durante il salvataggio della risposta: " + e.getMessage());
        }
    }

    public void inserisciRecensione(Ristorante ris, int id_recensione, String testo, int stelle, String username) {
        if(ris == null || username == null || testo == null || testo.isBlank() || stelle < 1 || stelle > 5){
            throw new IllegalArgumentException("Dati recensione non validi");
        }

        String insertQuery = "INSERT INTO Recensioni (testo, stelle, risposta, id_ristorante, username)" +
                " VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, testo);
            pstmt.setInt(2, stelle);
            pstmt.setNull(3, Types.VARCHAR);
            pstmt.setInt(4, ris.getId_ristorante());
            pstmt.setString(5, username);
            pstmt.executeUpdate();

            aggiornaMediaStelle(conn, ris.getId_ristorante());
        } catch (SQLException e) {
            System.out.println("Errore nell'inserimento della recensione: " + e.getMessage());
        }
    }

    public void eliminaRecensione(Recensione rec, Utente utente) throws IllegalArgumentException {
        //aggiunta di verifica su rec, utente, username non null
        if (rec == null || utente == null  || utente.getUsername() == null) {
            throw new IllegalArgumentException("Recensione o utente non validi");
        }

        if (!utente.getUsername().equals(rec.getUsername())) {
            throw new IllegalArgumentException("Utente non autorizzato a eliminare questa recensione");
        }
        String query = "DELETE FROM Recensioni WHERE id_recensione = ?";

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, rec.getId_recensione());
            int rigaMod = pstmt.executeUpdate();

            if (rigaMod == 0) {
                throw new IllegalArgumentException("Recensione non trovata");
            }
            //aggiornaMediaStelle(conn, rec.getIdRistorante());

        } catch (SQLException e) {
            System.out.println("Errore nell'eliminazione della recensione: " + e.getMessage());
        }
    }

    public List<Recensione> visualizzaRecensioniperUtente(Utente u) throws IllegalArgumentException {
        List<Recensione> recensioniUtente = new ArrayList<>();
        String query = "SELECT * FROM Recensioni WHERE username = ?";

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, u.getUsername());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    recensioniUtente.add(estraiRec(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Errore nel recupero delle recensioni per l'utente: " + e.getMessage());
        }

        if (recensioniUtente.isEmpty()) {
            throw new IllegalArgumentException("Nessuna recensione presente per questo utente.");
        }
        return recensioniUtente;
    }

    public List<Recensione> visualizzaRecensioniPerRistoratore(Ristorante ris) {
        List<Recensione> recensioniPerRistoratore = new ArrayList<>();
        String query = "SELECT * FROM Recensioni WHERE id_ristorante = ?";

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, ris.getId_ristorante());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    recensioniPerRistoratore.add(estraiRec(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Errore nel recupero delle recensioni per il ristoratore: " + e.getMessage());
        }
        return recensioniPerRistoratore;
    }

    public boolean haLasciatoRecensione(Utente u, Ristorante ris) {
        String query = "SELECT 1 FROM Recensioni WHERE username = ? AND id_ristorante = ?";
        boolean haLasciato = false;

        try (Connection conn = ConnessioneDatabase.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, u.getUsername());
            pstmt.setInt(2, ris.getId_ristorante());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    haLasciato = true;
                }
            }

        } catch (SQLException e) {
            System.out.println("Errore nella verifica della recensione: " + e.getMessage());
        }

        return haLasciato;
    }
    private void aggiornaMediaStelle(Connection conn, int idRistorante) throws SQLException{
        String query = "UPDATE Ristoranti SET media_stelle = " +
                "(SELECT AVG(stelle) FROM Recensioni WHERE id_ristorante = ?) " +
                "WHERE id_ristorante = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, idRistorante);
            pstmt.setInt(2, idRistorante);
            pstmt.executeUpdate();
        }
     }
}


