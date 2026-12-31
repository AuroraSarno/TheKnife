package controller;

/**
 * Classe separata che non estende Application: serve per poter avviare
 * l'app da un jar eseguibile senza l'errore
 * "JavaFX runtime components are missing".
 */
public class launcherUtenti {

    public static void main(String[] args) {
        testUtenti.main(args);
    }
}