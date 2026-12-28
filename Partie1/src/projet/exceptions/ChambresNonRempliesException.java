package projet.exceptions;

/** On veut donner des preferences alors que les chambres du groupe ne sont pas encore creees. */
public class ChambresNonRempliesException extends ChambreException{
    /** @param message le message affiche a l'utilisateur */
    public ChambresNonRempliesException(String message){
        super(message);
    }

}