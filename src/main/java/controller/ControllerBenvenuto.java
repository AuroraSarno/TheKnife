/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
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

/**
 * Il controller della schermata <code>Benvenuto.fxml</code>, gestisce il cambio scena dalla pagina iniziale
 */
public class ControllerBenvenuto {
    /**
     * Il bottone di login.
     */
    @FXML
    private Button btnLogin;
    /**
     * Il bottone di registrazione.
     */
    @FXML
    private Button btnRegistrazione;
    /**
     * Il bottone per l'accesso da guest.
     */
    @FXML
    private Button btnGuest;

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
     * Gestisce il click sul bottone <code>btnLogin</code>, cambiando scena su <code>Login.fxml</code>
     * @param event L'evento generato dal click su <code>btnLogin</code>, passato al metodo <code>cambiaScena</code>
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
    @FXML
    public void actionLogin(ActionEvent event) throws IOException {
        String percorsoFXML = "/graficaFXML/autenticazione/Login.fxml";
        cambiaScena(event, percorsoFXML);
    }
    /**
     * Gestisce il click sul bottone <code>btnRegistrazione</code>, cambiando scena su <code>Registrazione.fxml</code>
     * @param event L'evento generato dal click su <code>btnRegistrazione</code>, passato al metodo <code>cambiaScena</code>
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
    @FXML
    public void actionRegistrazione(ActionEvent event) throws IOException {
        String percorsoFXML = "/graficaFXML/autenticazione/Registrazione.fxml";
        cambiaScena(event, percorsoFXML);
    }

    /**
     * Gestisce il click sul bottone <code>btnGuest</code>, cambiando scena su <code>Utenti.fxml</code>
     * <p>
     *     Richiede di inserire una nazione e una città tramite <code>ChoiceDialog</code>
     * </p>
     * @param event L'evento generato dal click su <code>btnGuest</code>, passato al metodo <code>cambiaScena</code>
     * @throws IOException se il file FXML passato non viene trovato o non può essere caricato
     */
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
