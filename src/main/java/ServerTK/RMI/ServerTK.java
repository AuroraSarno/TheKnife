/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ServerTK.RMI;

import ServerTK.Gestori.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Gestisce l'avvio del server RMI <code>TheKnife</code> e la verifica iniziale della connessione database.
 * @author Aurora Sarno
 */
public class ServerTK {
    /**
     * Richiede le credenziali del database per avviare la connessione (massimo di 3 tentativi per inserire le credenziali corrette),
     * inizializza i gestori e avvia il registro RMI sulla porta 8888 registrando il servizio <code>TheKnife</code>
     * @param args argomenti passati da riga di comando (non utilizzati)
     */
    public static void main(String [] args) {
        //prima di avviare il server cerchiamo di connetterci al database, così da verificare le credenziali
        Scanner scanner=new Scanner(System.in);
        boolean connesso=false;
        int tentativi=3;
        while(!connesso) {
            System.out.println("Inserire username del database:");
            String dbUser = scanner.nextLine().trim();
            System.out.println("Inserire password del database:");
            String dbPass = scanner.nextLine();
            //passiamo le credenziali
            ConnessioneDatabase.setCredenziali(dbUser, dbPass);
            //verifichiamo se è avvenuta correttamente la connessione
            try (Connection test = ConnessioneDatabase.getConnection()) {
                System.out.println("Connessione al database riuscita");
                connesso =true;
            } catch (SQLException e) {
                System.err.println("Errore di connessione al database, controlla username o password");
                tentativi--;
                if(tentativi>0){
                    System.err.println("Tentativi rimanenti: " + tentativi);
                }else {
                    System.out.println("Numero di tentativi massimi raggiunti, arresto del server.");
                    return;
                }
            }
        }
        //se la connessione è andata a buon fine possiamo creare i gestori e avviare il server
        try {
            GestoreCitta c = new GestoreCitta();
            GestoreUtenti u = new GestoreUtenti();
            GestoreRistorante r = new GestoreRistorante();
            GestoreRecensione rr = new GestoreRecensione();
            GestorePreferiti p = new GestorePreferiti();
            Registry registry = LocateRegistry.createRegistry(8888);
            TheKnifeImpl theKnifeInterface = new TheKnifeImpl(c,p,rr,r,u);
            registry.rebind("TheKnife", theKnifeInterface);
            System.out.println("Server TheKnife avviato sulla porta 8888");
        }catch (RemoteException e) {
            System.err.println("Errore all'avvio del server " + e);
        }
    }
}
