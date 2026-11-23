package projet.algo;
import java.util.List;

import projet.exceptions.PersonneSansPreferenceException;
import projet.modele.Personne;
import projet.modele.Solution;

public class Solver {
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
                if(!estDansTab(personnes.get(i).getPreference()[j],solution)){
                    solution[i]=personnes.get(i).getPreference()[j];
                    break;
                }
            }

        }

        return new Solution(solution);

    }

    //verifie si une valeur entiere est dans mon tableau d'entiers 
    private static boolean estDansTab(int pref,int[] preferences ){
        for(int i=0;i<preferences.length;i++){
            if(pref==preferences[i]) return true ; 
        }

        return false ; 
    }

}
