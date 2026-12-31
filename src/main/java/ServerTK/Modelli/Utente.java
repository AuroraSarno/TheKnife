/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ServerTK.Modelli;

import java.io.Serializable;
import java.util.Date;

/**
 *Rappresenta un'utente appartenente all'applicazione <code>TheKnife</code>, comprende uno username, una password,
 *  un nome,un cognome, un domicilio, una data di nascita (facoltativa) e un ruolo.
 * <p>Implementa <code>Serializable</code> per consentire il trasferimento dell'utente tramite i meccanismi di RMI</p>
 * @author Aurora Sarno
 */
public class Utente implements Serializable{
    /**
     * Identificativo di versione utilizzato dal meccanismo di serializzazione Java.
     * <p>Garantisce la compatibilità durante la deserializzazione degli oggetti <code>Utente</code></p>
     */
    private static final long serialVersionUID = 1L;

    /**
     * Definisce i ruoli possibili dell'utente
     */
    public enum Ruolo{
        CLIENTE, RISTORATORE
    }

    /**
     * Lo username dell'utente.
     */
    private String username;
    /**
     * La password dell'utente.
     */
    private String password;
    /**
     * Il nome dell'utente.
     */
    private String nome;
    /**
     * Il cognome dell'utente.
     */
    private String cognome;
    /**
     * Il domicilio dell'utente.
     */
    private String domicilio;
    /**
     * La data di nascita dell'utente.
     */
    private Date date;
    /**
     * Il ruolo dell'utente.
     * <p>Può avere valore <code>CLIENTE</code> o <code>RISTORATORE</code></p>
     */
    private Ruolo ruolo;

    /**
     * Costruisce un nuovo oggetto <code>citta</code> inizializzando tutti i suoi attributi.
     * @param username Lo username dell'utente
     * @param password La password dell'utente
     * @param nome Il nome dell'utente
     * @param cognome Il cognome dell'utente
     * @param domicilio Il domiciliodell'utente
     * @param date La data di nascita dell'utente
     * @param ruolo Il ruolo del'utente
     */
    public Utente(String username, String password, String nome, String cognome, String domicilio, Date date, Ruolo ruolo) {
        this.username = username;
        this.password = password;
        this.nome = nome;
        this.cognome = cognome;
        this.domicilio = domicilio;
        this.date = date;
        this.ruolo = ruolo;
    }

    /**
     * Restituisce lo username dell'utente.
     * @return il valore <code>username</code>
     */
    public String getUsername() {
        return username;
    }
    /**
     * Imposta lo username dell'utente.
     * @param username nuovo username da assegnare all'utente
     */
    public void setUsername(String username) {
        this.username = username;
    }
    /**
     * Restituisce la password dell'utente.
     * @return il valore <code>password</code>
     */
    public String getPassword() {
        return password;
    }
    /**
     * Imposta la password dell'utente.
     * @param password nuova password da assegnare all'utente
     */
    public void setPassword(String password) {
        this.password = password;
    }
    /**
     * Restituisce il nome dell'utente.
     * @return il valore <code>nome</code>
     */
    public String getNome() {
        return nome;
    }
    /**
     * Imposta il nome dell'utente.
     * @param nome nuovo nome da assegnare all'utente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }
    /**
     * Restituisce il cognome dell'utente.
     * @return il valore <code>cognome</code>
     */
    public String getCognome() {
        return cognome;
    }
    /**
     * Imposta il cognome dell'utente.
     * @param cognome nuovo cognome da assegnare all'utente
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }
    /**
     * Restituisce il domicilio dell'utente.
     * @return il valore <code>domicilio</code>
     */
    public String getDomicilio() {
        return domicilio;
    }
    /**
     * Imposta il domicilio dell'utente.
     * @param domicilio nuovo domicilio da assegnare all'utente
     */
    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }
    /**
     * Restituisce la data di nascita dell'utente.
     * @return il valore <code>date</code>
     */
    public Date getDate() {
        return date;
    }
    /**
     * Imposta la data di nascita dell'utente.
     * @param date nuova data di nascita da assegnare all'utente
     */
    public void setDate(Date date) {
        this.date = date;
    }
    /**
     * Restituisce il ruolo dell'utente.
     * @return il valore <code>ruolo</code>
     */
    public Ruolo getRuolo() {
        return ruolo;
    }
    /**
     * Imposta il ruolo dell'utente.
     * @param ruolo nuovo ruolo da assegnare all'utente
     */
    public void setRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
    }
}
