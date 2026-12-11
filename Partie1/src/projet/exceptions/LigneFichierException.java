package projet.exceptions;

public class LigneFichierException extends FichierException {
    
    public LigneFichierException(String message){
        super(message);
    }

    public LigneFichierException(){
        super("une ligne est en format incorrect ou/et corrompue");
    }


}
