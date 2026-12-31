package controller;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Utente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import ServerTK.RMI.TheKnifeInterface;

import java.io.IOException;

public class ControllerLogin {
    @FXML
    private PasswordField campoSegreto;
    @FXML
    private TextField campoInChiaro;
    @FXML
    private ToggleButton btnOcchio;
    @FXML
    private ImageView iconaOcchio;
    @FXML
    private Button btnIndietro;
    @FXML
    private Button btnLogin;
    @FXML
    private TextField campoUsername;
    @FXML
    private Text erroreUsername;
    @FXML
    private Text errorePassword;

    @FXML
    public void initialize(){
        //rendo invisibili i testi di errore
        erroreUsername.setVisible(false);
        errorePassword.setVisible(false);
        //i campi testo avranno sempre stesso valore
        campoInChiaro.textProperty().bindBidirectional(campoSegreto.textProperty());
        //apertura app mostro il testo segreto
        campoInChiaro.setVisible(false);
        campoSegreto.setVisible(true);

        //immagini che si scambieranno tra loro
        Image occhioAperto = new Image(getClass().getResourceAsStream("/immagini/occhioAperto.png"));
        Image occhioChiuso = new Image(getClass().getResourceAsStream("/immagini/occhioChiuso.png"));
        iconaOcchio.setImage(occhioAperto);
        btnOcchio.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btnOcchio.setOnAction((event) -> {
            if(btnOcchio.isSelected()){
                campoInChiaro.setVisible(true);
                campoSegreto.setVisible(false);
                iconaOcchio.setImage(occhioChiuso);
            }else{
                campoInChiaro.setVisible(false);
                campoSegreto.setVisible(true);
                iconaOcchio.setImage(occhioAperto);
            }
        });
    }
    private void cambiaScena(ActionEvent event, String percorsoFXML) throws IOException{
        Parent root= FXMLLoader.load(getClass().getResource(percorsoFXML));
        Stage currentStage=(Stage)((Node)event.getSource()).getScene().getWindow();
        currentStage.getScene().setRoot(root);
    }

    @FXML
    public void actionIndietro(ActionEvent event) throws IOException {
        String percorsoFXML = "/graficaFXML/autenticazione/Benvenuto.fxml";
        cambiaScena(event,percorsoFXML);
    }
    @FXML
    public void actionLogin(ActionEvent event) throws IOException {
        erroreUsername.setVisible(false);
        errorePassword.setVisible(false);
        String username = campoUsername.getText();
        String password = campoInChiaro.getText();
        if(username.isEmpty() || password.isEmpty()){
            if(username.isEmpty()){
                erroreUsername.setText("Inserire username");
                erroreUsername.setVisible(true);
            }
            if(password.isEmpty()){
                errorePassword.setText("Inserire password");
                errorePassword.setVisible(true);
            }
            return;
        }
        try{
            TheKnifeInterface theKnife=ConnessioneRMI.getServer();
            Utente loggato= theKnife.login(username,password);
            if(loggato==null){
                errorePassword.setText("Username o password errati, riprovare");
                erroreUsername.setText("Username o password errati, riprovare");
                erroreUsername.setVisible(true);
                errorePassword.setVisible(true);
                return;
            }
            Sessione.getInstance().setUtenteLoggato(loggato);
            String percorsoFXML = (loggato.getRuolo() == Utente.Ruolo.CLIENTE)? "/graficaFXML/ricerca/Utenti.fxml":"/graficaFXML/ristoratore/AreaRistoratore.fxml";
            cambiaScena(event, percorsoFXML);
        }catch (Exception e){
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(stage);
            alert.setTitle("Errore di connessione");
            alert.setHeaderText("Impossibile effettuare il login");
            alert.setContentText("Controlla che il server sia attivo.");
            alert.showAndWait();
            e.printStackTrace();
        }
    }
    @FXML
    public void actionLinkRegistrazione(ActionEvent event) throws IOException{
        String percorsoFXML = "/graficaFXML/autenticazione/Registrazione.fxml";
        cambiaScena(event, percorsoFXML);
    }

}
