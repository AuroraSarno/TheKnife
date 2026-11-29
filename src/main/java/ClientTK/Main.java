package ClientTK;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // ATTENZIONE: Inserisci qui il nome esatto del tuo file FXML!
        URL fxmlLocation = getClass().getResource("/graficaFXML/ricerca/Ricerca.fxml.fxml");

        Parent root = FXMLLoader.load(getClass().getResource("/graficaFXML/ricerca/Ricerca.fxml"));
        Scene scene = new Scene(root);

        // Diamo un titolo alla finestra
        primaryStage.setTitle("The Knife - App");
        primaryStage.setScene(scene);

        // Ecco il trucco magico di cui parlavamo: apre l'app a schermo intero!
        primaryStage.setMaximized(true);

        // Mostra la finestra
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}