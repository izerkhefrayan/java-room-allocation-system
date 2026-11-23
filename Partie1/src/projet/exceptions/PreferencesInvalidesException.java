package projet.exceptions;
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
