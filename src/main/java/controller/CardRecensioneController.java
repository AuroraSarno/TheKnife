package controller;

import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Utente;
import ClientTK.Sessione;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class CardRecensioneController {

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

    private Recensione recensione;
    private Runnable onRispostaSalvata;

    public void impostaDatiRecensione(Recensione r, Runnable run) {
        this.recensione = r;
        this.onRispostaSalvata = run;
        lblNomeCliente.setText(r.getUsername());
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

        Utente u = Sessione.getInstance().getUtenteLoggato();
        if(u != null && u.getRuolo() == Utente.Ruolo.RISTORATORE){
            btnRispondi.setVisible(true);
            btnRispondi.setManaged(true);
            btnRispondi.setDisable(false);
            btnRispondi.setText(haRisposta ? "Modifica Risposta" : "Rispondi");
        } else{
            btnRispondi.setVisible(false);
            btnRispondi.setManaged(false);
            btnRispondi.setDisable(true);
        }

    }

    @FXML
    public void apriPopUpRispostaRecensione(){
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

            if(controllerPopUpRispRecensione.isRispostaSalvata() && onRispostaSalvata != null){
                onRispostaSalvata.run();
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
