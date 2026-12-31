package ServerTK.Gestori;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.Scanner;

//classe per popolare al primo avvio le tabelle ristoranti e citta tramite file csv
public class PopolamentoDatabase {
    public static void main(String[] args){
        //connessione al database
        Scanner scanner=new Scanner(System.in);
        boolean connesso=false;
        Connection con=null;
        while(!connesso){
            System.out.println("Inserire username database:");
            String dbUser=scanner.nextLine().trim();
            System.out.println("Inserire password database:");
            String password=scanner.nextLine();
            ConnessioneDatabase.setCredenziali(dbUser,password);
            try {
                con = ConnessioneDatabase.getConnection();
                connesso = true;
            }catch (SQLException e){
                System.out.println("Credenziali errate o database non avviato, riprovare.");
            }
        }
        String percorsoCSVCitta = "data/worldcities.csv";
        String percorsoCSVRistoranti="data/ristorantiTheKnife.csv";
        try(Connection connessione=con){
            importaCittaDaCSV(connessione, percorsoCSVCitta);
            importaRistorantiDaCSV(connessione,percorsoCSVRistoranti);
        }catch(SQLException e){
            System.err.println("Errore nella chiusura della connessione: "+e.getMessage());
        }

    }
    private static Integer trovaIdCitta(Connection con, String nomeCitta, String nomeNazione) throws SQLException {
        String sql = "SELECT id_citta FROM Citta WHERE LOWER(nome) = LOWER(?) AND LOWER(nazione) = LOWER(?) LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nomeCitta.trim());
            ps.setString(2, nomeNazione.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_citta");
                }
            }
        }
        return null;
    }
    //in caso nel csv non ci sia la nazione, utilizziamo le coordinate
    private static Integer trovaIdCittaPerNomeECoordinate(Connection con, String nomeCitta, double latitudine, double longitudine) throws SQLException{
        String sql ="SELECT id_citta FROM Citta WHERE LOWER(TRIM(nome)) = LOWER(TRIM(?)) AND ABS(latitudine - ?) < 2 AND ABS(longitudine - ?) < 2 ORDER BY (POWER(latitudine - ?, 2) + POWER(longitudine - ?, 2)) ASC LIMIT 1";
        try(PreparedStatement ps = con.prepareStatement(sql);){
            ps.setString(1,nomeCitta);
            ps.setDouble(2, latitudine);
            ps.setDouble(3, longitudine);
            ps.setDouble(4, latitudine);
            ps.setDouble(5, longitudine);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return rs.getInt("id_citta");
                }
            }
        }
        return null;
    }
    public static void importaRistorantiDaCSV(Connection con,String percorsoFile) {
        String sqlRistorante = "INSERT INTO Ristoranti (nome, indirizzo, latitudine, longitudine, prezzoMedio, delivery, prenotazione, tipoCucina, stelle, usernameRistoratore, id_citta) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (BufferedReader br = new BufferedReader(new FileReader(percorsoFile));
             PreparedStatement psRist = con.prepareStatement(sqlRistorante)) {
            //saltiamo la riga di intestazione
            String riga = br.readLine();
            //controlli sull'importazione
            int inseriti = 0;
            int saltati = 0;
            int recuperatiSenzaNazione = 0;
            String[] ristoratoriDemo = {"ristoratore1", "ristoratore2", "ristoratore3"};
            //contatore per assegnare 10 ristoranti ai ristoratori demo
            int ristorantiPerRistoratore = 10;

            while ((riga = br.readLine()) != null) {
                if (riga.isBlank()) continue;
                String[] campi = riga.split(";(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                String nome = campi[0].replace("\"", "").trim();
                String nomeNazione = campi[1].replace("\"", "").trim();
                String nomeCitta = campi[2].replace("\"", "").trim();
                String indirizzo = campi[3].replace("\"", "").trim();
                double latitudine = Double.parseDouble(campi[4].replace("\"", "").trim().replace(",", "."));
                double longitudine = Double.parseDouble(campi[5].replace("\"", "").trim().replace(",", "."));
                int prezzoMedio = Integer.parseInt(campi[6].replace("\"", "").trim());
                boolean delivery = Boolean.parseBoolean(campi[7].replace("\"", "").trim());
                boolean prenotazione = Boolean.parseBoolean(campi[8].replace("\"", "").trim());
                String tipoCucina = campi[9].replace("\"", "").trim();

                Integer idCitta;
                if(nomeNazione.isBlank() || nomeNazione.equalsIgnoreCase("null")){
                    idCitta =trovaIdCittaPerNomeECoordinate(con, nomeCitta, latitudine, longitudine);
                    if(idCitta!=null){
                        recuperatiSenzaNazione++;
                    }
                }else {
                    idCitta = trovaIdCitta(con, nomeCitta, nomeNazione);
                }
                if (idCitta == null) {
                    System.out.println("Città non trovata per il ristorante '" + nome + "':" + nomeCitta + "," + nomeNazione);
                    saltati++;
                    continue;
                }

                psRist.setString(1, nome);
                psRist.setString(2, indirizzo);
                psRist.setDouble(3, latitudine);
                psRist.setDouble(4, longitudine);
                psRist.setInt(5, prezzoMedio);
                psRist.setBoolean(6, delivery);
                psRist.setBoolean(7, prenotazione);
                psRist.setString(8, tipoCucina);
                psRist.setNull(9, Types.DOUBLE); // stelle inizialmente NULL
                int gruppo = inseriti/ristorantiPerRistoratore;
                if(gruppo < ristoratoriDemo.length){
                    psRist.setString(10, ristoratoriDemo[gruppo]);
                }else{
                    psRist.setNull(10, Types.VARCHAR);
                }
                psRist.setInt(11, idCitta);

                psRist.executeUpdate();
                inseriti++;
            }
            System.out.println("Importazione completata. \nInseriti:"+inseriti+"\nRecuperati senza nazione: "+recuperatiSenzaNazione+ "\nSaltati (citta mancante): " +saltati);

        } catch(IOException e){
                System.err.println("Errore durante l'importazione dei ristoranti:"+e.getMessage());
                e.printStackTrace();
        } catch (SQLException e) {
           System.err.println("Errore durante l'importazione dei ristoranti, lato db:"+e.getMessage());
        }
    }
    //importa le citta da csv dato
    public static void importaCittaDaCSV(Connection con,String percorsoFile) {
        // Richiede il vincolo UNIQUE (nome, nazione, latitudine, longitudine) nella tabella Citta (evita duplicati)
        String sql = "INSERT INTO Citta (nome, nazione, latitudine, longitudine) " +
                "VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING"; //se c'è conflitto=duplicato=non inserisco
        boolean autoCommitOriginale = true;
        try {
            autoCommitOriginale = con.getAutoCommit();
            con.setAutoCommit(false); //velocizziamo l'inseriemnto
            try (BufferedReader br = new BufferedReader(new FileReader(percorsoFile));
                 PreparedStatement ps = con.prepareStatement(sql)) {
                // Salta la riga di intestazione
                String riga = br.readLine();
                int numRiga = 1;
                int contatore = 0;
                int saltate = 0;

                while ((riga = br.readLine()) != null) {
                    numRiga++;
                    if (riga.isBlank()) continue;
                    //considero solo i ; separatori e ignoro tutti gli altri
                    String[] campi = riga.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                    if (campi.length < 5) {
                        System.out.println("Riga " + numRiga + "saltata (colonne insufficienti)" + riga);
                        saltate++;
                        continue;
                    }
                    String nomeCitta = campi[0].replace("\"", "").trim();
                    String strLatitudine = campi[2].replace("\"", "").trim();
                    String strLongitudine = campi[3].replace("\"", "").trim();
                    String nomeNazione = campi[4].replace("\"", "").trim();

                    if (nomeCitta.isEmpty() || nomeNazione.isEmpty()) {
                        saltate++;
                        continue;
                    }
                    double latitudine;
                    double longitudine;
                    try {
                        latitudine = Double.parseDouble(strLatitudine);
                        longitudine = Double.parseDouble(strLongitudine);
                    } catch (NumberFormatException e) {
                        System.err.println("Riga" + numRiga + "saltata (coordinate non valide: " + strLatitudine + "," + strLongitudine + ") ->" + riga);
                        saltate++;
                        continue;
                    }
                    ps.setString(1, nomeCitta);
                    ps.setString(2, nomeNazione);
                    ps.setDouble(3, latitudine);
                    ps.setDouble(4, longitudine);
                    ps.addBatch();
                    contatore++;

                    // Esegue il batch ogni 1000 righe per non appesantire la memoria
                    if (contatore % 1000 == 0) {
                        ps.executeBatch();
                    }
                }

                ps.executeBatch(); // Inserisce le righe rimanenti
                con.commit();      // Conferma le modifiche nel database
                System.out.println("Importazione completata! Importate " + contatore + " città, saltate " + saltate + ".");
            }
        } catch (IOException | SQLException e) {
            try {
                if (!con.getAutoCommit()) {
                    con.rollback();
                }
            }catch(SQLException ex) {
                System.err.println("Errore durante il rollback: " + e.getMessage());
            }
            System.err.println("Errore durante l'importazione delle città: " + e.getMessage());
            e.printStackTrace();
        } finally{
            try {
                con.setAutoCommit(autoCommitOriginale);
            }catch (SQLException e){
                System.err.println("Errore nel ripristino dell'autoCommit: "+e.getMessage());
            }
        }
    }
}
