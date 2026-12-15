package projet.exceptions;

public class PersonnesCompletesException  extends PersonneException{

    public PersonnesCompletesException(){
        super("La listes des personnes est deja saisie entierement");
    }
    
}
