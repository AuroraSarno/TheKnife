package controller;

import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

import ServerTK.Modelli.Ristorante;
import ServerTK.RMI.TheKnifeInterface;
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

public class UtentiController {

    /** Cartelle degli FXML dentro resources: adattale al tuo progetto. */
    private static final String VIEW_PATH = "/it/theknife/view/";
    private static final String POPUP_PATH = VIEW_PATH + "popup/";

    private static final String TUTTE = "Tutte";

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
    @FXML private TextField txtPrezzoMin;
    @FXML private TextField txtPrezzoMax;
    @FXML private CheckBox chkDelivery;
    @FXML private CheckBox chkPrenotazione;
    @FXML private ComboBox<String> cmbStelle;
    @FXML private ComboBox<String> cmbCitta;
    @FXML private ListView<Ristorante> listaRistoranti;

    /** Proxy RMI per comunicare con il server */
    private TheKnifeInterface serverRMI;

    /** Id dell'utente loggato, null se guest. */
    private Integer idUtente;

    /** Aspetta 300 ms dall'ultima modifica prima di interrogare il database. */
    private final PauseTransition ritardoRicerca = new PauseTransition(Duration.millis(300));

    // ================= INIZIALIZZAZIONE =================

    @FXML
    public void initialize() {
        // Connetti al server RMI
        connettServer();

        cmbStelle.setItems(FXCollections.observableArrayList(TUTTE, "1", "2", "3", "4", "5"));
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

    /** Stabilisce la connessione al server RMI */
    private void connettServer() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            serverRMI = (TheKnifeInterface) registry.lookup("TheKnife");
        } catch (RemoteException | NotBoundException e) {
            mostraErrore("Impossibile connettersi al server RMI", e);
        }
    }

    // ================= MODALITA' GUEST / CLIENTE =================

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

    /** Alternativa a setModalita: passa l'id dell'utente loggato, oppure null per il guest. */
    public void impostaUtente(Integer idUtente) {
        this.idUtente = idUtente;
        setModalita(idUtente != null);
    }

    public Integer getIdUtente() {
        return idUtente;
    }

    // ================= RICERCA (DATABASE) =================

    private void caricaFiltri() {
        inBackground(() -> serverRMI.getTipiCucinaLista(), cucine -> {
            cmbCucina.getItems().setAll(TUTTE);
            cmbCucina.getItems().addAll(cucine);
            cmbCucina.getSelectionModel().selectFirst();
        });
        inBackground(() -> serverRMI.getTipiCucinaLista(), citta -> cmbCitta.getItems().setAll(citta));
    }

    private void cerca() {
        // legge i filtri sul thread grafico...
        String testo = txtRicerca.getText();
        String cucina = filtroCombo(cmbCucina.getValue());
        Double min = leggiPrezzo(txtPrezzoMin);
        Double max = leggiPrezzo(txtPrezzoMax);
        boolean delivery = chkDelivery.isSelected();
        boolean prenotazione = chkPrenotazione.isSelected();
        String stelleTxt = filtroCombo(cmbStelle.getValue());
        Double stelle = stelleTxt == null ? null : Double.valueOf(stelleTxt);
        String cittaTxt = cmbCitta.getEditor().getText();
        Integer idCitta = cittaTxt == null || cittaTxt.isBlank() ? null : cittaTxt.hashCode();

        // ...e interroga il database in background
        inBackground(
                () -> serverRMI.cercaRistoranti(testo, cucina, min, max, delivery, prenotazione, stelle, idCitta),
                (List<Ristorante> risultati) ->
                        listaRistoranti.setItems(FXCollections.observableArrayList(risultati)));
    }

    private String filtroCombo(String valore) {
        return (valore == null || valore.equals(TUTTE)) ? null : valore;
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

    // ================= GUEST: LOGIN / ACCEDI =================

    @FXML
    private void onLogin() {
        cambiaSchermata("Login.fxml");   // nome del tuo FXML di login
    }

    @FXML
    private void onAccedi() {
        cambiaSchermata("Accedi.fxml");  // nome del tuo FXML di accesso
    }

    // ================= CLIENTE: POPUP =================

    @FXML
    private void onRecensioni() {
        apriPopup("Recensioni.fxml", "Le tue recensioni");
    }

    @FXML
    private void onPreferiti() {
        apriPopup("Preferiti.fxml", "I tuoi preferiti");
    }

    @FXML
    private void onDati() {
        apriPopup("PopupDati.fxml", "I tuoi dati");
    }

    // ================= UTILITY =================

    /** Sostituisce il contenuto della finestra con un'altra schermata. */
    private void cambiaSchermata(String fxml) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(VIEW_PATH + fxml));
            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException | NullPointerException e) {
            mostraErrore("Impossibile aprire la schermata " + fxml, e);
        }
    }

    /**
     * Apre un popup modale (blocca la home finché non lo chiudi).
     * Restituisce il controller del popup.
     */
    private <T> T apriPopup(String fxml, String titolo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(POPUP_PATH + fxml));
            Parent root = loader.load();
            T controller = loader.getController();

            Stage popup = new Stage();
            popup.setTitle(titolo);
            popup.setScene(new Scene(root));
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.initOwner(boxCliente.getScene().getWindow());
            popup.showAndWait();

            return controller;
        } catch (IOException | NullPointerException e) {
            mostraErrore("Impossibile aprire il popup " + fxml, e);
            return null;
        }
    }

    /** Esegue una operazione lenta (database) fuori dal thread grafico. */
    private <T> void inBackground(Callable<T> lavoro, Consumer<T> alTermine) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return lavoro.call();
            }
        };
        task.setOnSucceeded(e -> alTermine.accept(task.getValue()));
        task.setOnFailed(e -> mostraErrore("Errore di accesso al database", task.getException()));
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