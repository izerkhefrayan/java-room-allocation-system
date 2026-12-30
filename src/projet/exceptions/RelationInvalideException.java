package projet.exceptions;


/**
 * Une relation "ne s'aiment pas" impossible : une personne avec elle-meme, ou une relation
 * qui existe deja.
 */
public class RelationInvalideException extends ProjetException {

    /** @param message le message affiche a l'utilisateur */
    public RelationInvalideException(String message) {
        super(message);
    }
}