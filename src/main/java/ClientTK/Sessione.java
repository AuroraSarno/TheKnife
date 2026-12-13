package ClientTK;

import ServerTK.Modelli.Utente;
public class Sessione {

    // 1. L'unica istanza statica della classe stessa
    private static Sessione istanza;

    // 2. I dati che vogliamo conservare
    private Utente utenteLoggato;

    // 3. COSTRUTTORE PRIVATO: blocca la creazione di oggetti con "new Sessione()"
    private Sessione() {
    }

    // 4. Il metodo globale per recuperare l'unica istanza esistente
    public static Sessione getInstance() {
        if (istanza == null) {
            istanza = new Sessione();
        }
        return istanza;
    }

    public void setUtenteLoggato(Utente utente) {
        this.utenteLoggato = utente;
    }

    public Utente getUtenteLoggato() {
        return this.utenteLoggato;
    }
}
