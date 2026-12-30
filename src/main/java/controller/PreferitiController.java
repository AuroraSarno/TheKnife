package controller;

import ServerTK.RMI.TheKnifeInterface;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import eccezioni.ListaVuotaException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class PreferitiController {

    @FXML
    private VBox vboxPreferiti;

    @FXML
    private Button btnChiudiPreferiti;

    /**
     * Lista locale dei preferiti correnti
     */
    private final List<Ristorante> preferitiCorrenti = new ArrayList<>();

    // INIIALIZZAZIONE

    @FXML
    private void initialize() {
        caricaPreferitiDaServer();
    }

    /**
     * Chiede al server la lista dei preferiti dell'utente loggato
     * e popola la lista locale + UI.
     */
    private void caricaPreferitiDaServer() {
        preferitiCorrenti.clear();

        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();
        if (utenteLoggato == null) {
            // nessun utente loggato -> lista vuota
            aggiornaVista();
            return;
        }

        try {
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            List<Ristorante> preferitiServer = theKnife.visualizzaPreferiti(utenteLoggato);

            if (preferitiServer != null) {
                preferitiCorrenti.addAll(preferitiServer);
            }

        } catch (ListaVuotaException e) {
            //mostra su grafica l'alert che lo faccia capire all'utente, l'utente non vede le stampe
            // Nessun preferito per questo utente
            System.out.println("Nessun preferito per l'utente " + utenteLoggato.getUsername()
                    + ": " + e.getMessage());
        } catch (RemoteException e) {
            // Errore di rete
            e.printStackTrace();
            mostraMessaggioErrore("Errore di connessione",
                    "Impossibile recuperare i preferiti dal server.\nRiprova più tardi.");
        }

        aggiornaVista();
    }

    // AGGIORNAMENTO UI

    /**
     * Ricostruisce il contenuto della VBox con le card dei preferiti
     * oppure un messaggio se la lista è vuota.
     */
    private void aggiornaVista() {
        vboxPreferiti.getChildren().clear();

        if (preferitiCorrenti.isEmpty()) {
            Label placeholder = new Label("Non hai ancora ristoranti preferiti");
            placeholder.setPadding(new Insets(10));
            vboxPreferiti.getChildren().add(placeholder);
            return;
        }

        for (Ristorante ristorante : preferitiCorrenti) {
            vboxPreferiti.getChildren().add(creaCardRistorante(ristorante));
        }
    }

    /**
     * Crea una card usando il FXML CardRistorante.fxml
     * per rappresentare un ristorante preferito.
     */
    private Parent creaCardRistorante(Ristorante ristorante) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/graficaFXML/ristoratore/CardRistorante.fxml"));
            Parent card = loader.load();

            CardRistoranteController cardController = loader.getController();
            cardController.impostaDatiRistorante(ristorante, true, () -> rimuoviDaVistaLocale(ristorante));

            return card;
        } catch (IOException e) {
            e.printStackTrace();
            return new Label("Errore nel caricamento della card");
        }
    }

    @FXML
    private void chiudi() {
        ((Stage) vboxPreferiti.getScene().getWindow()).close();
    }

    //metodo per aggiornare UI
    private void rimuoviDaVistaLocale(Ristorante ristorante){
        preferitiCorrenti.removeIf(r -> r.getId_ristorante() == ristorante.getId_ristorante());
        aggiornaVista();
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