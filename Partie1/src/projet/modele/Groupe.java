package projet.modele;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import projet.exceptions.ChambreIllegalException;
import projet.exceptions.PersonneInconnueException;

public class Groupe {

    private List<Personne> personnes ;
    private Map<String, Integer> nomPersonneIndice;
    private GraphRelation graphe;
    private List<Chambre> chambres;
    private Map<Chambre,Integer> nomChambreIndice;


    public Groupe(List<Personne> personnes , List<Chambre> chambres){
        this.personnes= personnes;
        this.chambres=chambres;
        this.graphe = new GraphRelation();
        this.nomPersonneIndice= new HashMap<>();
        this.nomChambreIndice= new HashMap<>();

        for(int i=0 ; i<personnes.size() ; i++ ){
            nomPersonneIndice.put(personnes.get(i).getNom(),i);
        }

        for(int i=0 ; i<chambres.size() ; i++ ){
            nomPersonneIndice.put(chambres.get(i).getNom(),i);
        }

    }
    

    /**recup le numero de la personne a partir de son nom
     * 
     * @param nom 
     * @return
     */
    public int getIndiceAPartirDeNomPersonne(String nom) throws PersonneInconnueException{
        Integer i = nomPersonneIndice.get(nom);
        if (i==null) throw new PersonneInconnueException(nom);
        return i ; 
    }

    public int getIndiceAPartirDeNomChambre(String nom) throws ChambreIllegalException{
        Integer i = nomPersonneIndice.get(nom);
        if (i==null) throw new ChambreIllegalException("la chambre "+nom+" n'existe pas");
        return i ; 
    }

    public boolean estJaloux(int i , int j) throws IllegalArgumentException{
        return graphe.estJaloux(i,j);
    }


    public List<Personne> getPersonnes() {
        return this.personnes;
    }

    public void setPersonnes(List<Personne> personnes) {
        this.personnes = personnes;
    }

    public GraphRelation getGraphe() {
        return this.graphe;
    }

    public void setGraphe(GraphRelation graphe) {
        this.graphe = graphe;
    }

    public List<Chambre> getChambres() {
        return this.chambres;
    }

    public Chambre getChambre(int i ){
        return chambres.get(i);
    }

    public void setChambres(List<Chambre> chambres) {
        this.chambres = chambres;
    }

    public Map<String, Integer> getNomPersonneIndice() {
        return this.nomPersonneIndice;
    }

    public void setNomPersonneIndice(Map<String, Integer> nomPersonneIndice) {
        this.nomPersonneIndice = nomPersonneIndice;
    }

    public Map<Chambre, Integer> getNomChambreIndice() {
        return this.nomChambreIndice;
    }

    public void setNomChambreIndice(Map<Chambre, Integer> nomChambreIndice) {
        this.nomChambreIndice = nomChambreIndice;
    } 

    public Personne getPersonne(int i ){
        return personnes.get(i);
    }

    
}
