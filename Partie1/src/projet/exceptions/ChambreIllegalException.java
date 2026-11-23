package projet.exceptions;
public class ChambreIllegalException extends Exception{
    private int indiceArret;
    
    public ChambreIllegalException(String message, int indiceArret){
        super(message);
        this.indiceArret=indiceArret;
    }
    public ChambreIllegalException(int indiceArret){
        super("la chambre saisie n'existe pas ");
        this.indiceArret=indiceArret;
    }

    public int getIndiceArret(){
        return this.indiceArret;
    }
}