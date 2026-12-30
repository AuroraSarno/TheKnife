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

public class PopupAggiungiRistoranteController {
    @FXML
    private TextField testoNome, testoIndirizzo, testoLatitudine, testoLongitudine;
    @FXML
    private Text erroreNome, erroreIndirizzo, erroreNazione, erroreCitta, erroreLatitudine, erroreLongitudine, erroreTipoCucina, errorePrezzoMedio, erroreDelivery, errorePrenotazione, erroreAggiunta;
    @FXML
    private ComboBox<String> boxNazione, boxTipoCucina;
    @FXML
    private ComboBox<Citta> boxCitta;
    @FXML
    private Slider prezzoMedio;
    @FXML
    private RadioButton btnDeliverySi, btnDeliveryNo, btnPrenotazioneSi, btnPrenotazioneNo;
    @FXML
    private Button btnAggiuntaRistorante, btnChiudi;
    @FXML
    private Label valorePrezzoMedio;
    private boolean ristoranteAggiunto = false;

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

    public void actionChiudi(ActionEvent event){
        //recuperiamo il bottone cliccato
        Node bottoneX = (Node) event.getSource();
        //recuperiamo la sua finestra
        Stage popup = (Stage) bottoneX.getScene().getWindow();
        //chiudiamo la finestra, torna alla schermata prima del popup
        popup.close();
    }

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

    //metodo per evitare di ricaricare i ristoranti nell'area ristoratore se non abbiamo aggiunto il ristorante
    public boolean isRistoranteAggiunto(){
        return ristoranteAggiunto;
    }


}
