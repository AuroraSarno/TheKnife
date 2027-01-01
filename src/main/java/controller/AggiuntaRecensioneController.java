/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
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

/**
 * Il controller della schermata <code>AggiungiRecensione.fxml</code>, gestisce l'aggiunta e la modifica di una recensione.
 */
public class AggiuntaRecensioneController {
    /**
     * Area di testo per l'inserimento del testo della recensione.
     */
    @FXML private TextArea testoRecensione;
    /**
     * Bottone per la stella di indice 0
     */
    @FXML private Button stella1;
    /**
     * Bottone per la stella di indice 1
     */
    @FXML private Button stella2;
    /**
     * Bottone per la stella di indice 2
     */
    @FXML private Button stella3;
    /**
     * Bottone per la stella di indice 3
     */
    @FXML private Button stella4;
    /**
     * Bottone per la stella di indice 4
     */
    @FXML private Button stella5;
    /**
     * Bottone per confermare l'operazione.
     */
    @FXML private Button btnConferma;
    /**
     * Titolo visualizzato della schermata.
     * <p>In base alla modalità della schermata (aggiunta/modifica) può avere 2 valori diversi per indicare la modalità</p>
     */
    @FXML private Label lblTitolo;
    /**
     * Testo di errore per le stelle della recensione.
     * <p>Inizialmente non visibile, mostra l'errore in caso di stelle con un valore minore di 1</p>
     */
    @FXML private Text erroreStelle;
    /**
     * Testo di errore per il testo della recensione.
     * <p>Inizialmente non visibile, mostra l'errore in caso di testo più lungo di <code>MAX_LUNGHEZZA_TESTO</code></p>
     */
    @FXML private Text erroreTesto;
    /**
     * Limite del testo della recensione.
     * <p>Il testo della recensione non può essere più lungo di 250 caratteri</p>
     */
    private static final int MAX_LUNGHEZZA_TESTO = 250;
    /**
     * Memorizza la recensione da modificare.
     * <p>Ha valore <code>NULL</code> in caso la modalità impostata sia di aggiunta</p>
     */
    private Recensione recensioneDaModificare;
    /**
     * Memorizza il ristorante a cui si riferisce la recensione.
     */
    private Ristorante ristorante;
    /**
     * Identifica l'indice dei bottoni stella
     */
    private List<Button> stelle;
    /**
     * Memorizza il voto selezionato.
     * <p>Inizializzato a 0, ovvero nessuna stella ancora selezionata</p>
     */
    private int votoSelezionato = 0;
    /**
     * Booleano che memorizza se la recensione è stata inserita/modificata.
     */
    private boolean salvata = false;

    /**
     * Restituisce un boolean che informa il chiamante se la recensione è stata inserita o modificata
     * <p>Metodo flag utilizzato dai chiamanti della schermata per evitare di ricaricare la UI se il salvataggio della recensione non avviene</p>
     * @return il valore di <code>salvata</code>
     */
    public boolean isSalvata(){
        return salvata;
    }
    /**
     * Imposta il ristorante di riferimento per cui viene inserita una recensione
     * <p>Utilizzato dal chiamante in caso di aggiunta di una recensione, imposta a <code>NULL</code> la
     * <code>recensioneDaModificare</code>, permettendo alla schermata di gestire il caso aggiunta</p>
     * @param ristorante il ristorante di riferimento
     */
    public void impostaRistorante(Ristorante ristorante) {
        this.ristorante = ristorante;
        this.recensioneDaModificare = null;
        this.salvata =false;
        aggiornaModalita();
    }
    /**
     * Imposta la recensione da modificare.
     * <p>Utilizzato dal chiamante in caso di modifica di una recensione</p>
     * @param recensione il nuovo valore della recensione
     */
    public void impostaRecensioneDaModificare(Recensione recensione) {
        this.recensioneDaModificare = recensione;
        if (recensione != null) {
            testoRecensione.setText(recensione.getTesto() == null ? "" : recensione.getTesto());
            impostaStelle(recensione.getStelle());
        }
        aggiornaModalita();
    }

    /**
     * Inizializza la schermata fxml.
     * <p>Nasconde i testi d'errore e aggiorna la grafica delle stelle (utile in caso di modifica)</p>
     */
    @FXML
    private void initialize() {
        erroreStelle.setVisible(false);
        erroreTesto.setVisible(false);
        stelle = List.of(stella1, stella2, stella3, stella4, stella5);
        aggiornaGraficaStelle(0);
    }

    /**
     * Gestisce il click di una delle stelle della recensione
     * <p>In base all'indice della stella cliccata chiama il metodo <code>impostaStelle</code> per memorizzare il valore delle stelle</p>
     * @param event L'evento generato dal click di una dei bottoni stelle (non utilizzato)
     */
    @FXML
    private void gestisciClickStella(ActionEvent event) {
        Button cliccato = (Button) event.getSource();
        int indice = stelle.indexOf(cliccato);
        if (indice >= 0) {
            impostaStelle(indice + 1);
        }
    }

    /**
     * Imposta il valore del voto selezionato.
     * <p>Dopo aver salvato il valore chiama il metodo <code>aggiornaGraficaStelle</code> per colorare graficamente le stelle.
     * In caso il voto fosse minore di 1 rende visibile l'errore legato alla selezione delle stelle</p>
     * @param voto il voto da assegnare a <code>votoSelezionato</code>
     */
    public void impostaStelle(int voto) {
        this.votoSelezionato = voto;
        aggiornaGraficaStelle(voto);
        if (voto >= 1) {
            //resetto l'errore se clicco
            erroreStelle.setVisible(false);
        }
    }

    /**
     * Aggiorna la grafica delle stelle, colorandole in baso al voto selezionato.
     * @param numeroStelle Il numero di stelle da colorare
     */
    private void aggiornaGraficaStelle(int numeroStelle) {
        for (int i = 0; i < stelle.size(); i++) {
            Button s = stelle.get(i);
            boolean accesa = i < numeroStelle;
            s.setText(accesa ? "★" : "☆");
        }
    }

    /**
     * Chiude la finestra.
     */
    @FXML
    public void annulla(){
        chiudiFinestra();
    }

    /**
     * Aggiunge o modifica la recensione se i campi passati sono corretti.
     * <p>La recensione viene aggiunta/modificata solo se il numero di stelle è maggiore o uguale a 1 e la lunghezza del
     * testo è minore uguale di 250. In caso di campi errati o problemi di connessione al server genera un alert a schermo</p>
     * @param event l'evento generato dal click sul bottone <code>btnConferma</code> (non utilizzato)
     */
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

    /**
     * Chiude la finestra
     */
    private void chiudiFinestra() {
        Stage finestraDaChiudere = (Stage) testoRecensione.getScene().getWindow();
        finestraDaChiudere.close();
    }

    /**
     * Metodo di utility per mostrare un errore tramite un alert.
     * @param titolo Il titolo assegnato all'alert
     * @param errore Il messaggio di errore mostrato dall'alert
     */
    private void mostraErrore(String titolo, String errore) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(errore);
        alert.showAndWait();
    }

    /**
     * Gestisce i 2 casi distinti in cui è utilizzabile la schermata: aggiunta e modifica.
     * <p>
     *     Inizializza i testi del titolo e del bottone conferma
     * </p>
     */
    private void aggiornaModalita() {
        boolean inModifica = (recensioneDaModificare != null);
        lblTitolo.setText(inModifica ? "Modifica recensione" : "Inserisci una recensione");
        btnConferma.setText(inModifica ? "Salva modifiche" : "Aggiungi recensione");
    }

}
