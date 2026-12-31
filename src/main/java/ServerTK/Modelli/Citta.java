/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ServerTK.Modelli;

import java.io.Serializable;

/**
 *Rappresenta una città gestita dall'applicazione <code>TheKnife</code>, comprende un identificativo, un nome,
 * una nazione, latitudine e longitudine.
 * <p>Implementa <code>Serializable</code> per consentire il trasferimento della citta tramite i meccanismi di RMI</p>
 * @author Aurora Sarno
 */
public class Citta implements Serializable{
    /**
     * Identificativo di versione utilizzato dal meccanismo di serializzazione Java.
     * <p>Garantisce la compatibilità durante la deserializzazione degli oggetti <code>Citta</code></p>
     */
    private static final long serialVersionUID = 1L;
    /**
     * Identificativo univoco della città.
     * <p>Corrisponde alla chiave primaria memorizzata nella tabella <code>Citta</code></p>
     */
    private int id;
    /**
     * Nome della città
     */
    private String nome;
    /**
     * Nome della nazione
     */
    private String nazione;
    /**
     * Latitudine geografica della città
     */
    private double latitude;
    /**
     * Longitudine geografica della città
     */
    private double longitude;

    /**
     * Costruisce un nuovo oggetto <code>citta</code> inizializzando tutti i suoi attributi.
     * @param id L'identificativo della città
     * @param nome Il nome della città
     * @param nazione La nazione di appartenenza della città
     * @param latitude La latitudine geografica della città
     * @param longitude La longitudine geografica della città
     */
    public Citta(int id, String nome, String nazione, double latitude, double longitude) {
        this.id = id;
        this.nome = nome;
        this.nazione = nazione;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Restituisce l'identificativo univoco della città.
     * @return il valore di <code>id</code>
     */
    public int getId() {
        return id;
    }
    /**
     * Imposta l'identificativo univoco della città.
     * @param id il nuovo identificativo da assegnare alla città
     */
    public void setId(int id) {
        this.id = id;
    }
    /**
     * Restituisce il nome della città.
     * @return il valore di <code>nome</code>
     */
    public String getNome() {
        return nome;
    }
    /**
     * Imposta il nome della città.
     * @param nome il nuovo nome da assegnare alla città
     */
    public void setNome(String nome) {
        this.nome = nome;
    }
    /**
     * Restituisce la nazione di appartenenza della città.
     * @return il valore di <code>nazione</code>
     */
    public String getNazione() {
        return nazione;
    }
    /**
     * Imposta la nazione di appartenenza della città.
     * @param nazione la nuova nazione da assegnare alla città
     */
    public void setNazione(String nazione) {
        this.nazione = nazione;
    }
    /**
     * Restituisce la latitudine geografica della città.
     * @return il valore di <code>latitudine</code>
     */
    public double getLatitude() {
        return latitude;
    }
    /**
     * Imposta la latitudine della città.
     * @param latitude la nuova latitudine da assegnare alla città
     */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    /**
     * Restituisce la longitudine geografica della città.
     * @return il valore di <code>longitudine</code>
     */
    public double getLongitude() {
        return longitude;
    }
    /**
     * Imposta la nuova longitudine della città.
     * @param longitude la nuova longitudine da assegnare alla città
     */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    /**
     * Restituisce una rappresentazione testuale della città
     * @return il nome della città (<code>nome</code>)
     */
    public String toString(){
        return this.nome;
    }
}
