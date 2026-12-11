package projet.exceptions;

public class FichierException extends Exception {

    FichierException(){
        super("Fichier incorrect ou corrumpue");
    }

    FichierException(String message){
        super(message);
    }
}
