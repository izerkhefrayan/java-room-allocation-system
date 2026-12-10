package projet.exceptions;

import projet.modele.Personne;

/**
 * Exception sert a representer les erreurs liée aux chambres 
 * utilisé principalement dans la methode remplirePreferences de Personne
 *
 * @see Personne
 * ChambreIllegalException
 */
public class ChambreIllegalException extends Exception{

    /**l'indice de la case dans le tableau de pereferences ou on s'est arreté */
    private int indiceArret;
    
    public ChambreIllegalException(String message, int indiceArret){
        super(message);
        this.indiceArret=indiceArret;
    }
    public ChambreIllegalException(int indiceArret){
        super("la chambre saisie n'existe pas ");
        this.indiceArret=indiceArret;
    }

    public ChambreIllegalException(String message){
        super("Cette chambre n'existe pas ");
        this.indiceArret=-1;
    }

    public int getIndiceArret(){
        return this.indiceArret;
    }
}