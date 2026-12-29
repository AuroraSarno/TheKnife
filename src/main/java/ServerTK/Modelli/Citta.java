package ServerTK.Modelli;

import java.io.Serializable;

public class Citta implements Serializable{
    private static final long serialVersionUID = 1L;
    private int id;
    private String nome;
    private String nazione;
    private double latitude;
    private double longitude;
    public Citta(int id, String nome, String nazione, double latitude, double longitude) {
        this.id = id;
        this.nome = nome;
        this.nazione = nazione;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public String getNazione() {
        return nazione;
    }
    public void setNazione(String nazione) {
        this.nazione = nazione;
    }
    public double getLatitude() {
        return latitude;
    }
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    public String toString(){
        return this.nome;
    }
}
