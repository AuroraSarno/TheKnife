/**
 * Greta Giorgetti (761628, VA)
 */
package controller;

import ServerTK.RMI.TheKnifeInterface;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Citta;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import eccezioni.ListaVuotaException;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.event.ActionEvent;

public class UtentiController {
    @FXML
    private Label lblMessaggioGriglia;
    // Blocchi che cambiano in base all'utente
    @FXML
    private VBox boxCliente;   // Recensioni / Preferiti / Logout
    @FXML
    private HBox boxGuest;     // Login / Accedi

    // Pulsanti
    @FXML
    private Button btnRecensioni;
    @FXML
    private Button btnPreferiti;
    @FXML
    private Button btnLogout;
    @FXML
    private Button btnLogin;
    @FXML
    private Button btnRegistrazione;

    // Ricerca e filtri
    @FXML
    private ImageView imgSfondo;
    @FXML
    private TextField txtRicerca;
    @FXML
    private TitledPane paneFiltri;
    @FXML
    private ComboBox<String> cmbCucina;
    @FXML
    private ComboBox<String> cmbNazione;
    @FXML
    private TextField txtPrezzoMin;
    @FXML
    private TextField txtPrezzoMax;
    @FXML
    private CheckBox chkDelivery;
    @FXML
    private CheckBox chkPrenotazione;
    @FXML
    private ComboBox<String> cmbStelle;
    @FXML
    private ComboBox<Citta> cmbCitta;
    @FXML
    private TilePane grigliaRistoranti;

    /**
     * Aspetta 300 ms dall'ultima modifica prima di interrogare il database
     */
    private final PauseTransition ritardoRicerca = new PauseTransition(Duration.millis(300));

    // INIZIALIZZAZIONE

    @FXML
    public void initialize() {
        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();
        setModalita(utenteLoggato != null);


        cmbStelle.setItems(FXCollections.observableArrayList("TUTTE", "1.0", "2.0", "3.0", "4.0", "5.0"));
        cmbStelle.getSelectionModel().selectFirst();

        ritardoRicerca.setOnFinished(e -> cerca());

        // ogni modifica ai filtri rilancia la ricerca
        txtRicerca.textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        txtPrezzoMin.textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        txtPrezzoMax.textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        cmbCucina.valueProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        cmbStelle.valueProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        cmbCitta.valueProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        chkDelivery.selectedProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        chkPrenotazione.selectedProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());

