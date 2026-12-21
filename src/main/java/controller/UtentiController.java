package controller;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ClientTK.TheKnifeInterface;
import ServerTK.Modelli.Citta;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.event.ActionEvent;

public class UtentiController {

    // Blocchi che cambiano in base all'utente
    @FXML private VBox boxCliente;   // Recensioni / Preferiti / Dati
    @FXML private HBox boxGuest;     // Login / Accedi

    // Pulsanti
    @FXML private Button btnRecensioni;
    @FXML private Button btnPreferiti;
    @FXML private Button btnDati;
    @FXML private Button btnLogin;
    @FXML private Button btnAccedi;

    // Ricerca e filtri
    @FXML private ImageView imgSfondo;
    @FXML private TextField txtRicerca;
    @FXML private TitledPane paneFiltri;
    @FXML private ComboBox<String> cmbCucina;
    @FXML private ComboBox<String> cmbNazione;
    @FXML private TextField txtPrezzoMin;
    @FXML private TextField txtPrezzoMax;
    @FXML private CheckBox chkDelivery;
    @FXML private CheckBox chkPrenotazione;
    @FXML private ComboBox<String> cmbStelle;
    @FXML private ComboBox<Citta> cmbCitta;
    @FXML private ListView<Ristorante> listaRistoranti;

    /** Aspetta 300 ms dall'ultima modifica prima di interrogare il database */
    private final PauseTransition ritardoRicerca = new PauseTransition(Duration.millis(300));

    // INIZIALIZZAZIONE

    @FXML
    public void initialize() {
        Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();
        setModalita(utenteLoggato!=null);


        cmbStelle.setItems(FXCollections.observableArrayList("TUTTE", "1", "2", "3", "4", "5"));
        cmbStelle.getSelectionModel().selectFirst();

        ritardoRicerca.setOnFinished(e -> cerca());

        // ogni modifica ai filtri rilancia la ricerca
        txtRicerca.textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        txtPrezzoMin.textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        txtPrezzoMax.textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        cmbCucina.valueProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        cmbStelle.valueProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        cmbCitta.getEditor().textProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        chkDelivery.selectedProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());
        chkPrenotazione.selectedProperty().addListener((o, a, b) -> ritardoRicerca.playFromStart());

        caricaFiltri();
        cerca();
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

        // Nazioni per il boxNazione
        inBackground(() -> theKnife.listaNazione(), nazioni -> {
            cmbNazione.getItems().clear();
            if (nazioni != null) {
                cmbNazione.getItems().addAll(nazioni);
            }
        });

        // Il box città parte disabilitato finché non scelgo una nazione
        cmbCitta.setDisable(true);

        // Quando scelgo una nazione, carico le città relative
        cmbNazione.setOnAction(event -> {
            String nazioneSelezionata = cmbNazione.getValue();
            if (nazioneSelezionata != null) {
                TheKnifeInterface theKnifeInside = ConnessioneRMI.getServer();
                inBackground(() -> theKnifeInside.listaCittaPerNazione(nazioneSelezionata), listaCitta -> {
                    cmbCitta.getItems().clear();
                    if (listaCitta != null) {
                        cmbCitta.getItems().addAll(listaCitta);
                        cmbCitta.setDisable(false);
                    } else {
                        cmbCitta.setDisable(true);
                    }
                });
            } else {
                cmbCitta.getItems().clear();
                cmbCitta.setDisable(true);
            }
        });
    }

    private void cerca() {
        TheKnifeInterface theKnife = ConnessioneRMI.getServer();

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
        Citta citta = cmbCitta.getValue();
        final Integer idCittaFiltro = (citta != null) ? citta.getId() : null;

        // chiamata RMI in background
        inBackground(
                () -> theKnife.cercaRistoranti(
                        testoFiltro,
                        cucinaFiltro,
                        min,
                        max,
                        delivery,
                        prenotazione,
                        stelleFiltro,
                        idCittaFiltro
                ),
                (List<Ristorante> risultati) ->
                        listaRistoranti.setItems(FXCollections.observableArrayList(
                                risultati != null ? risultati : List.of()
                        ))
        );
    }

    private String filtroCombo(String valore) {
        return (valore == null || valore.equals("Tutte")) ? null : valore;
    }

    /** Numero valido oppure null (campo vuoto o non numerico = nessun filtro). */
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

    //GUEST: LOGIN / ACCEDI

    private void onLogin(ActionEvent event) throws IOException {
        cambiaSchermata("/graficaFXML/autenticazione/Login.fxml");
    }

    private void onAccedi(ActionEvent event) throws IOException {
        cambiaSchermata("/graficaFXML/autenticazione/Benvenuto.fxml");
    }

    // CLIENTE: POPUP

    private void onRecensioni(ActionEvent event) throws IOException {
        apriPopup("/graficaFXML/popup/Recensioni.fxml", "Le tue recensioni");
    }

    private void onPreferiti(ActionEvent event) throws IOException {
        apriPopup("/graficaFXML/popup/Preferiti.fxml", "I tuoi preferiti");
    }

    private void onDati(ActionEvent event) throws IOException {
        apriPopup("/graficaFXML/popup/PopupDati.fxml", "I tuoi dati");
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