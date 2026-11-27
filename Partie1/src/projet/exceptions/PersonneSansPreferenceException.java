package projet.exceptions;

/**
* Etends la classe Exception (obligation de la traiter)
* L'exception sert a representer les erreurs liées aux personnes sans preferences
 */
public class PersonneSansPreferenceException extends Exception {
    
    public PersonneSansPreferenceException(String nom) {
        super("La personne " + nom + " n'a pas saisi toutes ses preferences.");
    }

    public PersonneSansPreferenceException(){
        super("Vous n'avez pas encore saisie les preference de cette personne");
    }

    public PersonneSansPreferenceException(String nom, Throwable cause){
        super(nom,cause);
    }
}

