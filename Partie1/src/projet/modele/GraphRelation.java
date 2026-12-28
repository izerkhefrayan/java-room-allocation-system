package projet.modele;
import java.util.*;

import projet.exceptions.PersonneInconnueException;
import projet.exceptions.RelationInvalideException;


/**
 * Le graphe des relations "ne s'aiment pas" entre les personnes.
 * Les personnes sont representees par leur indice (0 a n-1).
 * La relation est symetrique : si A deteste B alors B deteste A.
 */

public class GraphRelation {

    /** Pour chaque personne (cle), l'ensemble des personnes qu'elle n'aime pas (valeur). */
    private Map<Integer, Set<Integer>> adjacence ;


    /**
     * Cree un graphe sans aucune relation.
     *
     * @param n nombre de personnes
     */
    public GraphRelation(int n ){
        this.adjacence = new HashMap<>();
        for (int i = 0; i < n; i++) {
            adjacence.put(i, new HashSet<>());
        }
    }
    
    /**
     * Donne toutes les personnes que i n'aime pas.
     *
     * @param i indice de la personne
     * @return les indices de ses voisins dans le graphe (vide si elle n'en a pas)
     * @throws IllegalArgumentException si l'indice i n'existe pas
     */
    public Set<Integer> getVoisins(int i) throws IllegalArgumentException{ 
        if (!adjacence.containsKey(i)) {
            throw new IllegalArgumentException("Personne inconnue (indice " + i + ")");
        }
        return adjacence.get(i);
    }
    

    /**
     * Regarde si deux personnes se detestent.
     *
     * @param i indice de la premiere personne
     * @param j indice de la deuxieme personne
     * @return true si elles se detestent, false sinon
     * @throws IllegalArgumentException si l'indice i n'existe pas
     */
    public boolean estJaloux(int i, int j) throws IllegalArgumentException {
        return getVoisins(i).contains(j);
    }

    /**
     * Ajoute une relation entre i et j, dans les deux sens.
     *
     * @param i indice de la premiere personne
     * @param j indice de la deuxieme personne
     * @throws PersonneInconnueException si i ou j n'existe pas
     * @throws RelationInvalideException si i == j ou si la relation existe deja
     */
    public void ajouterRelation(int i, int j) throws PersonneInconnueException, RelationInvalideException {
        if (!adjacence.containsKey(i)) throw new PersonneInconnueException("indice " + i);
        if (!adjacence.containsKey(j)) throw new PersonneInconnueException("indice " + j);
        if (i == j) {
            throw new RelationInvalideException("une personne ne peut pas se detester elle meme", i, j);
        }
        if (adjacence.get(i).contains(j)) {
            throw new RelationInvalideException("la relation existe deja", i, j);
        }
        adjacence.get(i).add(j);
        adjacence.get(j).add(i);
    }
}
