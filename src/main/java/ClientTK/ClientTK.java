/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ClientTK;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import ServerTK.RMI.TheKnifeInterface;

import java.net.URL;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Gestisce l'avvio del client <code>ClientTK</code> e la connessione iniziale al server
 * @author Aurora Sarno
 */
public class ClientTK extends Application {
    /**
     * Avvia il client, aprendo lo stage <code>primaryStage</code>, dopo aver ottenuto la connessione al server.
     * <p>
     *     La connessione al server avviene sulla porta 8888, se è possibile connettersi al server viene avviato il client
     *     a partire dalla schermata <code>Benvenuto.fxml</code>
     * </p>
     * @param primaryStage Lo stage iniziale dell'applicazione
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 8888);
            TheKnifeInterface obj = (TheKnifeInterface) registry.lookup("TheKnife");
            //salvo l'oggetto remoto in una classe
            ConnessioneRMI.setServer(obj);
            //Avvio la grafica del client
            URL fxml = getClass().getResource("/graficaFXML/autenticazione/Benvenuto.fxml");
            if(fxml == null){
                throw new IllegalStateException("File FXML non trovato");
            }
            Parent root = FXMLLoader.load(fxml);
            primaryStage.setTitle("The Knife");
            primaryStage.setScene(new Scene(root, 1280, 720));
            primaryStage.show();
        } catch (RemoteException | NotBoundException e) {
            mostraErrore("Errore di connessione", "Impossibile connettersi al server TheKnife", "Verifica che ServerTK sia avviato sulla porta 8888.");
            Platform.exit();
        }catch (Exception e){
            mostraErrore("Errore di avvio", "Impossibile caricare l'interfaccia grafica",e.getMessage());
            Platform.exit();
        }
    }

    /**
     * Metodo di utility per mostrare un errore tramite un alert.
     * @param titolo Il titolo assegnato all'alert
     * @param intestazione L'intestazione assegnata all'alert
     * @param messaggio Il messaggio di errore mostrato dall'alert
     */
    private void mostraErrore(String titolo, String intestazione, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     *
     * @param args
     */
    public static void main(String[]args){
            launch(args);
    }
}
