package controller;

import ServerTK.RMI.TheKnifeInterface;
import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ServerTK.Modelli.Ristorante;
import ServerTK.Modelli.Utente;
import eccezioni.ListaVuotaException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import java.rmi.RemoteException;
import java.util.List;


public class CardRistoranteController {

    @FXML
    private Label lblNome;
    @FXML
    private Button btnPreferito;
    @FXML
    private ImageView imgCuore;

    private Ristorante ristoranteCorrente;
    private boolean isPreferito;
    private Runnable onPreferitoCambiato;


    public void impostaDatiRistorante(Ristorante r){
        if(r==null) return;
        Utente utente = Sessione.getInstance().getUtenteLoggato();
        boolean preferito = (utente != null && utente.getRuolo()== Utente.Ruolo.CLIENTE) && checkPreferito(utente, r);
       impostaDatiRistorante(r,preferito, null);
    }
    //overload per evitare chiamate RMI ripetute se il chiamante sa già se è preferito
    public void impostaDatiRistorante(Ristorante r, boolean preferito, Runnable onPreferitoCambiato){
        if(r == null) return;
        this.ristoranteCorrente =r;
        this.onPreferitoCambiato = onPreferitoCambiato;
        lblNome.setText(r.getNome());
        Utente utente = Sessione.getInstance().getUtenteLoggato();
        if(utente == null || utente.getRuolo() == Utente.Ruolo.RISTORATORE){
            btnPreferito.setVisible(false);
            btnPreferito.setManaged(false);
            btnPreferito.setDisable(true);
            return;
        }
        btnPreferito.setVisible(true);
        btnPreferito.setManaged(true);
        btnPreferito.setDisable(false);

        this.isPreferito = preferito;
        aggiornaIconaCuore();
    }
    private boolean checkPreferito(Utente u, Ristorante r){

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        try{

            List<Ristorante> visualPreferiti = theKnife.visualizzaPreferiti(u);
            for(Ristorante rist : visualPreferiti) {
                if (rist.getId_ristorante() == r.getId_ristorante()) {
                    return true;
                }
            }

        } catch (ListaVuotaException e) {
            System.out.println("Lista preferiti vuota per utente" + u.getUsername() + e.getMessage());
        } catch (RemoteException e) {
            System.err.println("Errore connessione server RMI"+ e.getMessage());
        }
        return false;
    }


    private void aggiornaIconaCuore(){
        String percorso = isPreferito ? "/immagini/Cuore Pieno.png" : "/immagini/Cuore vuoto.png";
        try(InputStream stream = getClass().getResourceAsStream(percorso)){
            if(stream != null){
                imgCuore.setImage(new Image(stream));
            }else {
                System.err.println("Immagine cuore non trovata" + percorso);
            }
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    //invece di stampare e basta i catch meglio mostrare errore con un alert, crea a parte un metodo mostra errore che apre un alert
    @FXML
    private void togglePreferito(MouseEvent evento){
        evento.consume();

        Utente utente = Sessione.getInstance().getUtenteLoggato();
        if(utente == null || utente.getRuolo() == Utente.Ruolo.RISTORATORE){
            return;
        }

        TheKnifeInterface theKnife = ConnessioneRMI.getServer();
        boolean operazioneRiuscita = false;

        if(isPreferito) {
            try {
                theKnife.cancellaPreferiti(utente, ristoranteCorrente);
                operazioneRiuscita = true;
            } catch (ListaVuotaException e) {
                System.err.println("Lista preferiti vuota per utente" + utente.getUsername() + e.getMessage());
            } catch (RemoteException e) {
                System.err.println("Errore connessione server RMI" + e.getMessage());
            }
        } else{
                try {
                    theKnife.aggiungiPreferiti(utente, ristoranteCorrente);
                    operazioneRiuscita = true;
                } catch (IllegalArgumentException e) {
                    System.err.println("Ristorante già nei preferiti dell'utente" + utente.getUsername() + e.getMessage());
                } catch (RemoteException e) {
                    System.err.println("Errore connessione server RMI" + e.getMessage());
                }
            }


        if(operazioneRiuscita){
            isPreferito = !isPreferito;
            aggiornaIconaCuore();
            //modifica la schermata preferito se l'evento arriva da lì
            if(onPreferitoCambiato != null) onPreferitoCambiato.run();
        }
    }



    public void apriDettaglioRistorante() throws IOException {
        //stampa non necessaria se non per debug
        System.out.println("Ho cliccato ristorante" + this.ristoranteCorrente.getNome());
        //aggiungere controllo su this.ristoranteCorrente non null, poi mettere tutto blocco sotto in un try-catch Exception e
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/graficaFXML/ristoratore/DettaglioRistorante.fxml"));
        // CARICO la grafica (questo crea la tua VBox, Label, ecc.)
        Parent root = loader.load();

        // Chiedo al loader di darmi il controller appena creato
        DettaglioRistoranteController controllerPopup = loader.getController();

        // Uso il controller per passare il mio oggetto ristorante
        controllerPopup.impostaDati(this.ristoranteCorrente);

        Stage stageAttuale = (Stage) lblNome.getScene().getWindow();
        if (stageAttuale.getOwner() != null) {
            // Se la card è nel popup dei Preferiti apre nella finestra principale e chiude il popup
            Stage mainStage = (Stage) stageAttuale.getOwner();
            mainStage.getScene().setRoot(root);
            mainStage.setTitle("Dettagli Ristorante");
            stageAttuale.close();
        } else {
            // Se la card è già nella finestra principale
            stageAttuale.getScene().setRoot(root);
            stageAttuale.setTitle("Dettagli Ristorante");  // Il titolo in alto nella barra della finestra
        }

    }
}
