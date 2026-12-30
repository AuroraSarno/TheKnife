package controller;

import ServerTK.RMI.TheKnifeInterface;
import ClientTK.ConnessioneRMI;
import ServerTK.Modelli.Recensione;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.control.TextArea;

import java.rmi.RemoteException;

public class PopupRispostaRecensioneController {

    @FXML
    private TextArea testoRispostaRecensione;
    @FXML
    private Label lblErrore;

    private boolean rispostaSalvata = false;
    private Recensione recensioneDaModificare;

    public boolean isRispostaSalvata(){
        return this.rispostaSalvata;
    }

    public void mostraErrore(String err){
        lblErrore.setText(err);
        lblErrore.setVisible(true);
        lblErrore.setManaged(true);
    }

    public void impostaRecensione(Recensione r){
        recensioneDaModificare = r;
        lblErrore.setVisible(false);
        lblErrore.setManaged(false);
        rispostaSalvata = false;
        //controlla anche r non null
        if(r.getRispostaRecensione() != null){
            testoRispostaRecensione.setText(r.getRispostaRecensione());
        }else{
            testoRispostaRecensione.setText("");
        }
    }

    @FXML
    public void annullaModifica(){
    Stage finestraDaChiudere = (Stage) testoRispostaRecensione.getScene().getWindow();
    finestraDaChiudere.close();
    }

    @FXML
    public void inviaRisposta(){
        //setta la label errore non visibile
        if(recensioneDaModificare == null){
            mostraErrore("Recensione non trovata");
            return;
        }
        String nuovoTesto = (testoRispostaRecensione.getText() == null) ? "" : testoRispostaRecensione.getText().trim();
        if(nuovoTesto.isEmpty()){
            mostraErrore("Campo non può essere vuoto");
            return;
        }
        //aggiungi controllo sulla lunghezza del testo (deve essere <= 250, sennò mostra errore che è troppo lungo)

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();

        try {
            theKnife.rispondiRecensione(recensioneDaModificare, nuovoTesto);
            rispostaSalvata = true;
            Stage finestraDaChiudere = (Stage) testoRispostaRecensione.getScene().getWindow();
            finestraDaChiudere.close();
        } catch (RemoteException e) {
            mostraErrore("Errore connessione server RMI");
        }catch(IllegalArgumentException e){
            mostraErrore("Dati non validi: " + e.getMessage());
        }

    }
}
