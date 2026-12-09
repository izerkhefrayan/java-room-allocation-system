package projet.modele;
import java.util.*;

import projet.exceptions.PersonneInconnueException;
import projet.exceptions.RelationInvalideException;
import projet.exceptions.PersonneDoublonException;

/** GraphRelation : modelise les personnes qui sont en relation 
 * deux personne A et B sont en relation si et seulement si A deteste B et B deteste A (symetrie) */

public class GraphRelation {

    /** List de personne : contient touts les objets personnes cree
    *  Map pour chaque personne du groupe (Cle) associe une liste de personnes dont elle est en relation (valeurs)
    */
    private List<Personne> personnes ;//
    private Map<Integer, Set<Integer>> adjacence = new HashMap<>();
    private Map<String, Integer> nomIndice=new HashMap<>();
    
    // un fichier qui contient un doublon dans le nom (meme si c est deux perosnne differente) pose probleme le programme doit immediatement s'arrete!!!!!
    // donc un doublon detecter on leve une excpetion qui sera propager pour etre traiter dans le main!!
    public GraphRelation(List<Personne> personnes) throws PersonneDoublonException{
        this.personnes = personnes;
        for (int i = 0; i < personnes.size(); i++) {
            String nom=personnes.get(i).getNom();
            if(nomIndice.put(nom,i)!=null){ //on mets le nom  , la map renvoi null si le nom n est pas deja present sinon l indice écrasé
                throw new PersonneDoublonException(nom,i);
                //i correspond au doublon (pas le premier mais le deuxieme)
            }
            adjacence.put(i, new HashSet<>());
        }
    }

    public List<Personne> getPersonnes(){
        return this.personnes;
    }

    public Personne getPersonne(int i ){
        return personnes.get(i);
    }

    //A supprimer en cas de nom besoin car il expose la hashmap et empeche l'encapsulation 
    public Map<String,Integer> getNomIndice(){ 
        return this.nomIndice;
    }
    
    /**recup le numero de la personne a partir de son nom
     * 
     * @param nom 
     * @return
     */
    public int getIndiceAPartirDeNom(String nom) throws PersonneInconnueException{
        Integer i = nomIndice.get(nom);
        if (i==null) throw new PersonneInconnueException(nom);
        return i ; 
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
   public void ajouterRelation(String nomUn, String nomDeux) throws PersonneInconnueException, RelationInvalideException {
    int i = getIndiceAPartirDeNom(nomUn);
    int j = getIndiceAPartirDeNom(nomDeux);
    if (i == j){
        throw new RelationInvalideException("une personne ne peux pas se detester elle meme");
    }
    if (adjacence.get(i).contains(j)) {
        throw new RelationInvalideException("la relation entre " + nomUn + " et " + nomDeux + " existe deja");
    }
    /*symetrie de la relation*/
    adjacence.get(i).add(j);
    adjacence.get(j).add(i);
    }
    

}
