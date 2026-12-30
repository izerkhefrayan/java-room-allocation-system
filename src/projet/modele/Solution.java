package projet.modele;
import java.util.List;

/**
 * Une solution possible : quelle chambre est donnee a quelle personne.
 * La case i du tableau contient l'indice de la chambre de la personne i.
 */

public class Solution {

    /** solution[i] = indice de la chambre de la personne i */
    private int[] solution;

    /**
     * Cree une solution pas encore remplie (que des 0).
     *
     * @param n nombre de personnes
     */    
    public Solution(int n ){
        solution = new int[n];
    }

    /** @param solution le tableau des chambres deja rempli */
    public Solution(int[] solution){
        this.solution=solution;
    }
    
    /**
     * @param index indice de la personne
     * @return l'indice de la chambre qu'elle a
     */
    public int getChambreAttribuee(int index) {
        return solution[index];
    }

    /**
     * Echange les chambres de deux personnes.
     *
     * @param premierIndex  indice de la premiere personne
     * @param deuxiemeIndex indice de la deuxieme personne
     */
    public void echangerChambres(int premierIndex, int deuxiemeIndex) {
        int chambre = solution[premierIndex];
        solution[premierIndex] = solution[deuxiemeIndex];
        solution[deuxiemeIndex] = chambre;
    }

    /**
     * Calcule le cout de la solution, c'est a dire le nombre de personnes jalouses.
     * Pour chaque personne on parcourt les chambres qu'elle prefere a la sienne : si une
     * de ces chambres est chez quelqu'un qu'elle deteste, elle est jalouse. Elle compte
     * pour 1 meme si elle est jalouse de plusieurs personnes.
     *
     * @param groupe le groupe (pour les preferences et les relations)
     * @return le nombre de personnes jalouses
     * @throws IllegalArgumentException si une chambre n'est attribuee a personne
     */
    public int calculerCout(Groupe groupe) throws IllegalArgumentException{
    List<Personne> personnes=groupe.getPersonnes ();
    int cout=0;
    int i;
    boolean nontrouve=true;
    for(int j = 0; j < personnes.size(); j++){
        Personne personne = personnes.get(j);   // j = indice de la personne
        i=0;
        nontrouve=true; 
        while(i<personnes.size() && nontrouve){
            if(solution[j]==personne.getPreferences()[i]){
                nontrouve=false;
            }else{
                int indice=trouverPosition(personne.getPreferences()[i]);
                if(groupe.estJaloux(indice,j)){ 
                    cout++;
                    nontrouve=false;
                }
            }
            i++;
        }       
    }
    return cout;

    }

    /**
     * Cherche qui a une chambre.
     *
     * @param x indice de la chambre
     * @return l'indice de la personne qui l'a, ou -1 si personne ne l'a
     */
    private int trouverPosition(int x){
        for (int i = 0; i < solution.length; i++){
            if (solution[i] == x){
                return i; // Retourne l'indice si trouvé
            }
        }
        return -1; // Retourne -1 si l'élément n'est pas présent dans le tableau
    }
    

    /**
     * Affichage au format demande, une personne par ligne : A:1
     *
     * @param g le groupe, pour recuperer les noms
     * @return le texte a afficher
     */  
    public String afficher(Groupe g) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < solution.length; i++) {
            sb.append(g.getPersonne(i).getNom())
            .append(":")
            .append(g.getChambre(solution[i]))
            .append("\n");
        }
        return sb.toString();
    }
    
    /**
     * Affiche la solution avec les numeros au lieu des noms, moins lisible que
     * afficher mais pas besoin du groupe.
     *
     * @return le texte a afficher
     */
    public String toString() {
        StringBuilder sb = new StringBuilder("la solution est : \n");
        for (int i = 0; i < solution.length; i++) {
            sb.append("Attribution de la chambre ").append(solution[i])
            .append(" a la personne numero ").append(i + 1).append("\n");
        }
        return sb.toString();
    }
}
