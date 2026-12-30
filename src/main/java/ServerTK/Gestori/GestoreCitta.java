package ServerTK.Gestori;

import ServerTK.Modelli.Citta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * gestisce la logica delle città interfacciandosi con il database
 *
 * @author Matteo Mongelli 760960 Varese
 * @author Aurora Sarno 763021 VA
 */
public class GestoreCitta {

    public List<Citta> listaCittaPerNazione(String nazione) {
        List<Citta> citta = new ArrayList<>();
        String query = "SELECT * FROM citta WHERE nazione=? ORDER BY nome";
        try (Connection connection = ConnessioneDatabase.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);) {
            preparedStatement.setString(1, nazione);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Citta c = new Citta(resultSet.getInt("id_citta"), resultSet.getString("nome"), resultSet.getString("nazione"), resultSet.getDouble("latitudine"), resultSet.getDouble("longitudine"));
                citta.add(c);
            }
            return citta;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    public List<String> listaNazione() {
        List<String> nazioni = new ArrayList<>();
        String query = "SELECT DISTINCT nazione FROM citta ORDER BY nazione";
        try (Connection connection = ConnessioneDatabase.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery();) {
            while (resultSet.next()) {
                nazioni.add(resultSet.getString("nazione"));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return nazioni;
    }

    /**
     * metodo utility che calcola la distanza tra due punti geografici usando la formula di Haversine
     */
    public static double calcolaDistanza(double lat1, double lon1, double lat2, double lon2) {
        final int RAGGIO_TERRA_KM = 6371;

        //conversione in radianti per i successivi calcoli
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        //calcolo della differenza tra le coordinate
        double deltaLat = lat2Rad - lat1Rad;
        double deltaLon = lon2Rad - lon1Rad;

        //formula di Haversine
        double a = Math.pow(Math.sin(deltaLat / 2), 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.pow(Math.sin(deltaLon / 2), 2);
        a=Math.min(1.0, Math.max(0.0, a));
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // conversione in Km della distanza
        return RAGGIO_TERRA_KM * c;
    }

    //metodo per restituire al client le citta vicine a una data
    public List<Integer> getIdCittaVicine(int idCittaRiferimento) throws SQLException {
        //per scelta progettuale, le citta sono considerate vicine a 50km di distanza
        double raggioKm=50;
        List<Integer> idVicine = new ArrayList<>();
        double latRef;
        double lonRef;

        String sql = "SELECT latitudine, longitudine FROM citta WHERE id_citta = ?";
        try (Connection conn= ConnessioneDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCittaRiferimento);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return idVicine;
                }
                latRef = rs.getDouble("latitudine");
                if (rs.wasNull()) return idVicine;
                lonRef = rs.getDouble("longitudine");
                if (rs.wasNull()) return idVicine;
            }
        }

        String sqlTutte = "SELECT id_citta, latitudine, longitudine FROM citta";
        try (Connection conn = ConnessioneDatabase.getConnection();
                PreparedStatement ps = conn.prepareStatement(sqlTutte);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id_citta");
                double lat = rs.getDouble("latitudine");
                if (rs.wasNull()) continue;
                double lon = rs.getDouble("longitudine");
                if (rs.wasNull()) continue;

                if (id == idCittaRiferimento || calcolaDistanza(latRef, lonRef, lat, lon) <= raggioKm) {
                    idVicine.add(id);
                }
            }
        }
        return idVicine;
    }

    public String getNomeCittaDaID(int id){
        String sql = "SELECT nome FROM Citta WHERE id_citta = ?";
        String nomeCitta = "";

        try(Connection con = ConnessioneDatabase.getConnection(); PreparedStatement ps = con.prepareStatement(sql)){

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    nomeCitta = rs.getString("nome");
                }
            }

        }catch(SQLException e){
            System.out.println("Errore cerca nome città con ID: " + id + e.getMessage());
        }
        return nomeCitta;
    }
}
