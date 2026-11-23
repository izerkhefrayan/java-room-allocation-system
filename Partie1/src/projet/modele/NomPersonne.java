package projet.modele;
import projet.exceptions.PersonneInconnueException;

public enum NomPersonne {
    A,B,C,D,E,F,G,H,I,J,K,L,M,N,O,P,Q,R,S,T,U,V,W,X,Y,Z;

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
