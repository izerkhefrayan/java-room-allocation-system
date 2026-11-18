import java.util.List;

public class Solution {
    private int[] solution;

    public Solution(int n ){
        solution = new int[n];
    }

    public Solution(int[] solution){
        this.solution=solution;
    }
 
    public int getChambreAttribuee(int index) {
        return solution[index];
    }

    public void echangerChambres(int premierIndex, int deuxiemeIndex) {
        int chambre = solution[premierIndex];
        solution[premierIndex] = solution[deuxiemeIndex];
        solution[deuxiemeIndex] = chambre;
    }


    public int calculerCout(GraphRelation graphe) throws IllegalArgumentException{
        /*le cout n'est pas incremente si la personne a obtenu ca chambre prefere */
    // le cout n'est pas incremente si sa chambre preferee n'est pas donné a la personne dont elle est jalouse//
    //le cout est incremente si la personne n a pas obtenu sa chambre preferee mais elle a ete donné a la personne dont elle est jalosue //
    List<Personne> personnes=graphe.getPersonnes ();
    int cout=0;
    int j;
    int i;
    boolean nontrouve=true;
    for(Personne personne: personnes){
        j=personne.getNomPersonne().ordinal();//recup le numero de la personne ;
        i=0;
        nontrouve=true; 
        while(i<personnes.size() && nontrouve){
            if(solution[j]==personne.getPereferences()[i]){
                nontrouve=false;
            }else{
                int indice=trouverPosition(personne.getPereferences()[i]);
                if(graphe.estJaloux(indice,j)){ //matrice symetrique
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
    

    /*public int nombrePersonnesJalouses(List<Personne> personnes) {
        /*
        int nombreJalouses = 0;

        for (int i = 0; i < personnes.size(); i++) {
            int[] preferences = personnes.get(i).getPreference();
            int rangDeSaChambre = -1;

            for (int rang = 0; rang < preferences.length; rang++) {
                if (preferences[rang] == solution[i]) {
                    rangDeSaChambre = rang;
                    break;
                }
            }

            boolean jalouse = false;
            for (int rang = 0; rang < rangDeSaChambre && !jalouse; rang++) {
                for (int j = 0; j < personnes.size(); j++) {
                    if (i != j && preferences[rang] == solution[j]) {
                        jalouse = true;
                        break;
                    }
                }
            }

            if (jalouse) {
                nombreJalouses++;
            }
        }
        
        return nombreJalouses;
        
    }
*/


    public String toString(){
        StringBuffer buffer= new StringBuffer();
        buffer.append("la solution est : \n");

        for(int i=0;i<solution.length;i++){
            buffer.append("Attribution de la chambre "+solution[i]+" a la personne "+NomPersonne.values()[i].toString()+"\n");
        }

        return buffer.toString();
    }



}
