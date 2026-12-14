package projet.exceptions;


public abstract class PreferencesException extends ProjetException {

    public PreferencesException(String message) {
        super(message);
    }

    public PreferencesException(String message, Throwable cause) {
        super(message, cause);
    }
}