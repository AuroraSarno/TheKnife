/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package controller;

import ServerTK.RMI.TheKnifeInterface;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Citta;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Controller della finestra popup per l'inserimento di un nuovo ristorante nell'applicazione <code>TheKnife</code>.
 * @author Aurora Sarno
 */
public class PopupAggiungiRistoranteController {
    /**
     * Campo di testo per l'inserimento del nome del ristorante.
     */
    @FXML private TextField testoNome;
    /**
     * Campo di testo per l'inserimento dell'indirizzo del ristorante.
     */
    @FXML private TextField testoIndirizzo;
    /**
     * Campo di testo per l'inserimento della latitudine del ristorante.
     */
    @FXML private TextField testoLatitudine;
    /**
     * Campo di testo per l'inserimento della longitudine del ristorante.
     */
    @FXML private TextField testoLongitudine;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi al nome del ristorante.
     * <p>Visualizzato se il campo <code>testoNome</code> risulta vuoto o non valido.
     */
    @FXML private Text erroreNome;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi all'indirizzo del ristorante.
     * <p>Visualizzato se il campo <code>testoIndirizzo</code> risulta vuoto o non valido.
     */
    @FXML private Text erroreIndirizzo;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi alla nazione del ristorante.
     * <p>Visualizzato se non viene selezionata una nazione in <code>boxNazione</code>.
     */
    @FXML private Text erroreNazione;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi alla città del ristorante.
     * <p>Visualizzato se non viene selezionata una città in <code>boxCitta</code>.
     */
    @FXML private Text erroreCitta;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi alla latitudine del ristorante.
     * <p>Visualizzato se il campo <code>testoLatitudine</code> risulta vuoto o non valido.
     */
    @FXML private Text erroreLatitudine;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi alla longitudine del ristorante.
     * <p>Visualizzato se il campo <code>testoLongitudine</code> risulta vuoto o non valido.
     */
    @FXML private Text erroreLongitudine;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi al tipo cucina del ristorante.
     * <p>Visualizzato se non viene selezionato un tipo cucina in <code>boxTipoCucina</code>.
     */
    @FXML private Text erroreTipoCucina;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi al prezzo medio del ristorante.
     * <p>Visualizzato se il valore selezionato tramite <code>prezzoMedio</code> non è valido.
     */
    @FXML private Text errorePrezzoMedio;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi alla disponibilità di delivery del ristorante.
     * <p>Visualizzato se non viene selezionata un'opzione tra <code>btnDeliverySi</code> e <code>btnDeliveryNo</code></p>
     */
    @FXML private Text erroreDelivery;
    /**
     * Testo utilizzato per mostrare eventuali errori relativi alla disponibilità di prenotazione del ristorante.
     * <p>Visualizzato se non viene selezionata un'opzione tra <code>btnPrenotazioneSi</code> e <code>btnPrenotazioneNo</code></p>
     */
    @FXML private Text errorePrenotazione;
    /**
     * Testo utilizzato per mostrare eventuali errori generali durante il salvataggio del ristorante.
     * <p>Visualizzato in caso di errori all'inserimento o problemi di connessione al server</p>
     */
    @FXML private Text erroreAggiunta;
    /**
     * Menù a tendina per selezionare la nazione del ristorante.
     */
    @FXML private ComboBox<String> boxNazione;
    /**
     * Menù a tendina per selezionare il tipo cucina del ristorante.
     */
    @FXML private ComboBox<String> boxTipoCucina;
    /**
     * Menù a tendina per selezionare la città del ristorante.
     */
    @FXML private ComboBox<Citta> boxCitta;
    /**
     * Cursore per selezionare il prezzo medio del ristorante.
     */
    @FXML private Slider prezzoMedio;
    /**
     * Pulsante di scelta per indicare che il ristorante offre servizio di delivery.
     */
    @FXML private RadioButton btnDeliverySi;
    /**
     * Pulsante di scelta per indicare che il ristorante non offre servizio di delivery.
     */
    @FXML private RadioButton btnDeliveryNo;
    /**
     * Pulsante di scelta per indicare che il ristorante offre servizio di prenotazione.
     */
    @FXML private RadioButton btnPrenotazioneSi;
    /**
     * Pulsante di scelta per indicare che il ristorante non offre servizio di prenotazione.
     */
    @FXML private RadioButton btnPrenotazioneNo;
    /**
     * Pulsante per confermare e avviare l'aggiunta del ristorante.
     */
    @FXML private Button btnAggiuntaRistorante;
    /**
     * Pulsante per chiudere la finestra popup.
     */
    @FXML private Button btnChiudi;
    /**
     * Testo per indicare graaficamente all'utente quale opzione ha scelto in <code>prezzoMedio</code>.
     */
    @FXML private Label valorePrezzoMedio;
    /**
     * Flag boolean per indicare se l'aggiunta del ristorante è stata completata.
     */
    private boolean ristoranteAggiunto = false;

