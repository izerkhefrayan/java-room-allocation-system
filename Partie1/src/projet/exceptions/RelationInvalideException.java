package projet.exceptions;
public class RelationInvalideException extends Exception {
    public RelationInvalideException(String message) {
        super(message);
    }

    public RelationInvalideException() {
        super("La relation est invalide ");
    }
}