package projet;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import projet.algo.Solver;
import projet.exceptions.ChambreIllegalException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.exceptions.RelationInvalideException;
import projet.modele.GraphRelation;
import projet.modele.NomPersonne;
import projet.modele.Personne;
import projet.modele.Solution;
import projet.util.SaisieUtil;

public class App {
    private static List<Personne> personnes = new ArrayList<>();
    private static GraphRelation relations;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        initialiserStructures(sc);

        while (true) {
            afficherMenu();
            int choix = SaisieUtil.lireEntier(sc);

            switch (choix) {
                case 1:
                    remplirPreferences(sc);
                    break;
                case 2:
                    saisirRelations(sc);
                    break;
                case 3:
                    if (verifierPreferences()) {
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

    private static void afficherMenu() {
        System.out.println("\n========================================");
        System.out.println("            MENU PRINCIPAL");
        System.out.println("========================================");
        System.out.println("1 - Ajouter les preferences d'une personne");
        System.out.println("2 - Ajouter une relation entre deux personnes");
        System.out.println("3 - Fin");
        System.out.print("Votre choix : ");
    }

    private static void initialiserStructures(Scanner sc) {
        System.out.print("Entrer le nombre de personnes (1 a " + NomPersonne.values().length + ") : ");
        int nombrePersonnes = SaisieUtil.lireEntier(sc);

        while (nombrePersonnes < 1 || nombrePersonnes > NomPersonne.values().length) {
            System.out.print("Nombre invalide. Entrez un nombre entre 1 et "
                    + NomPersonne.values().length + " : ");
            nombrePersonnes = SaisieUtil.lireEntier(sc);
        }

        personnes = new ArrayList<>();
        for (int i = 0; i < nombrePersonnes; i++) {
            personnes.add(new Personne(NomPersonne.values()[i], nombrePersonnes));
        }

        relations = new GraphRelation(personnes, nombrePersonnes);
        System.out.println("Structures initialisees pour " + nombrePersonnes + " personnes.");
    }

    private static void remplirPreferences(Scanner sc) {
        System.out.print("Nom de la personne (A, B, C, ...) : ");
        String nomSaisi = SaisieUtil.lirePremierMot(sc).toUpperCase();
        NomPersonne nom;

        try {
            nom = NomPersonne.personneValide(nomSaisi, personnes.size());
        } catch (PersonneInconnueException e) {
            System.out.println(e.getMessage());
            return;
        }
        boolean erreur = false;
        int j=0;
        while(!erreur){
            try{
                personnes.get(nom.ordinal()).remplirePreference(sc,j);
                erreur=true;

            }catch(ChambreIllegalException e){
                System.out.println(e.getMessage());
                System.out.println("veillez refaire votre saisie ");
                j=e.getIndiceArret();
                
            }

        }
        
    }

    private static void saisirRelations(Scanner sc) {
        System.out.println("Saisie des relations entre personnes.");
        System.out.println("Entrez deux noms de personnes: celui de la premier personne (ex. A) puis celui de la deuxieme personne (ex. B) puis appuyez sur Entree.");
        System.out.println("Entrez 0 pour terminer la saisie.");

        while (true) {
            System.out.print("Personne 1 : ");
            String premierePersonne = SaisieUtil.lirePremierMot(sc);

            if (premierePersonne.equalsIgnoreCase("0")) {
                break;
            }

            System.out.print("Personne 2 : ");
            String deuxiemePersonne = SaisieUtil.lirePremierMot(sc);

            if (deuxiemePersonne.equalsIgnoreCase("0")) {
                break;
            }

            String premiereMajuscule = premierePersonne.toUpperCase();
            String deuxiemeMajuscule = deuxiemePersonne.toUpperCase();
            try{
                relations.ajouterRelation(premiereMajuscule, deuxiemeMajuscule);
                System.out.println("Relation ajoutee entre " + premiereMajuscule + " et "
                    + deuxiemeMajuscule + ".");
            }catch(PersonneInconnueException e){
                System.out.println(e.getMessage());
                continue;
            }catch(RelationInvalideException e){
                System.out.println(e.getMessage());
                continue;
            }
        }
    }


    private static boolean verifierPreferences() {
        List<String> personnesAvecProbleme = new ArrayList<>();

        for (Personne personne : personnes) {
            int[] preferences = personne.getPreference();
            boolean[] dejaSaisie = new boolean[personnes.size() + 1];
            boolean auMoinsUnePreference = false;
            boolean complete = true;

            for (int preference : preferences) {
                if (preference != -1) {
                    auMoinsUnePreference = true;
                }

                if (preference < 1 || preference > personnes.size()
                        || dejaSaisie[preference]) {
                    complete = false;
                } else {
                    dejaSaisie[preference] = true;
                }
            }

            if (!complete) {
                String etat = auMoinsUnePreference ? "incompletes ou invalides" : "absentes";
                personnesAvecProbleme.add(personne.getNom() + " (" + etat + ")");
            }
        }

        if (personnesAvecProbleme.isEmpty()) {
            System.out.println("Verification terminee : chaque personne possede une liste complete de preferences.");
            return true;
        } else {
            System.out.println("Probleme de preferences pour : "
                    + String.join(", ", personnesAvecProbleme) + ".");
            System.out.println("Veuillez completer les preferences avant de terminer.");
            return false;
        }
    }

    private static void lancerMenuAffectation(Scanner sc, Solution solution) {
        System.out.println("\nPremiere solution naive :");
        System.out.println(solution);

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
                    System.out.println(solution);
                    break;
                case 2:
                    try {
                        System.out.println("Nombre de personnes jalouses : "
                        + solution.calculerCout(relations));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Erreur : "+ e.getMessage());
                    }
                    System.out.println(solution);
                    break;
                case 3:
                    System.out.println("Fin du programme.");
                    return;
                default:
                    System.out.println("Choix incorrect. Veuillez choisir 1, 2 ou 3.");
            }
        }
    }

    private static void echangerChambres(Scanner sc, Solution solution) {
        System.out.print("Nom de la premiere personne : ");
        String premierNom = SaisieUtil.lirePremierMot(sc);
        NomPersonne nomUn=null;
        NomPersonne nomDeux=null;
        try{
            nomUn=NomPersonne.personneValide(premierNom, personnes.size());
        }catch(PersonneInconnueException e){
            System.out.println(e.getMessage());
            return;
        }
        System.out.print("Nom de la deuxieme personne : ");
        String deuxiemeNom = SaisieUtil.lirePremierMot(sc);
        try{
            nomDeux=NomPersonne.personneValide(deuxiemeNom, personnes.size());
        }catch(PersonneInconnueException e){
            System.out.println(e.getMessage());
            return ; 
        }

        int premierIndex = nomUn.ordinal();
        int deuxiemeIndex = nomDeux.ordinal();
        solution.echangerChambres(premierIndex, deuxiemeIndex);
    }
}