/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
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

/**
 * Il controller della schermata <code>Login.fxml</code>, gestisce il tentativo di accesso di un utente registrato.
 */
public class ControllerLogin {
    /**
     * Campo di testo mascherato per l'inserimento della password dell'utente.
     * <p>Visibile all'apertura della schermata e legato bidirezionalmente a <code>campoInChiaro</code></p>
     */
    @FXML
    private PasswordField campoSegreto;
    /**
     * Campo di testo per l'inserimento visibile della password dell'utente.
     * <p>Visibile all'apertura della schermata e legato bidirezionalmente a <code>campoSegreto</code></p>
     */
    @FXML
    private TextField campoInChiaro;
    /**
     * Pulsante che attiva o disattiva la visualizzazione della password.
     * <p>Al click viene anche cambiata l'immagine al suo interno <code>iconaOcchio</code></p>
     */
    @FXML
    private ToggleButton btnOcchio;
    /**
     * Immagine interna a <code>btnOcchio</code>.
     */
    @FXML
    private ImageView iconaOcchio;
    /**
     * Bottone per tornare alla schermata precedente (<code>Benvenuto.fxml</code>)
     */
    @FXML
    private Button btnIndietro;
    /**
     * Bottone per eseguire l'accesso al proprio account
     */
    @FXML
    private Button btnLogin;
    /**
     * Campo di testo per inserire lo username dell'utente.
     */
    @FXML
    private TextField campoUsername;
    /**
     * Testo di errore del campo username.
     * <p>Inizialmente non visibile, mostra un'errore in caso lo username o la password non siano corretti</p>
     */
    @FXML
    private Text erroreUsername;
    /**
     * Testo di errore del campo password.
     * <p>Inizialmente non visibile, mostra un'errore in caso lo username o la password non siano corretti</p>
     */
    @FXML
    private Text errorePassword;

    /**
     * Inizializza la schermata fxml.
     * <p>
     *     Lega i valori interni a <code>campoSegreto</code> e <code>campoInChiaro</code>  e setta l'immagine interna a
     *     <code>btnOcchio</code> che permette il cambio tra l'uso del textField e del password field
     * </p>
     */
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

    /**
     * Metodo di utility per permettere di cambiare scena.
     * @param event L'evento generato dal click di uno dei bottoni della schermata, utilizzato per ottenere il riferimento della
     *              schermata corrente
     * @param percorsoFXML Il percorso del file contenente la prossima scena
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
    private void cambiaScena(ActionEvent event, String percorsoFXML) throws IOException{
        Parent root= FXMLLoader.load(getClass().getResource(percorsoFXML));
        Stage currentStage=(Stage)((Node)event.getSource()).getScene().getWindow();
        currentStage.getScene().setRoot(root);
    }

    /**
     * Chiude la schermata per tornare alla schermata <code>Benvenuto.fxml</code>
     * @param event L'evento generato dal click sul bottone <code>btnIndietro</code>, passato al metodo <code>cambiaScena</code>
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
    @FXML
    public void actionIndietro(ActionEvent event) throws IOException {
        String percorsoFXML = "/graficaFXML/autenticazione/Benvenuto.fxml";
        cambiaScena(event,percorsoFXML);
    }

    /**
     * Permette l'accesso all'account se le credenziali passate sono corrette
     * <p>
     *     Se le credenziali sono corrette l'utente viene reinderizzato alla pagina <code>Utenti.fxml</code> nel caso in cui
     *     il ruolo dell'utente sia <code>CLIENTE</code> o alla pagina <code>AreaRistoratore</code> in caso il suo ruolo
     *     sia <code>RISTORATORE</code>
     * </p>
     * @param event L'evento generato dal click sul bottone <code>btnLogin</code>, passato al metodo <code>cambiaScena</code>
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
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
    /**
     * Chiude la schermata per passare alla schermata <code>Registrazione.fxml</code>
     * @param event L'evento generato dal click sul bottone <code>btnRegistrazione</code>, passato al metodo <code>cambiaScena</code>
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
    @FXML
    public void actionLinkRegistrazione(ActionEvent event) throws IOException{
        String percorsoFXML = "/graficaFXML/autenticazione/Registrazione.fxml";
        cambiaScena(event, percorsoFXML);
    }

}
