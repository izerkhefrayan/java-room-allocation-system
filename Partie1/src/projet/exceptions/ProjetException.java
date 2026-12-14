package projet.exceptions;

public abstract class ProjetException extends Exception {

    protected ProjetException(String message) {
        super(message);
    }

    protected ProjetException(String message, Throwable cause) {
        super(message, cause);
    }
}