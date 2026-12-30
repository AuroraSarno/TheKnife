package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Citta;
import ServerTK.RMI.TheKnifeInterface;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Optional;

public class ControllerBenvenuto {
    @FXML
    private Button btnLogin;
    @FXML
    private Button btnRegistrazione;
    @FXML
    private Button btnGuest;

    //metodo da riutilizzare per cambio scena in base al percorso
    private void cambiaScena(ActionEvent event, String percorsoFXML) throws IOException{
        Parent root= FXMLLoader.load(getClass().getResource(percorsoFXML));
        Stage currentStage=(Stage)((Node)event.getSource()).getScene().getWindow();
        currentStage.getScene().setRoot(root);
    }

    @FXML
    public void actionLogin(ActionEvent event) throws IOException {
        String percorsoFXML = "/graficaFXML/autenticazione/Login.fxml";
        cambiaScena(event, percorsoFXML);
    }
    @FXML
    public void actionRegistrazione(ActionEvent event) throws IOException {
        String percorsoFXML = "/graficaFXML/autenticazione/Registrazione.fxml";
        cambiaScena(event, percorsoFXML);
    }
    @FXML
    public void actionGuest(ActionEvent event) throws IOException {
        Sessione.getInstance().logout();
        try {
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            List<String> nazioni = theKnife.listaNazione();
            ChoiceDialog<String> dlgNazione = new ChoiceDialog<>(null, nazioni);
            dlgNazione.setTitle("Scegli la nazione");
            dlgNazione.setHeaderText("Seleziona una nazione per vedere i ristoranti vicini a te");
            dlgNazione.initOwner(((Node) event.getSource()).getScene().getWindow());
            Optional<String> nazScelta = dlgNazione.showAndWait();
            if (nazScelta.isEmpty()) {
                return;
            }
            Sessione.getInstance().setNazioneGuest(nazScelta.get());
            List<Citta> cittaList = theKnife.listaCittaPerNazione(nazScelta.get());
            ChoiceDialog<Citta> dlgCitta = new ChoiceDialog<>(null, cittaList);
            dlgCitta.setTitle("Scegli la città");
            dlgCitta.setHeaderText("Seleziona una città");
            dlgCitta.initOwner(((Node) event.getSource()).getScene().getWindow());
            Optional<Citta> cittaScelta = dlgCitta.showAndWait();
            if (cittaScelta.isEmpty()){
                return;
            }
            Sessione.getInstance().setLuogoGuest(cittaScelta.get());
        }catch (RemoteException e){

        }
        String percorsoFXML = "/graficaFXML/ricerca/Utenti.fxml";
        cambiaScena(event, percorsoFXML);

    }
}
