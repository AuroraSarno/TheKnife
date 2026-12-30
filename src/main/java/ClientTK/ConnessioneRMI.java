package ClientTK;
import ServerTK.RMI.TheKnifeInterface;

public class ConnessioneRMI {
    private static TheKnifeInterface oggettoRemoto;
    public static void setServer(TheKnifeInterface stub) {
        oggettoRemoto = stub;
    }
    public static TheKnifeInterface getServer() {

        if(oggettoRemoto == null){
            throw new IllegalStateException("Connessione RMI non inizializzata: avvia l'app da ClientTK");
        }
        return oggettoRemoto;
    }
}
