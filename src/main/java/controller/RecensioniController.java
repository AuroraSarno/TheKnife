package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ClientTK.TheKnifeInterface;
import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Utente;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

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
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox box = new VBox(3);
                    box.setPadding(new Insets(5));

                    Label ristoranteLabel = new Label("Ristorante ID: " + recensione.getIdRistorante());
                    ristoranteLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    Label stelleLabel = new Label("Stelle: " + recensione.getStelle());

                    // Il testo va a capo e non supera la larghezza della lista (il pop-up è stretto)
                    Label testoLabel = new Label(recensione.getTesto());
                    testoLabel.setWrapText(true);
                    testoLabel.maxWidthProperty().bind(listViewRecensioni.widthProperty().subtract(45));

                    // Aggiunge la risposta se presente
                    if (recensione.getRispostaRecensione() != null && !recensione.getRispostaRecensione().isEmpty()) {
                        Label rispostaLabel = new Label("Risposta: " + recensione.getRispostaRecensione());
                        rispostaLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #666666;");
                        rispostaLabel.setWrapText(true);
                        rispostaLabel.maxWidthProperty().bind(listViewRecensioni.widthProperty().subtract(45));
                        box.getChildren().addAll(ristoranteLabel, stelleLabel, testoLabel, rispostaLabel);
                    } else {
                        box.getChildren().addAll(ristoranteLabel, stelleLabel, testoLabel);
                    }

                    setGraphic(box);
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
    private void chiudi() {
        ((Stage) listViewRecensioni.getScene().getWindow()).close();
    }
}