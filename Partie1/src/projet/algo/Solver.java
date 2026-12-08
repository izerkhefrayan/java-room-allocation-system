package projet.algo;
import java.util.List;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

/**
 * C'est une classe utilitaire permettant de representer les algorithmes d'attribution de chambre .
 * Solver
 */

public class Solver {
    /**
     * Algorithme naif d'attribution de chambre , parcours la liste de person e d'une maniere sequentielle et attribut a chaque personne sa preference la plus haute encore disponible
     * 
     * @param personnes Liste de personnes voulant une chambre 
     * @return Retourne la solution du probleme
     * @see Solution  
     * @throws PersonneSansPreferenceException dans le cas ou une personne n'as pas encore saisie ses preferences
     */
    public static Solution SolutionNaive(List<Personne> personnes) throws PersonneSansPreferenceException{
        int[] solution = new int[personnes.size()];
        int n= solution.length;
        //une personne n'ayant pas recu de chambre a sa case initialisée a -1 (valeurs des chambres toujour positive strictement)
        for(int i=0;i<n;i++) solution[i]=-1;

        for(int i=0;i<n;i++){ 
            //pour chaque personne 
            //on choisie la premiere preference de la personne qui ne figure pas deja dans la solution (qui n'as pas ete attribuée a une autre personne)
            if(!personnes.get(i).estComplete()) throw new PersonneSansPreferenceException();
            for(int j=0;j<n;j++){
                if(!estDansTab(personnes.get(i).getPreferences()[j],solution)){
                    solution[i]=personnes.get(i).getPreferences()[j];
                    break;
                }
            }

        }

        return new Solution(solution);

    }

    /**
     * verifie si une valeur entiere est dans mon tableau d'entiers 
     * utile pour verifier si la preference dune personne est deja dans la solution
     * 
     * @param pref la preference d'une personne 
     * @param solution le tableau qui represente la solution qui est en cours de construction  
     * @returnsi si present retourne true , sinon false 
     */ 
    private static boolean estDansTab(int pref,int[] solution ){
        for(int i=0;i<solution.length;i++){
            if(pref==solution[i]) return true ; 
        }

        return false ; 
    }

}
