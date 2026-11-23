package projet.modele;
import java.util.*;

import projet.exceptions.PersonneInconnueException;
import projet.exceptions.RelationInvalideException;

public class GraphRelation {
    private List<Personne> personnes ;//
    private Map<Integer, Set<Integer>> adjacence = new HashMap<>();// avant on a utilise ca :private int[][] matriceAdjacence ;
    //finalement la hashmap (set) c est plus pratique car c est une strucutre de donne prete et en plus on utilise set l'acces O(1)
    
    public GraphRelation(List<Personne> personnes, int n) {
        this.personnes = personnes;
        for (int i = 0; i < n; i++) {
            adjacence.put(i, new HashSet<>()); //hashet implement set 
        }
    }
    //2eme constructeur 
    public GraphRelation(int n) {
        this(new ArrayList<>(), n);
    }

    public List<Personne> getPersonnes(){
        return this.personnes;
    }

    // est ce que j est dans la liste d'ennemi de i  {vrai, faux}
    //Exception peut etre leve 
    public boolean estJaloux(int i, int j) throws IllegalArgumentException {
        if (!adjacence.containsKey(i)) {
            throw new IllegalArgumentException("Personne inconnue (indice " + i + ")");
        }
        return adjacence.get(i).contains(j);
    }

   public void ajouterRelation(String a, String b) throws PersonneInconnueException, RelationInvalideException {
    int i = NomPersonne.personneValide(a, adjacence.size()).ordinal();
    int j = NomPersonne.personneValide(b, adjacence.size()).ordinal();
    if (i == j){
        throw new RelationInvalideException("une personne ne peux pas se detester elle meme");
    }; // personne en relation avec elle meme
    adjacence.get(i).add(j);
    adjacence.get(j).add(i);
    //symetrie de la relation
    }

    public Set<Integer> getVoisins(int i) { //on recup la liste des personne que i n aime pas directement 
        return adjacence.getOrDefault(i, Collections.emptySet());
    }

    

}
