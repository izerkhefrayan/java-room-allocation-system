package projet.exceptions;
/**
 * Represente une erreur d'attribution de remplissage dans la matrice d'adjacence de GraphRelation
 * RelationInvalideException
 * @see GraphRelation
 */
public class RelationInvalideException extends Exception {
    
    private int i;
    private int j;


    public RelationInvalideException(String message, int i, int j) {
        this.i=i;
        this.j=j;
        super(message);
    }

    public RelationInvalideException(int i, int j) {
        this.i=i;
        this.j=j;
        super("La relation est invalide ");
    }

    public int getI(){
        return this.i;
    }

    public int getJ(){
        return this.j;
    }
}