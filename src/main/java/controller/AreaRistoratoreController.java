package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import ServerTK.RMI.TheKnifeInterface;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.stage.Window;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class AreaRistoratoreController {

    @FXML
    private TilePane grigliaRistoranti;

    @FXML
    private TextField ricerca;

    private List<Ristorante> ristorantiProprietario = new ArrayList<>();


    @FXML
    public void initialize(){

        caricaRistoranti();

        ricerca.textProperty().addListener((observable,testoVecchio, testoNuovo) -> filtraTesto(testoNuovo));
    }

    public void filtraTesto(String testoRicerca){
        String filtroTxtNuovo = (testoRicerca == null) ? "" : testoRicerca.trim().toLowerCase();
        List<Ristorante> filtrati = new ArrayList<>();

        for(Ristorante r : ristorantiProprietario){
            if(r.getNome() != null && r.getNome().toLowerCase().contains(filtroTxtNuovo)){
                filtrati.add(r);
            }
        }
        stampaGrigliaRistoranti(filtrati);
    }

    public void caricaRistoranti(){
        Utente utente = Sessione.getInstance().getUtenteLoggato();
        if(utente == null){return;}

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        List<Ristorante> listaRistoranti = new ArrayList<>();
        try{
            listaRistoranti = theKnife.getRistoranteDi(utente.getUsername());
        } catch (RemoteException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Errore");
            alert.setHeaderText(null);
            alert.setContentText("Errore connessione server");
            alert.showAndWait();
        }

        if(listaRistoranti != null) {
            this.ristorantiProprietario = listaRistoranti;
        }else{
            this.ristorantiProprietario = new ArrayList<>(); //per lista vuota
        }
        filtraTesto(ricerca.getText());
    }



    // Metodo che prende in input una lista di ristoranti e li disegna
    public void stampaGrigliaRistoranti(List<Ristorante> listaDaStampare) {

        //Pulise griglia
        grigliaRistoranti.getChildren().clear();

        for(Ristorante r: listaDaStampare){

            try{
                //Punto schermata dove stampare le card
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/CardRistorante.fxml"));

                VBox cardRistorante = loader.load();

                //Prendo controller della card
                CardRistoranteController cardRistoranteController = loader.getController();
                cardRistoranteController.impostaDatiRistorante(r);//Passo ristorante corrente
                grigliaRistoranti.getChildren().add(cardRistorante);//Metto card nel TilePane

            }catch(Exception e){
                e.printStackTrace();
            }
        }


    }

    @FXML
    public void tastoLogout(){

        Utente utentePrecedente = Sessione.getInstance().getUtenteLoggato();
        try {
            //Slog utente
            Sessione.getInstance().setUtenteLoggato(null);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/autenticazione/Benvenuto.fxml"));
            // CARICO la grafica (questo crea la tua VBox, Label, ecc.)
            Parent root = loader.load();

            // Recupero Finestra fisica (Lo Stage)
            Stage stageAttuale = (Stage) grigliaRistoranti.getScene().getWindow();
            stageAttuale.getScene().setRoot(root);
            stageAttuale.setTitle("The Knife");

        }catch(Exception e){
            Sessione.getInstance().setUtenteLoggato(utentePrecedente);
            e.printStackTrace();
        }


    }

    @FXML
    public void btnAggRistorante(){

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/PopupAggiungiRistorante.fxml"));
            Parent root = loader.load();

            Window finestraMadre = grigliaRistoranti.getScene().getWindow();
            Stage popupAggRist = new Stage();

            popupAggRist.initOwner(finestraMadre);
            popupAggRist.setScene(new Scene(root));
            popupAggRist.initModality(Modality.APPLICATION_MODAL);
            popupAggRist.showAndWait();
            //carica solo se ha aggiunto il ristorante
            PopupAggiungiRistoranteController controller = loader.getController();
            if(controller.isRistoranteAggiunto()) {
                caricaRistoranti();
            }

        }catch(Exception e){
            e.printStackTrace();
        }
    }

}
