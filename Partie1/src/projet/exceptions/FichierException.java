package projet.exceptions;


public class FichierException extends ProjetException {

    public FichierException() {
        super("Fichier incorrect ou corrompu");
    }

    public FichierException(String message) {
        super(message);
    }

    public FichierException(String message, Throwable cause) {
        super(message, cause);
    }
}