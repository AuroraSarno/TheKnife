package controller;

import ClientTK.Sessione;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;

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
        Scene scene=new Scene(root, currentStage.getWidth(), currentStage.getHeight());
        currentStage.setScene(scene);
        currentStage.show();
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
        //cambiare ricerca con percorso home creato da greta
        //Sessione.getInstance().logout(); -> per essere sicuri che non rimangano utenti loggati
        String percorsoFXML = "/graficaFXML/ricerca/Ricerca.fxml";
        cambiaScena(event, percorsoFXML);
    }
}
