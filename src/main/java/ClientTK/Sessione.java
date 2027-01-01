/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ClientTK;

import ServerTK.Modelli.Citta;
import ServerTK.Modelli.Utente;

/**
 * Mantiene memoria dell'utente attualmente loggato o dei luoghi inseriti dal guest.
 */
public class Sessione {
    /**
     * L'unica istanza della classe.
     */
    private static Sessione istanza;
    /**
     * Memorizza l'utente attualmente loggato.
     * <p>Ha valore <code>NULL</code> in caso non ci sia un utente loggato</p>
     */
    private Utente utenteLoggato;
    /**
     * Memorizza la nazione selezionata dal guest.
     * <p>Ha valore <code>NULL</code> in caso non ci sia un guest collegato</p>
     */
    private String nazioneGuest;
    /**
     * Memorizza la citta selezionata dal guest.
     * <p>Ha valore <code>NULL</code> in caso non ci sia un guest collegato</p>
     */
    private Citta luogoGuest;
    /**
     * Costruttore privato per bloccare la creazione di sessioni al di fuori della classe
     */
    private Sessione() {
    }

    // 4. Il metodo globale per recuperare l'unica istanza esistente

    /**
     * Restituisce l'istanza della sessione.
     * <p>In caso l'istanza non sia ancora stata creata ne verrà creata una al momento</p>
     * @return l'istanza della classe <code>Sessione</code>
     */
    public static synchronized Sessione getInstance() {
        if (istanza == null) {
            istanza = new Sessione();
        }
        return istanza;
    }
    /**
     * Imposta l'utente loggato della sessione.
     * @param utente il nuovo valore assegnato a <code>utenteLoggato</code>
     */
    public void setUtenteLoggato(Utente utente) {
        this.utenteLoggato = utente;
    }

    /**
     * Restituisce l'utente loggato della sessione.
     * @return il valore di <code>utenteLoggato</code>
     */
    public Utente getUtenteLoggato() {
        return this.utenteLoggato;
    }

    /**
     * Reimposta l'istanza della sessione.
     * <p>Imposta a <code>NULL</code> i campi della sessione</p>
     */
    public void logout(){
        this.utenteLoggato=null;
        this.nazioneGuest=null;
        this.luogoGuest=null;
    }

    /**
     * Imposta il luogo selezionato dal guest.
     * @param c Il nuovo valore del luogo selezionato dal guest
     */
    public void setLuogoGuest(Citta c){
        this.luogoGuest = c;
    }

    /**
     * Restituisce il luogo selezionato dal guest.
     * @return il valore di <code>luogoGuest</code>
     */
    public Citta getLuogoGuest(){
        return luogoGuest;
    }

    /**
     * Restituisce la nazione selezionata dal guest.
     * @return il valore di <code>nazioneGuest</code>
     */
    public String getNazioneGuest(){
        return nazioneGuest;
    }

    /**
     * Impost il valore della nazione selezionata dal guest.
     * @param n il valore della nazione selezionata dal guest
     */
    public void setNazioneGuest(String n){
        this.nazioneGuest = n;
    }

}
