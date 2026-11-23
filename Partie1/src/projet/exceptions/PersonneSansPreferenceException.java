package projet.exceptions;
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

