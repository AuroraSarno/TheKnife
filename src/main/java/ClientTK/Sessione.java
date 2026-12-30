package ClientTK;

import ServerTK.Modelli.Citta;
import ServerTK.Modelli.Utente;
public class Sessione {

    // 1. L'unica istanza statica della classe stessa
    private static Sessione istanza;

    // 2. I dati che vogliamo conservare
    private Utente utenteLoggato;
    //memorizzo la nazione del guest
    private String nazioneGuest;
    //memorizzo la citta del guest
    private Citta luogoGuest;

    // 3. COSTRUTTORE PRIVATO: blocca la creazione di oggetti con "new Sessione()"
    private Sessione() {
    }

    // 4. Il metodo globale per recuperare l'unica istanza esistente
    public static synchronized Sessione getInstance() {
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
    public void logout(){
        this.utenteLoggato=null;
        this.nazioneGuest=null;
        this.luogoGuest=null;
    }
    public void setLuogoGuest(Citta c){
        this.luogoGuest = c;
    }
    public Citta getLuogoGuest(){
        return luogoGuest;
    }
    public String getNazioneGuest(){
        return nazioneGuest;
    }
    public void setNazioneGuest(String n){
        this.nazioneGuest = n;
    }

}
