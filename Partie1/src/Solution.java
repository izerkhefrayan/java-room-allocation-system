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

    //version de Amir 
    /*
    public int nombrePersonnesJalouses(List<Personne> personnes) {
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
