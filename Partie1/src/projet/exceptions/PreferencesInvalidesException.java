package projet.exceptions;

/**
 * Etends la classe Exception (obligation de la traiter)
 * L'exception sert a representer les erreurs liées aux preferences non autorisées
 */
public class PreferencesInvalidesException extends Exception {

    public PreferencesInvalidesException(String message){
        super(message);
    }

    public PreferencesInvalidesException(){
        super("la preference saisie est invalide");
    }

    public PreferencesInvalidesException(String message, Throwable cause){
        super(message,cause);
    }
}
