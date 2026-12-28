package projet.exceptions;

/**
 * Le nombre de chambres ne correspond pas au nombre de personnes
 */
public class NombreChambresSuperieurPersonnesException extends ChambreException {

    /** Message par defaut, quand on n'a pas plus de details. */
    public NombreChambresSuperieurPersonnesException() {
        super("le nombre de chambres doit etre egal au nombre de personnes");
    }

    /** @param message le message affiche, avec le numero de la ligne */
    public NombreChambresSuperieurPersonnesException(String message) {
        super(message);
    }
}