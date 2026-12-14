package projet.modele;
import java.util.*;

import projet.exceptions.PersonneInconnueException;
import projet.exceptions.RelationInvalideException;

/** GraphRelation : modelise les personnes qui sont en relation 
 * deux personne A et B sont en relation si et seulement si A deteste B et B deteste A (symetrie) */

public class GraphRelation {

    /** List de personne : contient touts les objets personnes cree
    *  Map pour chaque personne du groupe (Cle) associe une liste de personnes dont elle est en relation (valeurs)
    */
    private Map<Integer, Set<Integer>> adjacence ;


    // un fichier qui contient un doublon dans le nom (meme si c est deux perosnne differente) pose probleme le programme doit immediatement s'arrete!!!!!
    // donc un doublon detecter on leve une excpetion qui sera propager pour etre traiter dans le main!!
    public GraphRelation(int n ){
        this.adjacence = new HashMap<>();
        for (int i = 0; i < n; i++) {
            adjacence.put(i, new HashSet<>());
        }
    }
    
    public Set<Integer> getVoisins(int i) throws IllegalArgumentException{ 
        if (!adjacence.containsKey(i)) {
            throw new IllegalArgumentException("Personne inconnue (indice " + i + ")");
        }
        return adjacence.get(i);
    }
    

    /** deux personnes si elles se detestent (sont en relation) {vrai,faux}
     * @param i personne 1
     * @param j personne 2
     * @return boolean {vrai,faux}
     * @throws IllegalArgumentException si personne 1 ou personne 2 n'existe pas ca leve une exception
     */ 
    public boolean estJaloux(int i, int j) throws IllegalArgumentException {
        return getVoisins(i).contains(j);
    }

   /**
     * Ajoute une relation symetrique entre les personnes d'indices i et j.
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