    /**
     * Inizializza la schermata fxml.
     * <p>
     *     Rende invisibili gli errori, collega <code>valorePrezzoMedio</code> allo slider <code>prezzoMedio</code>, in modo che
     *     mostri il prezzo scelto sullo slider. Carica i valori sulle combobox e rende inaccessibile <code>boxCitta</code> fino
     *     a che non viene selezionata una nazione in <code>boxNazione</code>
     * </p>
     */
    @FXML
    private void initialize(){
        //rendo invisibili i testi d'errore
        erroreNome.setVisible(false);
        erroreIndirizzo.setVisible(false);
        erroreNazione.setVisible(false);
        erroreCitta.setVisible(false);
        erroreLatitudine.setVisible(false);
        erroreLongitudine.setVisible(false);
        erroreTipoCucina.setVisible(false);
        errorePrezzoMedio.setVisible(false);
        erroreDelivery.setVisible(false);
        errorePrenotazione.setVisible(false);
        erroreAggiunta.setVisible(false);

        //collego la label del prezzo medio allo slider
        prezzoMedio.valueProperty().addListener((obs, oldVal, newVal) -> {
                valorePrezzoMedio.setText(newVal.intValue() + "€");
        });

        //carico i valori nelle comboBox (Nazione e cucina)
        TheKnifeInterface theKnife= ConnessioneRMI.getServer();
        try{
            List<String> tipiCucina = theKnife.getTipiCucinaLista();
            if(tipiCucina != null){
                boxTipoCucina.getItems().addAll(tipiCucina);
            }
            List<String> listaNazioni = theKnife.listaNazione();
            if(listaNazioni != null){
                boxNazione.getItems().addAll(listaNazioni);
            }
        }catch (RemoteException e){
            System.err.println("Errore di connessione RMI durante il caricamento delle liste: " + e.getMessage());
        }

        //disabilito l'utilizzo della comboBox citta (sarà disponibile dopo aver scelto una nazione)
        boxCitta.setDisable(true);

        boxNazione.setOnAction(event -> {
            boxCitta.getItems().clear();
            boxCitta.setValue(null);
            boxCitta.setDisable(true);
            String nazioneSelezionata = boxNazione.getValue();
            if(nazioneSelezionata != null){
                //riempio la box citta
                try {
                    List<Citta> listaCitta = theKnife.listaCittaPerNazione(nazioneSelezionata);
                    if(listaCitta != null && !listaCitta.isEmpty()){
                        boxCitta.getItems().addAll(listaCitta);
                        boxCitta.setDisable(false);
                    }
                }catch (RemoteException e){
                    erroreCitta.setText("Errore nel caricamento delle città");
                    erroreCitta.setVisible(true);
                    System.err.println("Errore RMI nel recupero delle città: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Chiude il popup corrente.
     * @param event L'evento generato dal click sul bottone <code>btnChiudi</code>, utilizzato per ottenere il riferimento
     *              della schermata corrente
     */
    public void actionChiudi(ActionEvent event){
        //recuperiamo il bottone cliccato
        Node bottoneX = (Node) event.getSource();
        //recuperiamo la sua finestra
        Stage popup = (Stage) bottoneX.getScene().getWindow();
        //chiudiamo la finestra, torna alla schermata prima del popup
        popup.close();
    }

    /**
     * Aggiunge il ristorante al server se i campi risultano riempiti correttamente.
     * <p>
     *     Il ristorante viene accettato se: tutti i campi sono selezionati o riempiti, inoltre la latitudine deve avere
     *     un valore compreso tra -90 e 90, mentre la longitudine tra -180 e 180
     * </p>
     * @param event L'evento generato dal click sul bottone <code>btnChiudi</code>, utilizzato per ottenere il riferimento
     *      *              della schermata corrente
     */
    public void actionAggiungi(ActionEvent event){
        //rendo invisibili tutti gli errori, se qualcosa era rimasto da un metodo precedente lo spengo
        erroreNome.setVisible(false);
        erroreNazione.setVisible(false);
        erroreCitta.setVisible(false);
        erroreIndirizzo.setVisible(false);
        erroreLatitudine.setVisible(false);
        erroreLongitudine.setVisible(false);
        erroreTipoCucina.setVisible(false);
        errorePrezzoMedio.setVisible(false);
        errorePrenotazione.setVisible(false);
        erroreDelivery.setVisible(false);
        erroreAggiunta.setVisible(false);
        //controllo sui campi, devono essere tutti compilati, quelli non compilati metto errore
        String nome=testoNome.getText();
        String indirizzo=testoIndirizzo.getText();
        String nazione=boxNazione.getValue();
        Citta citta=boxCitta.getValue();
        //per latitudine e longitudine dovrò controllare anche il formato
        double dLatitudine=0.0;
        double dLongitudine=0.0;
        //uso replace per accettare anche i numeri scritti con la virgola
        String latitudine=testoLatitudine.getText().trim().replace(",", ".");
        String longitudine =testoLongitudine.getText().trim().replace(",",".");
        String tipoCucina=boxTipoCucina.getValue();
        int prezzo=(int)prezzoMedio.getValue();
        //controllo uno dei 2 bottono sia selezionato per prenotazioni e delivery
        boolean deliverySelezionata=btnDeliveryNo.isSelected() || btnDeliverySi.isSelected();
        boolean prenotazioneSelezionata=btnPrenotazioneNo.isSelected() || btnPrenotazioneSi.isSelected();
        boolean delivery=false;
        boolean prenotazione=false;
        //faccio i controlli su tutti, se anche uno solo va male non aggiungo il ristorante
        boolean aggiungo=true;
        if(nome.trim().isEmpty()){
            erroreNome.setVisible(true);
            aggiungo=false;
        }
        if(indirizzo.trim().isEmpty()){
            erroreIndirizzo.setVisible(true);
            aggiungo=false;
        }
        if(nazione == null){
            erroreNazione.setVisible(true);
            aggiungo=false;
        }
        if(citta == null){
            erroreCitta.setVisible(true);
            aggiungo=false;
        }
        if(latitudine.isEmpty()){
            erroreLatitudine.setText("Il campo non può essere vuoto");
            erroreLatitudine.setVisible(true);
            aggiungo=false;
        }else{
            try{
                dLatitudine= Double.parseDouble(latitudine);
                if(dLatitudine <-90.0 || dLatitudine>90.0){
                    erroreLatitudine.setText("Formato non valido, immettere un numero compreso tra -90.0 e 90.0");
                    erroreLatitudine.setVisible(true);
                    aggiungo=false;
                }
            }catch(NumberFormatException e){
                erroreLatitudine.setText("Formato non valido, immettere un numero compreso tra -90.0 e 90.0");
                erroreLatitudine.setVisible(true);
                aggiungo=false;
            }
        }
        if(longitudine.isEmpty()){
            erroreLongitudine.setText("Il campo non può essere vuoto");
            erroreLongitudine.setVisible(true);
            aggiungo=false;
        }else{
            try{
                dLongitudine= Double.parseDouble(longitudine);
                if(dLongitudine <-180.0 || dLongitudine>180.0){
                    erroreLongitudine.setText("Formato non valido, immettere un numero compreso tra -180.0 e 180.0");
                    erroreLongitudine.setVisible(true);
                    aggiungo=false;
                }
            }catch(NumberFormatException e){
                erroreLongitudine.setText("Formato non valido, immettere un numero compreso tra -180.0 e 180.0");
                erroreLongitudine.setVisible(true);
                aggiungo=false;
            }
        }
        if(tipoCucina == null){
            erroreTipoCucina.setVisible(true);
            aggiungo=false;
        }
        if(prezzo <= 0){
            errorePrezzoMedio.setVisible(true);
            aggiungo=false;
        }
        if(!deliverySelezionata){
            erroreDelivery.setVisible(true);
            aggiungo=false;
        }else{
            delivery = btnDeliverySi.isSelected();
        }
        if(!prenotazioneSelezionata){
            errorePrenotazione.setVisible(true);
            aggiungo=false;
        }else{
            prenotazione = btnPrenotazioneSi.isSelected();
        }
        //se tutto andato bene aggiungo ristorante
        if(aggiungo){
            Utente ristoratore=Sessione.getInstance().getUtenteLoggato();
            if(ristoratore == null || ristoratore.getRuolo() != Utente.Ruolo.RISTORATORE){
                erroreAggiunta.setText("Sessione non valida, effettua nuovamente il login");
                erroreAggiunta.setVisible(true);
                return;
            }
            Ristorante ristorante=new Ristorante(0, nome,indirizzo,dLatitudine,dLongitudine,prezzo,delivery,prenotazione,tipoCucina,null,ristoratore.getUsername(), citta.getId());
            try {
                TheKnifeInterface theKnife = ConnessioneRMI.getServer();
                boolean inserito = theKnife.aggiungiRistorante(ristorante);
                if (inserito) {
                    this.ristoranteAggiunto = true;
                    //chiudiamo popup se tutto è andato bene
                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    //mostriamo mini-popup di conferma
                    Alert conferma = new Alert(Alert.AlertType.INFORMATION);
                    conferma.setTitle("Operazione completata");
                    conferma.setHeaderText(null);
                    conferma.setContentText("Ristorante " + nome + " aggiunto con successo!");
                    conferma.showAndWait();
                    stage.close();
                } else {
                    erroreAggiunta.setText("Qualcosa è andato storto, riprovare");
                    erroreAggiunta.setVisible(true);
                }
            }catch(RemoteException e){
                erroreAggiunta.setText("Errore di connessione con il server, riprova più tardi");
                erroreAggiunta.setVisible(true);
            }
        }
    }

    /**
     * Restituisce un booleano che identifica se è stato aggiunto un ristorante al server.
     * @return il valore di <code>ristoranteAggiunto</code>
     */
    //metodo per evitare di ricaricare i ristoranti nell'area ristoratore se non abbiamo aggiunto il ristorante
    public boolean isRistoranteAggiunto(){
        return ristoranteAggiunto;
    }


}
