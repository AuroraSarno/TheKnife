package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ClientTK.TheKnifeInterface;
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
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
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
            cardController.impostaDatiRistorante(ristorante);

            return card;
        } catch (IOException e) {
            e.printStackTrace();
            return new Label("Errore nel caricamento della card");
        }
    }

    // OPERAZIONI SUI PREFERITI

    /**
     * Elimina il ristorante dai preferiti sul server e, se va bene,
     * lo rimuove anche dalla lista locale e aggiorna la UI.
     */
    private void eliminaPreferito(Ristorante ristorante) {
        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();
        if (utenteLoggato == null) {
            mostraMessaggioErrore("Sessione non valida",
                    "Non risulti loggato. Non è possibile modificare i preferiti.");
            return;
        }

        try {
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            theKnife.cancellaPreferiti(utenteLoggato, ristorante);

            // rimuovo dalla lista locale
            for (int i = 0; i < preferitiCorrenti.size(); i++) {
                Ristorante corrente = preferitiCorrenti.get(i);
                if (corrente.getId_ristorante() == ristorante.getId_ristorante()) {
                    preferitiCorrenti.remove(i);
                    break;
                }
            }

            aggiornaVista();

        } catch (ListaVuotaException e) {
            // anche se il ristorante non è nei preferiti aggiorno la lista per sicurezza
            System.out.println("Ristorante non presente tra i preferiti: " + e.getMessage());
            for (int i = 0; i < preferitiCorrenti.size(); i++) {
                Ristorante corrente = preferitiCorrenti.get(i);
                if (corrente.getId_ristorante() == ristorante.getId_ristorante()) {
                    preferitiCorrenti.remove(i);
                    break;
                }
            }
            aggiornaVista();

        } catch (RemoteException e) {
            e.printStackTrace();
            mostraMessaggioErrore("Errore di connessione",
                    "Non è stato possibile rimuovere il preferito dal server.\nRiprova più tardi.");
        }
    }

    // NAVIGAZIONE

    /**
     * Apre la schermata di dettaglio ristorante nella finestra principale
     * e chiude il popup dei preferiti.
     */
    private void apriDettaglioRistorante(Ristorante ristorante) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/DettaglioRistorante.fxml"));
        Parent root = loader.load();

        DettaglioRistoranteController controllerDettaglio = loader.getController();
        controllerDettaglio.impostaDati(ristorante);

        // Stage del popup dei preferiti
        Stage popupStage = (Stage) vboxPreferiti.getScene().getWindow();

        // Finestra principale (owner del popup)
        Stage mainStage = (Stage) popupStage.getOwner();

        // Imposto il dettaglio nella finestra principale
        mainStage.getScene().setRoot(root);
        mainStage.setTitle("Dettagli Ristorante");

        // Chiudo il popup dei preferiti
        popupStage.close();
    }

    @FXML
    private void chiudi() {
        ((Stage) vboxPreferiti.getScene().getWindow()).close();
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