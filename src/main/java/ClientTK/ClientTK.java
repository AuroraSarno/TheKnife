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

public class ClientTK extends Application {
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
        private void mostraErrore(String titolo, String intestazione, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(messaggio);
        alert.showAndWait();
        }
        public static void main(String[]args){
            launch(args);
        }
}
