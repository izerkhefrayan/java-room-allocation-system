package projet.exceptions;
/**
 * Represente une erreur d'attribution de remplissage dans la matrice d'adjacence de GraphRelation
 * RelationInvalideException
 * @see GraphRelation
 */
public class RelationInvalideException extends Exception {
    public RelationInvalideException(String message) {
        super(message);
    }

    public RelationInvalideException() {
        super("La relation est invalide ");
    }
}