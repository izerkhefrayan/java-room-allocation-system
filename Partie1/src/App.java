import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        List<Personne> personnes = new ArrayList<Personne>();
        Scanner sc = new Scanner(System.in);

        Personne A = new Personne(NomPersonne.A, 3);
        Personne B = new Personne(NomPersonne.B, 3);
        Personne C = new Personne(NomPersonne.C, 3);

        A.remplirePreference(sc);
        personnes.add(A);
        B.remplirePreference(sc);
        personnes.add(B);
        C.remplirePreference(sc);
        personnes.add(C);

        Solution solution = Solver.SolutionNaive(personnes);
        System.out.println(solution);
        sc.close();
    }

    //classe main qui contiendra les menus 

    //Menue 1 
    //etape 1 nombres de personnes et creation des structures 
    //etape 2 remplissage des preferences de chaque perseonne 
    //epate 3 remplissage et modification de la matrice d'adjacence (les relations entre les personnes )

    //etape trouver une solution valide 
    
}
    
    
