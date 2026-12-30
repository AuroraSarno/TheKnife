package controller;

import ServerTK.RMI.TheKnifeInterface;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.rmi.RemoteException;
import java.util.List;

public class AggiuntaRecensioneController {
    @FXML private TextArea testoRecensione;
    @FXML private Button stella1;
    @FXML private Button stella2;
    @FXML private Button stella3;
    @FXML private Button stella4;
    @FXML private Button stella5;
    @FXML private Button btnConferma;
    @FXML private Label lblTitolo;
    @FXML private Text erroreStelle, erroreTesto;
    //limite del testo della recensione
    private static final int MAX_LUNGHEZZA_TESTO = 250;

    private Recensione recensioneDaModificare;
    private Ristorante ristorante;
    private List<Button> stelle;
    private int votoSelezionato = 0; // 0 = nessuna stella ancora selezionata
    private boolean salvata = false;

    //metodo flag per i chiamanti della schermata per evitare di ricaricare la UI se il salvataggio non avviene
    public boolean isSalvata(){
        return salvata;
    }
    // Chiamato da chi apre il popup, subito dopo loader.load()
    //caso aggiunta
    public void impostaRistorante(Ristorante ristorante) {
        this.ristorante = ristorante;
        this.recensioneDaModificare = null;
        this.salvata =false;
        aggiornaModalita();
    }
    //gestione del caso modifica
    //metodo chiamato dalla schermata che vuole modificare la recensione, mi passa la recensione da modificare
    public void impostaRecensioneDaModificare(Recensione recensione) {
        this.recensioneDaModificare = recensione;
        if (recensione != null) {
            testoRecensione.setText(recensione.getTesto() == null ? "" : recensione.getTesto());
            impostaStelle(recensione.getStelle());
        }
        aggiornaModalita();
    }

    @FXML
    private void initialize() {
        erroreStelle.setVisible(false);
        erroreTesto.setVisible(false);
        stelle = List.of(stella1, stella2, stella3, stella4, stella5);
        aggiornaGraficaStelle(0);
    }

    @FXML
    private void gestisciClickStella(ActionEvent event) {
        Button cliccato = (Button) event.getSource();
        int indice = stelle.indexOf(cliccato);
        if (indice >= 0) {
            impostaStelle(indice + 1);
        }
    }

    public void impostaStelle(int voto) {
        this.votoSelezionato = voto;
        aggiornaGraficaStelle(voto);
        if (voto >= 1) {
            //resetto l'errore se clicco
            erroreStelle.setVisible(false);
        }
    }

    private void aggiornaGraficaStelle(int numeroStelle) {
        for (int i = 0; i < stelle.size(); i++) {
            Button s = stelle.get(i);
            boolean accesa = i < numeroStelle;
            s.setText(accesa ? "★" : "☆");
        }
    }
    @FXML
    public void annulla(){
        chiudiFinestra();
    }
    @FXML
    public void conferma(ActionEvent event){
        //azzeriamo errori nel caso fossero visibili da prima
        erroreStelle.setVisible(false);
        erroreTesto.setVisible(false);
        if(votoSelezionato<1 || votoSelezionato > 5){
            erroreStelle.setVisible(true);
            return;
        }
        String testo = (testoRecensione.getText() == null) ? "":testoRecensione.getText().trim();
        if(testo.isEmpty()) {
            erroreTesto.setText("Il testo della recensione non può essere vuoto");
            erroreTesto.setVisible(true);
            return;
        }
        if(testo.length() > MAX_LUNGHEZZA_TESTO){
            erroreTesto.setText("Limite massimo di 250 caratteri raggiunto, inserire un testo più corto");
            erroreTesto.setVisible(true);
            return;
        }
        Utente loggato = Sessione.getInstance().getUtenteLoggato();
        if(loggato==null || loggato.getRuolo() != Utente.Ruolo.CLIENTE){
            mostraErrore("Errore","Sessione utente non valida. Riprova.");
            return;
        }
        boolean inModifica = (recensioneDaModificare != null);
        if (!inModifica && ristorante == null) {
            mostraErrore("Errore", "Ristorante non valido. Riprova.");
            return;
        }
        try {
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            if(inModifica){
                theKnife.modificaRecensione(recensioneDaModificare, testoRecensione.getText(),votoSelezionato,loggato);
            }else{
            theKnife.inserisciRecensione(ristorante, 0,testoRecensione.getText(),votoSelezionato, loggato.getUsername());
            }
            this.salvata = true;
            chiudiFinestra();
        }catch(RemoteException e){
            e.printStackTrace();
            mostraErrore("Errore di connessione",
                    "Impossibile salvare la recensione. Controlla che il server sia attivo.");
        }
    }

    private void chiudiFinestra() {
        Stage finestraDaChiudere = (Stage) testoRecensione.getScene().getWindow();
        finestraDaChiudere.close();
    }

    //in caso il caricamento della recensione non vada a buon fine lo mostro
    private void mostraErrore(String titolo, String errore) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(errore);
        alert.showAndWait();
    }



    private void aggiornaModalita() {
        boolean inModifica = (recensioneDaModificare != null);
        lblTitolo.setText(inModifica ? "Modifica recensione" : "Inserisci una recensione");
        btnConferma.setText(inModifica ? "Salva modifiche" : "Aggiungi recensione");
    }

}
