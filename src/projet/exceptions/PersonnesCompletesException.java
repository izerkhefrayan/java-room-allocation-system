package projet.exceptions;

/** On veut ajouter une personne alors que le groupe est deja complet. */
public class PersonnesCompletesException  extends PersonneException{

    /** Le message est toujours le meme. */
    public PersonnesCompletesException(){
        super("La listes des personnes est deja saisie entierement");
    }
    
}