        caricaFiltri();
    }


    /**
     * Va chiamato da chi carica la home, subito dopo loader.load() e prima di
     * mostrare la finestra, in base all'esito dell'accesso.
     * true = cliente loggato, false = guest
     */
    public void setModalita(boolean cliente) {
        boxCliente.setVisible(cliente);
        boxCliente.setManaged(cliente);
        boxGuest.setVisible(!cliente);
        boxGuest.setManaged(!cliente);
    }

    // RICERCA (DATABASE)

    private void caricaFiltri() {
        // Recupero dinamicamente lo stub dal registro RMI
        TheKnifeInterface theKnife = ConnessioneRMI.getServer();

        // Tipi di cucina (String)
        inBackground(() -> theKnife.getTipiCucinaLista(), cucine -> {
            cmbCucina.getItems().clear();
            cmbCucina.getItems().add("Tutte");
            if (cucine != null) {
                cmbCucina.getItems().addAll(cucine);
            }
            cmbCucina.getSelectionModel().selectFirst();
        });

        // Il box città parte disabilitato finché non scelgo una nazione
        cmbCitta.setDisable(true);

        // Nazioni per il boxNazione
        inBackground(() -> theKnife.listaNazione(), nazioni -> {
            cmbNazione.getItems().clear();
            if (nazioni != null) {
                cmbNazione.getItems().addAll(nazioni);
            }
            //se guest preseleziono
            String nazioneIniziale = Sessione.getInstance().getNazioneGuest();
            Citta cittaIniziale = Sessione.getInstance().getLuogoGuest();
            if (nazioneIniziale != null && cittaIniziale != null && cmbNazione.getItems().contains(nazioneIniziale)) {
                cmbNazione.setValue(nazioneIniziale);
                caricaCitta(nazioneIniziale, cittaIniziale);
            }
            cmbNazione.setOnAction(event -> caricaCitta(cmbNazione.getValue(), null));
        });

    }

    private void caricaCitta(String nazioneSelezionata, Citta cittaDaSelezionare) {
        cmbCitta.getItems().clear();
        cmbCitta.setValue(null);
        cmbCitta.setDisable(true);

        if (nazioneSelezionata == null) {
            ritardoRicerca.playFromStart();
            return;
        }

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        inBackground(() -> theKnife.listaCittaPerNazione(nazioneSelezionata), listaCitta -> {
            if (!nazioneSelezionata.equals(cmbNazione.getValue())) return;

            if (listaCitta != null && !listaCitta.isEmpty()) {
                cmbCitta.getItems().addAll(listaCitta);
                cmbCitta.setDisable(false);

                if (cittaDaSelezionare != null) {
                    for (Citta c : listaCitta) {
                        if (c.getId() == cittaDaSelezionare.getId()) {
                            cmbCitta.setValue(c);
                            break;
                        }
                    }
                }
            }
        });
    }

    private void cerca() {
        Citta citta = cmbCitta.getValue();

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();

        if (citta == null) {
            grigliaRistoranti.getChildren().clear();
            lblMessaggioGriglia.setVisible(true);
            lblMessaggioGriglia.setManaged(true);
            return;
        }
        lblMessaggioGriglia.setVisible(false);
        lblMessaggioGriglia.setManaged(false);

        // nome ristorante
        String testoGrezzo = txtRicerca.getText();
        final String testoFiltro =
                (testoGrezzo == null || testoGrezzo.isBlank()) ? null : testoGrezzo;

        // tipo di cucina
        final String cucinaFiltro = filtroCombo(cmbCucina.getValue());

        // prezzi
        final Double min = leggiPrezzo(txtPrezzoMin);
        final Double max = leggiPrezzo(txtPrezzoMax);

        // delivery/prenotazione (null = nessun filtro)
        final Boolean delivery = chkDelivery.isSelected() ? true : null;
        final Boolean prenotazione = chkPrenotazione.isSelected() ? true : null;

        // stelle
        String stelleTxt = filtroCombo(cmbStelle.getValue());
        final Double stelleFiltro;
        if (stelleTxt != null) {
            Double tmp;
            try {
                tmp = Double.valueOf(stelleTxt);
            } catch (NumberFormatException e) {
                tmp = null;
            }
            stelleFiltro = tmp;
        } else {
            stelleFiltro = null;
        }

        // città
        final Integer idCittaFiltro = (citta != null) ? citta.getId() : null;

        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();
        final List<Integer> idPreferiti = new ArrayList<>();
        inBackground(() -> {
            if (utenteLoggato != null && utenteLoggato.getRuolo() == Utente.Ruolo.CLIENTE) {
                try {
                    List<Ristorante> preferiti = theKnife.visualizzaPreferiti(utenteLoggato);
                    if (preferiti != null) {
                        for (Ristorante p : preferiti) {
                            idPreferiti.add(p.getId_ristorante());
                        }
                    }
                } catch (ListaVuotaException e) {
                    //ignoriamo in caso non ci siano risultati
                }
            }
            return theKnife.cercaRistoranti(
                    testoFiltro,
                    cucinaFiltro,
                    min,
                    max,
                    delivery,
                    prenotazione,
                    stelleFiltro,
                    idCittaFiltro
            );

        }, risultato -> {
            stampaGrigliaRistoranti(risultato != null ? risultato : List.of(), idPreferiti);
        });
    }

    private String filtroCombo(String valore) {
        return (valore == null || valore.equals("Tutte")) ? null : valore;
    }

    /**
     * Numero valido oppure null (campo vuoto o non numerico = nessun filtro).
     */
    private Double leggiPrezzo(TextField campo) {
        String t = campo.getText();
        if (t == null || t.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(t.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void stampaGrigliaRistoranti(List<Ristorante> ristoranti, List<Integer> idPreferiti) {
        grigliaRistoranti.getChildren().clear();
        for (Ristorante r : ristoranti) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/CardRistorante.fxml"));
                VBox card = loader.load();
                CardRistoranteController controllerCard = loader.getController();
                controllerCard.impostaDatiRistorante(r, idPreferiti.contains(r.getId_ristorante()), null);
                grigliaRistoranti.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    //GUEST: LOGIN / ACCEDI
    @FXML
    private void onLogin(ActionEvent event) throws IOException {
        cambiaSchermata("/graficaFXML/autenticazione/Login.fxml");
    }

    @FXML
    private void onRegistrazione(ActionEvent event) throws IOException {
        cambiaSchermata("/graficaFXML/autenticazione/Registrazione.fxml");
    }

    // CLIENTE: POPUP
    @FXML
    private void onRecensioni(ActionEvent event) throws IOException {
        apriPopup("/graficaFXML/popup/Recensioni.fxml", "Le tue recensioni");
    }

    @FXML
    private void onPreferiti(ActionEvent event) throws IOException {
        apriPopup("/graficaFXML/popup/Preferiti.fxml", "I tuoi preferiti");
    }

    @FXML
    private void onLogout(ActionEvent event) throws IOException {
        Sessione.getInstance().logout();
        cambiaSchermata("/graficaFXML/autenticazione/Benvenuto.fxml");
    }

    private void resetFiltri() {
        cmbCucina.getSelectionModel().selectFirst();
        cmbNazione.getSelectionModel().clearSelection();
        cmbCitta.getItems().clear();
        cmbCitta.setDisable(true);
        txtPrezzoMin.clear();
        txtPrezzoMax.clear();
        chkDelivery.setSelected(false);
        chkPrenotazione.setSelected(false);
        cmbStelle.getSelectionModel().selectFirst();
        txtRicerca.clear();

        Citta cittaIniziale = Sessione.getInstance().getLuogoGuest();
        if (cittaIniziale != null) {
            caricaCitta(Sessione.getInstance().getNazioneGuest(), cittaIniziale);
        }

        cerca();

    }

    @FXML
    private void onResetFiltri(){
    resetFiltri();
}

    // UTILITY


    /** Sostituisce il contenuto della finestra con un'altra schermata. */
    private void cambiaSchermata(String fxml) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxml));
        Stage stage = (Stage) btnLogin.getScene().getWindow();
        stage.getScene().setRoot(root);
    }

    /** Apre un popup modale (blocca la home finché non lo chiudi). */
    private void apriPopup(String fxml, String titolo) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        Parent root = loader.load();

        Stage popup = new Stage();
        popup.setTitle(titolo);
        popup.setScene(new Scene(root));
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initOwner(boxCliente.getScene().getWindow());
        popup.showAndWait();
    }

    /** Esegue una operazione lenta (server) fuori dal thread grafico. */
    private <T> void inBackground(Callable<T> lavoro, Consumer<T> alTermine) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return lavoro.call();
            }
        };
        task.setOnSucceeded(e -> alTermine.accept(task.getValue()));
        task.setOnFailed(e -> mostraErrore("Errore di accesso al server", task.getException()));
        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private void mostraErrore(String messaggio, Throwable causa) {
        causa.printStackTrace();
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR,
                messaggio + ":\n" + causa.getMessage()).showAndWait());
    }
}