package controller;

import ClientTK.Sessione;
import ClientTK.ConnessioneRMI;
import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Utente;
import ServerTK.RMI.TheKnifeInterface;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.rmi.RemoteException;
import java.util.Optional;

public class CardRecensioneController {

    @FXML
    private Label lblNomeRistorante;
    @FXML
    private Label lblNomeCliente;
    @FXML
    private Label lblTestoRecensione;
    @FXML
    private Label lblVoto;
    @FXML
    private Button btnRispondi;
    @FXML
    private VBox boxRisposta;
    @FXML
    private Label lblTestoRisposta;
    @FXML
    private Button btnElimina;
    @FXML
    private Button btnModifica;
    @FXML
    private HBox boxAzioni;

    private Recensione recensione;
    private Runnable onRecensioniCambiate;


    public void setNomeRistorante(String nomeRistorante){

        if(nomeRistorante != null && !nomeRistorante.trim().isEmpty()){
            lblNomeRistorante.setText(nomeRistorante.trim());
        }else{
            lblNomeRistorante.setText("Nome non disponibile");
        }
        lblNomeRistorante.setVisible(true);
        lblNomeRistorante.setManaged(true);
    }

    public void impostaDatiRecensione(Recensione r, Runnable run) {
        this.recensione = r;
        this.onRecensioniCambiate = run;
        Utente u = Sessione.getInstance().getUtenteLoggato();

        if(u == null || r.getUsername() == null || r.getUsername().trim().isEmpty()){
            lblNomeCliente.setText("Utente anonimo");
        }else{
            lblNomeCliente.setText(r.getUsername());
        }

        lblTestoRecensione.setText(r.getTesto());
        lblVoto.setText("⭐ " + r.getStelle());

        boolean haRisposta = r.getRispostaRecensione() != null && !r.getRispostaRecensione().trim().isEmpty();
        if(haRisposta) {
            lblTestoRisposta.setText(r.getRispostaRecensione());
            boxRisposta.setVisible(true);
            boxRisposta.setManaged(true);
        }else {
            lblTestoRisposta.setText("");
            boxRisposta.setVisible(false);
            boxRisposta.setManaged(false);
        }

        boolean isRistoratore = u != null && u.getRuolo() == Utente.Ruolo.RISTORATORE;
        boolean isAutore = u != null && u.getRuolo() == Utente.Ruolo.CLIENTE && u.getUsername() != null && u.getUsername().equals(r.getUsername());
        if(!isRistoratore && isAutore){
            setBottoni(btnElimina, true);
            setBottoni(btnModifica, true);
            setBottoni(btnRispondi, false);
            boxAzioni.setVisible(true);
            boxAzioni.setManaged(true);
        } else if(isRistoratore && !isAutore) {
                setBottoni(btnElimina, false);
                setBottoni(btnModifica, false);
                setBottoni(btnRispondi, true);
                btnRispondi.setText(haRisposta ? "Modifica Risposta" : "Rispondi");
                boxAzioni.setVisible(true);
                boxAzioni.setManaged(true);
            }else{
                setBottoni(btnElimina, false);
                setBottoni(btnModifica, false);
                setBottoni(btnRispondi, false);
                boxAzioni.setVisible(false);
                boxAzioni.setManaged(false);
            }
    }

    private void setBottoni(Button btn, boolean b ){
        btn.setVisible(b);
        btn.setManaged(b);
        btn.setDisable(!b);
    }

    @FXML
    public void apriPopUpRispostaRecensione(){

        Utente u = Sessione.getInstance().getUtenteLoggato();
        if(recensione == null || u == null || u.getUsername() == null || u.getRuolo() != Utente.Ruolo.RISTORATORE){
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/PopupRispostaRecensione.fxml"));
            Parent root = loader.load();

            PopupRispostaRecensioneController controllerPopUpRispRecensione = loader.getController();
            controllerPopUpRispRecensione.impostaRecensione(recensione);

            Stage popUpRispRecensione = new Stage();
            popUpRispRecensione.setScene(new Scene(root));
            popUpRispRecensione.initOwner(btnRispondi.getScene().getWindow());
            popUpRispRecensione.initModality(Modality.APPLICATION_MODAL);
            popUpRispRecensione.showAndWait();

            if(controllerPopUpRispRecensione.isRispostaSalvata() && onRecensioniCambiate != null){
                onRecensioniCambiate.run();
            }
        }catch(Exception e){
            e.printStackTrace();
            mostraErrore("Errore", "Errore apertura Popup Risposta Recensione");
        }

    }

    @FXML
    public void apriPopUpModificaRecensione(){
        Utente u = Sessione.getInstance().getUtenteLoggato();
        if(recensione == null || u == null || u.getUsername() == null || !u.getUsername().equals(recensione.getUsername())){
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/popup/AggiungiRecensione.fxml"));
            Parent root = loader.load();

            AggiuntaRecensioneController aggiuntaRecensioneController = loader.getController();
            aggiuntaRecensioneController.impostaRecensioneDaModificare(recensione);

            Stage aggRecensione = new Stage();
            aggRecensione.setScene(new Scene(root));
            aggRecensione.initOwner(btnModifica.getScene().getWindow());
            aggRecensione.initModality(Modality.APPLICATION_MODAL);
            aggRecensione.showAndWait();

            if(aggiuntaRecensioneController.isSalvata() && onRecensioniCambiate != null){
                onRecensioniCambiate.run();
            }
        }catch(Exception e){
            e.printStackTrace();
            mostraErrore("Errore", "Errore apertura Popup Modifica Recensione");
        }
    }

    @FXML
    public void eliminaRecensione(){
        Utente u = Sessione.getInstance().getUtenteLoggato();
        if(recensione == null || u == null || u.getUsername() == null || !u.getUsername().equals(recensione.getUsername())){
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.initOwner(lblNomeCliente.getScene().getWindow());
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare questa recensione?");
        Optional<ButtonType> scelta = conferma.showAndWait();

        boolean eliminata = false;
        if(scelta.isPresent() && scelta.get() == ButtonType.OK){
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();

            try{
                theKnife.eliminaRecensione(recensione, u);
                eliminata = true;
            }catch(RemoteException e){
                e.printStackTrace();
                mostraErrore("Errore","Errore connessione server");
            }catch (IllegalArgumentException e){
                e.printStackTrace();
                mostraErrore("Errore","Operazione rifiutata dal server: " + e.getMessage());
            }
        }

        if(eliminata && onRecensioniCambiate != null){
            onRecensioniCambiate.run();
        }

    }

    //in caso di problemi con gestione recensione lo mostro
    private void mostraErrore(String titolo, String errore) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(lblNomeCliente.getScene().getWindow());
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(errore);
        alert.showAndWait();
    }
}
