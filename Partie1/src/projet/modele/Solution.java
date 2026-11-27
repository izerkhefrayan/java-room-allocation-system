package projet.modele;
import java.util.List;

/** Classe solution : c'est une classe qui contient une solution
 * possible a chaque preference de distribution de chambre 
 * elle contient un tableau de taille n(le nombre de personne)
 * premiere case->chambre attribue a la premiere personne
 * deuxieme case ->chambre attribue a la deuxieme personne ....
 * un objet Solution = une solution possible */


public class Solution {

    private int[] solution;

    public Solution(int n ){
        solution = new int[n];
    }

    public Solution(int[] solution){
        this.solution=solution;
    }
    /** return la chambre attribue a la personne numero : index+1 */
    public int getChambreAttribuee(int index) {
        return solution[index];
    }

    public void echangerChambres(int premierIndex, int deuxiemeIndex) {
        int chambre = solution[premierIndex];
        solution[premierIndex] = solution[deuxiemeIndex];
        solution[deuxiemeIndex] = chambre;
    }

    /** le cout n'est pas incremente si la personne a obtenu ca chambre prefere
    * le cout n'est pas incremente si sa chambre preferee n'est pas donné a la personne dont elle est jalouse
    * le cout est incremente une fois seulement si la personne n a pas obtenu sa chambre preferee mais elle a ete donné
    * a la personne dont elle est jalosue
    * @throws IllegalArgumentException estJaloux souleve une erreur si les indices passé en parametre reference pas des personnes existantes 
    * @param graphe prend un graphe qui modelise les personnes qui se detestent entre elles
    * @see Personne
    * @see GraphRelation  */
    public int calculerCout(GraphRelation graphe) throws IllegalArgumentException{
    List<Personne> personnes=graphe.getPersonnes ();
    int cout=0;
    int j;
    int i;
    boolean nontrouve=true;
    for(Personne personne: personnes){
        j=personne.getNomPersonne().ordinal(); //recup le numero de la personne ;
        i=0;
        nontrouve=true; 
        while(i<personnes.size() && nontrouve){
            if(solution[j]==personne.getPereferences()[i]){
                nontrouve=false;
            }else{
                int indice=trouverPosition(personne.getPereferences()[i]);
                if(graphe.estJaloux(indice,j)){ 
                    cout++;
                    nontrouve=false;
                }
            }
            i++;
        }       
    }
    return cout;

    }

    private int trouverPosition(int x){
        for (int i = 0; i < solution.length; i++){
            if (solution[i] == x){
                return i; // Retourne l'indice si trouvé
            }
        }
        return -1; // Retourne -1 si l'élément n'est pas présent dans le tableau
    }
    

    public String toString(){
        StringBuffer buffer= new StringBuffer();
        buffer.append("la solution est : \n");

        for(int i=0;i<solution.length;i++){
            buffer.append("Attribution de la chambre "+solution[i]+" a la personne "+NomPersonne.values()[i].toString()+"\n");
        }

        return buffer.toString();
    }



}
