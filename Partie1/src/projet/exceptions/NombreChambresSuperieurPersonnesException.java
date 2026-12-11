package projet.exceptions;

/**
 * Le nombre de chambres ne correspond pas au nombre de personnes
 */
public class NombreChambresSuperieurPersonnesException extends ChambreException {

    public NombreChambresSuperieurPersonnesException() {
        super("le nombre de chambres doit etre egal au nombre de personnes");
    }

    public NombreChambresSuperieurPersonnesException(String message) {
        super(message);
    }
}