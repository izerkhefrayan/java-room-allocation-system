package projet.exceptions;


public class LigneFichierException extends FichierException {

    public LigneFichierException() {
        super("Une ligne est en format incorrect ou corrompue");
    }

    public LigneFichierException(String message) {
        super(message);
    }
}