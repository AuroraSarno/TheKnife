package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import ServerTK.RMI.TheKnifeInterface;
import eccezioni.ListaVuotaException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.io.InputStream;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DettaglioRistoranteController {

    @FXML
    private Label lblNumeroRecensioni;
    @FXML
    private Label lblTitolo;
    @FXML
    private Label lblCategoriaPrezzo;
    @FXML
    private Label lblStelle;
    @FXML
    private Label lblIndirizzo;
    @FXML
    private Label lblServizi;
    @FXML
    private Button btnLasciaRecensione;
    @FXML
    private VBox contenitoreRecensioni;
    @FXML
    private Button btnPreferito;
    @FXML
    private ImageView imgCuore;

    private Ristorante ristoranteCorrente;
    private boolean isPreferito;


    public void impostaDati(Ristorante ristorante) {

        if(ristorante == null){return;}
        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        //Aggiorno i testi semplici della colonna fissa
        lblTitolo.setText(ristorante.getNome());
        try {
            lblIndirizzo.setText("📍 " + theKnife.getNomeCittaDaID(ristorante.getId_citta()) + " - " + ristorante.getIndirizzo());
        } catch (RemoteException e) {
            System.err.println("Errore connessione server RMI "+ e.getMessage());
            lblIndirizzo.setText("📍 " + "Città non trovata" + " - " + ristorante.getIndirizzo());
        }
        lblCategoriaPrezzo.setText(ristorante.getTipoCucina() + " • ~" + ristorante.getPrezzoMedio() + "€");
        if(ristorante.getStelle() != null){
            lblStelle.setText("⭐ " + ristorante.getStelle());
        }else{
            lblStelle.setText("⭐ Nessun voto");
        }
        ristoranteCorrente = ristorante;
        //Converto i true/false in parole per i servizi
        String testoDelivery = ristorante.getDelivery() ? "Sì" : "No";
        String testoPrenotazione = ristorante.getPrenotazione() ? "Sì" : "No";
        lblServizi.setText("🛵 Consegna: " + testoDelivery + "  |  📅 Prenotazione: " + testoPrenotazione);

        Utente utente = Sessione.getInstance().getUtenteLoggato();

        if(utente == null || utente.getRuolo() == Utente.Ruolo.RISTORATORE) {
            btnLasciaRecensione.setVisible(false);
            btnLasciaRecensione.setManaged(false);
            btnPreferito.setVisible(false);
            btnPreferito.setDisable(true);
        }else {
            btnLasciaRecensione.setVisible(true);
            btnLasciaRecensione.setManaged(true);
            btnPreferito.setVisible(true);
            btnPreferito.setDisable(false);

            this.isPreferito = checkPreferito(utente, ristoranteCorrente);
            aggiornaIconaCuore();
        }

        ricaricaRecensione();

    }

    private void ricaricaRecensione(){
        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        List<Recensione> listRec = new ArrayList<>();
        boolean caricamentoRiuscito = false;
        try {
            listRec = theKnife.visualizzaRecensioniPerRistoratore(ristoranteCorrente);
            caricamentoRiuscito = true;
        } catch (RemoteException e) {
            System.err.println("Errore connessione server RMI: "+ e.getMessage());
        }
        if(caricamentoRiuscito){
            aggiornaMediaStelleUI(listRec);
        }
        stampaGrigliaRecensioni(listRec);
    }


    private void aggiornaMediaStelleUI(List<Recensione> recensioni){
        if(recensioni == null || recensioni.isEmpty()){
            lblStelle.setText("⭐ Nessun voto");
            lblNumeroRecensioni.setText("0 recensioni");
            return;
        }
        double somma = 0.0;
        for(Recensione rec : recensioni){
            somma += rec.getStelle();
        }
        double media = somma/ recensioni.size();
        String mediaFormattata = String.format(Locale.US, "%.1f", media);
        lblStelle.setText("⭐ " + mediaFormattata);
        lblNumeroRecensioni.setText(recensioni.size() == 1 ? recensioni.size() + " recensione" : recensioni.size() + " recensioni");

    }

    private boolean checkPreferito(Utente u, Ristorante r){

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        try{

            List<Ristorante> visualPreferiti = theKnife.visualizzaPreferiti(u);
            for(Ristorante rist : visualPreferiti) {
                if (rist.getId_ristorante() == r.getId_ristorante()) {
                    return true;
                }
            }

        } catch (ListaVuotaException e) {
            System.out.println("Lista preferiti vuota per utente: " + u.getUsername() + e.getMessage());
        } catch (RemoteException e) {
            System.err.println("Errore connessione server RMI: "+ e.getMessage());
        }
        return false;
    }

    public void stampaGrigliaRecensioni(List<Recensione> recensioni){

        contenitoreRecensioni.getChildren().clear();
        if(recensioni == null || recensioni.isEmpty()){
            contenitoreRecensioni.setAlignment(Pos.CENTER);
            Label avviso = new Label("Nessuna recensione disponibile");
            avviso.setStyle("-fx-text-fill: #777777; -fx-font-style: italic; -fx-font-size: 18px;");
            contenitoreRecensioni.getChildren().add(avviso);
            return;
        }

        contenitoreRecensioni.setAlignment(Pos.TOP_LEFT);

        for(Recensione r : recensioni){
            try {

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/CardRecensione.fxml"));
                Parent cardGrafica =  loader.load();

                CardRecensioneController cardRecensioneController = loader.getController();
                cardRecensioneController.impostaDatiRecensione(r, () -> ricaricaRecensione());

                contenitoreRecensioni.getChildren().add(cardGrafica);

            } catch (Exception e) {
                System.out.println("Errore nel caricamento della card");
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void tornaIndietro(){
         try{
             String percorso;
             String titolo;
             Utente u = Sessione.getInstance().getUtenteLoggato();
             if(u != null && u.getRuolo() == Utente.Ruolo.RISTORATORE){
                 percorso = "/graficaFXML/ristoratore/AreaRistoratore.fxml";
                 titolo = "Area Ristoratore";
             }else{
                 percorso = "/graficaFXML/ricerca/Utenti.fxml";
                 titolo = "Area Utente";
             }
             FXMLLoader loader = new FXMLLoader(getClass().getResource(percorso));
             Parent root = loader.load();

             Stage stageAttuale = (Stage) contenitoreRecensioni.getScene().getWindow();
             stageAttuale.getScene().setRoot(root);
             stageAttuale.setTitle(titolo);


         }catch(Exception e){
             e.printStackTrace();
         }
    }

    @FXML
    public void lasciaRecensione(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/popup/AggiungiRecensione.fxml"));
            Parent root = loader.load();

            AggiuntaRecensioneController aggiuntaRecensioneController = loader.getController();
            aggiuntaRecensioneController.impostaRistorante(ristoranteCorrente);

            Stage popUpAggRecensione = new Stage();
            popUpAggRecensione.setScene(new Scene(root));
            popUpAggRecensione.initOwner(btnLasciaRecensione.getScene().getWindow());
            popUpAggRecensione.initModality(Modality.APPLICATION_MODAL);
            popUpAggRecensione.showAndWait();

            if(aggiuntaRecensioneController.isSalvata()){
                ricaricaRecensione();
            }

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @FXML
    private void togglePreferito(){
        Utente utente = Sessione.getInstance().getUtenteLoggato();
        if(utente == null || utente.getRuolo() == Utente.Ruolo.RISTORATORE){
            return;
        }

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        boolean operazioneRiuscita = false;

        if(isPreferito) {
            try {
                theKnife.cancellaPreferiti(utente, ristoranteCorrente);
                operazioneRiuscita = true;
            } catch (ListaVuotaException e) {
                System.err.println("Lista preferiti vuota per utente: " + utente.getUsername() + e.getMessage());
            } catch (RemoteException e) {
                System.err.println("Errore connessione server RMI: " + e.getMessage());
            }
        } else{
                try {
                    theKnife.aggiungiPreferiti(utente, ristoranteCorrente);
                    operazioneRiuscita = true;
                } catch (IllegalArgumentException e) {
                    System.err.println("Ristorante già nei preferiti dell'utente: " + utente.getUsername() + e.getMessage());
                } catch (RemoteException e) {
                    System.err.println("Errore connessione server RMI: " + e.getMessage());
                }
            }

        if(operazioneRiuscita){
            isPreferito = !isPreferito;
            aggiornaIconaCuore();
        }
    }

    private void aggiornaIconaCuore(){
        String percorso = isPreferito ? "/immagini/Cuore Pieno.png" : "/immagini/Cuore vuoto.png";

        try(InputStream stream = getClass().getResourceAsStream(percorso)){
            if(stream != null){
                imgCuore.setImage(new Image(stream));
            }else {
                System.err.println("Immagine cuore non trovata: " + percorso);
            }
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}
