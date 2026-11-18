public class PersonneSansPreferenceException extends Exception {
    
    public PersonneSansPreferenceException(String nom) {
        super("Personne inconnue ou hors du groupe : " + nom);
    }

    public PersonneSansPreferenceException(){
        super("Vous n'avez pas encore saisie les preference de cette personne");
    }

    public PersonneSansPreferenceException(String nom, Throwable cause){
        super(nom,cause);
    }
}

