package projet;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import projet.algo.Solver;
import projet.exceptions.ChambreIllegalException;
import projet.exceptions.PersonneDoublonException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.exceptions.RelationInvalideException;
import projet.modele.GraphRelation;
import projet.modele.Personne;
import projet.modele.Solution;
import projet.util.SaisieUtil;
import projet.modele.Groupe;

/**
 * Point d'entré du porgramme et distribution des chambres
 * deroulement du programme
 * -> choix du nombre de personnes
 * -> choix des relations d'attribution entre personnes
 * -> affichage d'une solution 
 * -> possibilté de changement de la solution proposée 
 * -> calcule de cout pour chaque solution proposée
 */

public class App {

    /** 
     * creation d'une liste vide de personnes
     * creation d'un graphe pour modeliser les relations
     */
    private static Groupe groupe;
    /**
     * lancemeent du programme
     * @param args le programme a ce stade n'utilise pas les arguements de la ligne de commande
     */
    public static void main(String[] args) {

        //Scanner utilisé pour lire la saisie de l'utilisateur dans le clavier 
        Scanner sc = new Scanner(System.in);

        initialiserStructures(sc);

        while (true) {
            afficherMenu();
            int choix = SaisieUtil.lireEntier(sc);

            switch (choix) {
                case 1:
                    try{
                        groupe.remplirPreferences(sc);
                    }catch(PersonneInconnueException e){
                        System.out.println(e.getMessage());
                    }
                    break;
                case 2:
                    groupe.saisirRelations(sc);
                    break;
                case 3:
                    if (groupe.verifierPreferences() && remplirChambres()) {
                    try{
                        Solution solution= Solver.SolutionNaive(personnes);
                        lancerMenuAffectation(sc, solution);
                        sc.close();
                        return;                        
                    }catch(PersonneSansPreferenceException e){
                        System.out.println(e.getMessage());
                    }

                    }
                    break;
                default:
                    System.out.println("Choix invalide. Veuillez reessayer.");
            }
        }
    }

    /**
     * Affiche le menu principale dans le terminal de saisie
     */
    private static void afficherMenu() {
        System.out.println("\n========================================");
        System.out.println("            MENU PRINCIPAL");
        System.out.println("========================================");
        System.out.println("1 - Ajouter les preferences d'une personne");
        System.out.println("2 - Ajouter une relation entre deux personnes");
        System.out.println("3 - Fin");
        System.out.print("Votre choix : ");
    }

    /**
     * Demande a l'utilisateur de saisir le nombre de personnes
     * Verifie la saisie 
     * Cree et initialise des objets de la classe Personne
     * Cree et initalise un objet de la classe GraphRelation
     * @param sc lire les saisies de l'utilisateur 
     * @see Personne
     * @see GraphRelation
     */
    private static void initialiserStructures(Scanner sc) {
        System.out.print("Entrer le nombre de personnes presente dans le groupe: ");
        int nombrePersonnes = SaisieUtil.lireEntier(sc);
        while (nombrePersonnes < 1) {
            System.out.print("Nombre invalide. Entrez un nombre superieur ou egal a 1 : ");
            nombrePersonnes = SaisieUtil.lireEntier(sc);
        }

        personnes = new ArrayList<>();
        for (int i = 0; i < nombrePersonnes; i++) {
            System.out.println("Saisir le nom de la personne numero: " + (i + 1));
            String nom=SaisieUtil.lirePremierMot(sc);
            personnes.add(new Personne(nom, nombrePersonnes));
        }
        //une fois notre liste construire si elle conteint une doublon une excpeiton
        //va etre levee on recuper l indice j du doublon, on corrige dans personnes
        //on construit un nouveux graphe jusqu'a ce que il y ai plus de doublon
        //le seul probleme ici c est que on cree a chaque erreur un nouveux graphe !!!
        
        boolean pasDoublon = false;
        while (!pasDoublon) {
            try {
                relations = new GraphRelation(personnes);
                pasDoublon = true;
            } catch (PersonneDoublonException e) {
                System.out.println(e.getMessage());
                int j = e.getIndice(); //l'indice du premier doublon detect
                System.out.println("Veuillez ressaisir le nom de la personne numero " + (j + 1));
                String nom=SaisieUtil.lirePremierMot(sc);
                personnes.set(j, new Personne(nom, nombrePersonnes));
                //on remodifer la personne i dans la liste vu que c'est un doublon 
            }
        }
        System.out.println("Structures initialisees pour " + nombrePersonnes + " personnes.");
    }

    /**
     * Affiche une solution d'affectation de chambres calculer par l'algorithme solutionNaive de la classe Solver
     * possibilité d'afficher le cout pour chaque solution propose (le cout etant le nombre de personnes jalouses)
     * possibilité de permuter l'attribution de deux chambres a deux personnes   
     * @param sc lire les saisies au clavier
     * @param solution la solution de depart qui peut etre modifier par les echanges et permutations d'affectation
     * @see Solver
     */
    private static void lancerMenuAffectation(Scanner sc, Solution solution) {
        System.out.println("\nPremiere solution naive :");
        System.out.println(solution.afficher(groupe));

        while (true) {
            System.out.println("\n========================================");
            System.out.println("          MENU D'AFFECTATION");
            System.out.println("========================================");
            System.out.println("1 - Echanger les chambres de deux personnes");
            System.out.println("2 - Afficher le nombre de personnes jalouses");
            System.out.println("3 - Fin");
            System.out.print("Votre choix : ");

            int choix = SaisieUtil.lireEntier(sc);
            switch (choix) {
                case 1:
                    echangerChambres(sc, solution);
                    System.out.println(solution.afficher(groupe));
                    break;
                case 2:
                    try {
                        System.out.println("Nombre de personnes jalouses : "
                        + solution.calculerCout(groupe));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Erreur : "+ e.getMessage());
                    }
                    System.out.println(solution.afficher(groupe));
                    break;
                case 3:
                    System.out.println("Fin du programme.");
                    return;
                default:
                    System.out.println("Choix incorrect. Veuillez choisir 1, 2 ou 3.");
            }
        }
    }


    /**
     * Interface pour demander le nom de deux personnes et changer leurs chambres 
     * en passant par la methode echangerChambre de la classe Solution 
     * @param sc lire les saisies au clavier
     * @param solution la solution sur laquelles les chambres seront echangées
     * @see Solution
     */
    private static void echangerChambres(Scanner sc, Solution solution) {
        System.out.print("Nom de la premiere personne : ");
        String premierNom = SaisieUtil.lirePremierMot(sc);
        int indiceUn;
        /* une Exception PeronneInconnueException est capturée et traitée
        si la personne dont on veut lui changer de chambre n'existe pas ou inconnue */
        try{
            indiceUn=groupe.getIndiceAPartirDeNomPersonne(premierNom);
        }catch(PersonneInconnueException e){
            System.out.println(e.getMessage());
            return;
        }
        System.out.print("Nom de la deuxieme personne : ");
        String deuxiemeNom = SaisieUtil.lirePremierMot(sc);
        int indiceDeux;
        try{
            indiceDeux=groupe.getIndiceAPartirDeNomPersonne(deuxiemeNom);
        }catch(PersonneInconnueException e){
            System.out.println(e.getMessage());
            return ; 
        }
        solution.echangerChambres(indiceDeux, indiceUn);
    }
}