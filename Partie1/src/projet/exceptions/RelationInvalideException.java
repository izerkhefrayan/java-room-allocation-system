package projet.exceptions;


public class RelationInvalideException extends ProjetException {

    private int i = -1;
    private int j = -1;

    public RelationInvalideException(String message, int i, int j) {
        super(message);
        this.i = i;
        this.j = j;
    }

    public RelationInvalideException(int i, int j) {
        super("La relation est invalide ");
        this.i = i;
        this.j = j;
    }

    public RelationInvalideException(String message) {
        super(message);
    }

    public int getI() {
        return this.i;
    }

    public int getJ() {
        return this.j;
    }
}