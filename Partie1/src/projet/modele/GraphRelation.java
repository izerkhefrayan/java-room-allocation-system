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
    public GraphRelation(){
        this.adjacence = new HashMap<>();
    }
    
    public Set<Integer> getVoisins(int i) { 
        return adjacence.getOrDefault(i, Collections.emptySet());
    }
    

    /** deux personnes si elles se detestent (sont en relation) {vrai,faux}
     * @param i personne 1
     * @param j personne 2
     * @return boolean {vrai,faux}
     * @throws IllegalArgumentException si personne 1 ou personne 2 n'existe pas ca leve une exception
     */ 
    public boolean estJaloux(int i, int j) throws IllegalArgumentException {
        if (!adjacence.containsKey(i)) {
            throw new IllegalArgumentException("Personne inconnue (indice " + i + ")");
        }
        return adjacence.get(i).contains(j);
    }

   /**
    * rajoute une relation dans le graphe de relation entre deux personnes 
    * @param a String nom de la personne 1
    * @param b String nom de la personne 2
    * @throws PersonneInconnueException mettre en relation une personne qui n'existe pas 
    * @throws RelationInvalideException ajoute une relation illegal : ajouter une relation entre une personne et elle meme
    */ 
   public void ajouterRelation(int i , int j ) throws PersonneInconnueException, RelationInvalideException {
    if (i == j){
        throw new RelationInvalideException("une personne ne peux pas se detester elle meme",i,j);
    }
    if (adjacence.get(i).contains(j)) {
        throw new RelationInvalideException("la relation exsite deja ",i,j);
    }
    /*symetrie de la relation*/
    adjacence.get(i).add(j);
    adjacence.get(j).add(i);
   }
    

}
