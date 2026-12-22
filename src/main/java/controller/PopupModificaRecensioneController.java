package controller;

import ClientTK.ConnessioneRMI;
import ClientTK.Sessione;
import ClientTK.TheKnifeInterface;
import ServerTK.Modelli.Recensione;
import ServerTK.Modelli.Utente;
import javafx.fxml.FXML;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class PopupModificaRecensioneController {

    @FXML
    private TextArea testoRecensione;
    @FXML
    private Spinner<Integer> spinnerStelle;
    private Recensione recensioneDaModificare;
    private Recensione recensioneModificata;
    private boolean modificata = false;

    public void impostaRecensione(Recensione r) {
        recensioneDaModificare = r;
        testoRecensione.setText(r.getTesto());
        spinnerStelle.getValueFactory().setValue(r.getStelle());
    }

    @FXML
    public void annullaModifica() {
        Stage finestraDaChiudere = (Stage) testoRecensione.getScene().getWindow();
        finestraDaChiudere.close();
    }

    @FXML
    public void salvaModifiche() {
        try {
            String nuovoTesto = testoRecensione.getText();
            int nuoveStelle = spinnerStelle.getValue();

            if (nuovoTesto == null || nuovoTesto.trim().isEmpty()) {
                System.err.println("Il testo della recensione non può essere vuoto");
                return;
            }

            if (nuovoTesto.length() > 250) {
                System.err.println("Il testo della recensione non può superare 250 caratteri");
                return;
            }

            if (nuoveStelle < 1 || nuoveStelle > 5) {
                System.err.println("Le stelle devono essere tra 1 e 5");
                return;
            }

            Utente utenteLoggato = Sessione.getInstance().getUtenteLoggato();

            // Aggiorna i dati della recensione
            recensioneDaModificare.setTesto(nuovoTesto);
            recensioneDaModificare.setStelle(nuoveStelle);

            // Invia le modifiche al server
            TheKnifeInterface theKnife = ConnessioneRMI.getServer();
            theKnife.modificaRecensione(
                    recensioneDaModificare.getId_recensione(),
                    nuovoTesto,
                    nuoveStelle,
                    utenteLoggato.getUsername()
            );
            System.out.println("Recensione modificata con successo");
            modificata = true;
            recensioneModificata = recensioneDaModificare;

            Stage finestraDaChiudere = (Stage) testoRecensione.getScene().getWindow();
            finestraDaChiudere.close();

        } catch (Exception e) {
            System.err.println("Errore nella modifica della recensione: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean isModificata() {
        return modificata;
    }

    public Recensione getRecensioneModificata() {
        return recensioneModificata;
    }
}