/*
Autori: Greta Giorgietti (761628, VA), Matteo Mongelli (760960, VA), Simone Malacrida (760997, VA), Aurora Sarno (763021, VA)
 */
package ClientTK;
import ServerTK.RMI.TheKnifeInterface;

/**
 * Memorizza e fornisce l'istanza della connessione RMI ottenuta all'avvio del client.
 */
public class ConnessioneRMI {
    /**
     * Memorizza l'interfaccia remota del server.
     */
    private static TheKnifeInterface oggettoRemoto;
    /**
     * Imposta l'interfaccia remota del server.
     * @param stub il nuovo valore da assegnare a <code>oggettoRemoto</code>
     */
    public static void setServer(TheKnifeInterface stub) {
        oggettoRemoto = stub;
    }
    /**
     * Restituisce l'interfaccia remota del server.
     * @return il valore di <code>oggettoRemoto</code>
     */
    public static TheKnifeInterface getServer() {

        if(oggettoRemoto == null){
            throw new IllegalStateException("Connessione RMI non inizializzata: avvia l'app da ClientTK");
        }
        return oggettoRemoto;
    }
}
