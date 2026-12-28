package projet.exceptions;

/**
 * On veut sauvegarder dans un fichier qui existe deja. Ce n'est pas vraiment une erreur,
 * ca permet au menu de demander si on l'ecrase ou pas.
 */
public class FichierDejaExistantException extends FichierException {
            
    
    /** le fichier qui existe deja */
    private final String chemin;

    /** @param chemin le fichier qui existe deja */
    public FichierDejaExistantException(String chemin) {
        super("Le fichier " + chemin + " existe deja.");
        this.chemin = chemin;
    }

    /** @return le chemin de ce fichier */
    public String getChemin() {
        return chemin;
    }
    
}