package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ClientTK.TheKnifeInterface;
import ServerTK.Modelli.Preferito;
import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Utente;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.control.ButtonType;


import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;


public class RecensioniController {


    @FXML
    private ListView<Recensione> listViewRecensioni;

    @FXML
    private void initialize() {
        listViewRecensioni.setPlaceholder(new Label("Non hai ancora scritto recensioni"));

        listViewRecensioni.setCellFactory(param -> new ListCell<Recensione>() {
            @Override
            protected void updateItem(Recensione recensione, boolean empty) {
                super.updateItem(recensione, empty);
                if (empty || recensione == null) {
                    setGraphic(null);
                } else {
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/Recensioni.fxml"));
                        VBox card = loader.load();
                        CardRecensioneController controller = loader.getController();
                        controller.impostaDatiRecensione(recensione);
                        setGraphic(card);
                    } catch (Exception e) {
                        e.printStackTrace();
                        setGraphic(new Label("Errore nel caricamento della card"));

                    }
                }
            }
        });
    }


    public void setRecensioni() {
        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();

        UtentiController controller = new UtentiController();
        controller.setModalita(utenteLoggato != null);

        try {
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            List<Recensione> recensioni;

            try {
                if (utenteLoggato != null) {
                    //utente loggato recupera le sue recensioni
                    recensioni = theKnife.visualizzaRecensioniperUtente(utenteLoggato);
                } else {
                    // no utente loggato recupera tutte le recensioni
                    recensioni = theKnife.getRecensioni();
                }

                // Verifica se la lista è null o vuota
                if (recensioni == null || recensioni.isEmpty()) {
                    listViewRecensioni.setItems(FXCollections.observableArrayList());
                    return;
                }

                // Itera sulla lista e popola la ListView
                List<Recensione> recensioniVisualizzate = new ArrayList<>();
                for (Recensione rec : recensioni) {
                    if (rec != null) {
                        recensioniVisualizzate.add(rec);
                    }
                }

                listViewRecensioni.setItems(FXCollections.observableArrayList(recensioniVisualizzate));

            } catch (RemoteException e) {
                System.err.println("Errore nella connessione RMI: " + e.getMessage());
                e.printStackTrace();
                listViewRecensioni.setPlaceholder(new Label("Errore di connessione con il server"));
                listViewRecensioni.setItems(FXCollections.observableArrayList());
            }

        } catch (IllegalArgumentException e) {
            System.err.println("Nessuna recensione trovata: " + e.getMessage());
            listViewRecensioni.setItems(FXCollections.observableArrayList());
        } catch (Exception e) {
            System.err.println("Errore nel recupero delle recensioni: " + e.getMessage());
            e.printStackTrace();
            listViewRecensioni.setItems(FXCollections.observableArrayList());
        }
    }


    @FXML
    public void modificaRecensione() {
        try {
            Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();

            Recensione recensione = listViewRecensioni.getSelectionModel().getSelectedItem();
            if (utenteLoggato == null || !utenteLoggato.getUsername().equals(recensione.getUsername())) {
                System.err.println("Non hai i permessi per modificare questa recensione");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/PopupModificaRecensione.fxml"));
            Parent root = loader.load();
            PopupModificaRecensioneController controllerPopUpModifica = loader.getController();
            controllerPopUpModifica.impostaRecensione(recensione);

            Stage popUpModifica = new Stage();
            popUpModifica.setScene(new Scene(root));

            popUpModifica.initModality(Modality.APPLICATION_MODAL);
            popUpModifica.showAndWait();

            if (controllerPopUpModifica.isModificata()) {
                setRecensioni();
            }
        } catch (Exception e) {
            System.err.println("Errore nell'apertura della finestra di modifica: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void eliminaRecensione() {
        try {
            Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();

            Recensione recensione = listViewRecensioni.getSelectionModel().getSelectedItem();
            if (utenteLoggato == null || !utenteLoggato.getUsername().equals(recensione.getUsername())) {
                System.err.println("Non hai i permessi per eliminare questa recensione");
                return;
            }

            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("Elimina Recensione");
            confirmDialog.setHeaderText("Sei sicuro?");
            confirmDialog.setContentText("Vuoi eliminare questa recensione? L'azione non può essere annullata.");

            if (confirmDialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                TheKnifeInterface theKnife = ConnessioneRMI.getServer();
                theKnife.eliminaRecensione(recensione.getId_recensione(), utenteLoggato.getUsername());
                System.out.println("Recensione eliminata con successo");
            }
        } catch (Exception e) {
            System.err.println("Errore nell'eliminazione della recensione: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void chiudi() {
        ((Stage) listViewRecensioni.getScene().getWindow()).close();
    }
}