package projet.modele;
import projet.exceptions.PersonneInconnueException;

/** 
 * classe d'enumeration permet de representer un nombre finit de nom possibles pour les personnes 
 * permet de verifier si un nom saisie est bien correcte 
 */

public enum NomPersonne {
    A,B,C,D,E,F,G,H,I,J,K,L,M,N,O,P,Q,R,S,T,U,V,W,X,Y,Z;

    /**
     * verifie si le nom d'une personne passée en parametre dans text est valide 
     * un nom est valide si c'est une lettre de l'alphabet et si sa position dans l'lphabet ne depasse pas le nombre de personnes dans le groupe 
     * 
     * @param texte le nom de la personne qu'il faut verifier 
     * @param tailleGroupe le nombre de personnes dans le groupe 
     * @return si le nom est correcte retourne l'instance de NomPersonne correspondant a la lettre 
     * @throws PersonneInconnueException si le nom de la personne est bien une lettre de l'alphaber mais que sa position depasse le nombre de personne
     */
    public static NomPersonne personneValide(String texte, int tailleGroupe) throws PersonneInconnueException {
        try {
            //transformer le String en NomPersonne si possible
            NomPersonne nom = NomPersonne.valueOf(texte.trim().toUpperCase()); //valueOf() leve une exception IllegalArugementException (si lettre non valide de l'alphabet)
            if (nom.ordinal() >= tailleGroupe) {
                throw new PersonneInconnueException(texte); //on passe le nom de la personne inconnue
            }
            return nom;
        } catch (IllegalArgumentException e) {
            throw new PersonneInconnueException(texte); //on passe le nom de la personne inconnue
        }
    }
}
