package projet.exceptions;

public class FichierDejaExistantException extends FichierException {
            
    
    private final String chemin;

    public FichierDejaExistantException(String chemin) {
        super("Le fichier " + chemin + " existe deja.");
        this.chemin = chemin;
    }

    public String getChemin() {
        return chemin;
    }
    
}
