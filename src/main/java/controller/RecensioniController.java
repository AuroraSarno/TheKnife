package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ClientTK.TheKnifeInterface;
import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Utente;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.geometry.Insets;

import java.awt.*;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;


public class RecensioniController {


    @FXML
    private ListView<Recensione> listViewRecensioni;

    @FXML
    private VBox vboxRecensioni;

    private final List<Recensione> recensioniCorrenti = new ArrayList<>();

    @FXML
    private void initialize() {
        caricaRecensioniDaServer();
    }

    /**
     * Chiede al server la lista delle recensioni
     * e popola la lista locale + UI.
     */
    private void caricaRecensioniDaServer() {
        recensioniCorrenti.clear();

        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();

        try {
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            List<Recensione> recensioni;

            if (utenteLoggato != null) {
                // utente loggato recupera le sue recensioni
                recensioni = theKnife.visualizzaRecensioniperUtente(utenteLoggato);
            } else {
                // no utente loggato recupera tutte le recensioni
                recensioni = theKnife.getRecensioni();
            }

            // Verifica se la lista è null o vuota
            if (recensioni != null) {
                for (Recensione rec : recensioni) {
                    if (rec != null) {
                        recensioniCorrenti.add(rec);
                    }
                }
            }

        } catch (RemoteException e) {
            System.err.println("Errore nella connessione RMI: " + e.getMessage());
            e.printStackTrace();
            mostraMessaggioErrore("Errore di connessione",
                    "Impossibile recuperare le recensioni dal server.\nRiprova più tardi.");
        } catch (Exception e) {
            System.err.println("Errore nel recupero delle recensioni: " + e.getMessage());
            e.printStackTrace();
        }

        aggiornaVista();
    }

    /**
     * Ricostruisce il contenuto della VBox con le card delle recensioni
     * oppure un messaggio se la lista è vuota.
     */
    private void aggiornaVista() {
        vboxRecensioni.getChildren().clear();

        if (recensioniCorrenti.isEmpty()) {
            Label placeholder = new Label("Non hai ancora scritto recensioni");
            placeholder.setPadding(new Insets(10));
            vboxRecensioni.getChildren().add(placeholder);
            return;
        }

        for (Recensione recensione : recensioniCorrenti) {
            vboxRecensioni.getChildren().add(creaCardRecensione(recensione));
        }
    }

    /**
     * Crea una card usando il FXML CardRecensione.fxml
     * per rappresentare una recensione.
     */
    private Parent creaCardRecensione(Recensione recensione) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/graficaFXML/ristoratore/CardRecensione.fxml"));
            Parent card = loader.load();

            CardRecensioneController cardController = loader.getController();
            cardController.impostaDatiRecensione(recensione, this::aggiornaVista);

            return card;
        } catch (IOException e) {
            e.printStackTrace();
            return new Label("Errore nel caricamento della card");
        }
    }

    @FXML
    private void chiudi() {
        ((Stage) vboxRecensioni.getScene().getWindow()).close();
    }

    // UTILITY

    private void mostraMessaggioErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}
