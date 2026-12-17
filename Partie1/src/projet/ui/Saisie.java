package projet.ui;
import java.util.Scanner;

import projet.exceptions.ChambreIllegalException;
import projet.exceptions.ChambresNonRempliesException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PreferencesInvalidesException;
import projet.exceptions.RelationInvalideException;
import projet.exceptions.SaisieInvalideException;
import projet.exceptions.PersonneException;
import projet.modele.Groupe;
import projet.util.SaisieUtil;
import projet.exceptions.ChambreException;

public class Saisie {
    private Scanner sc;

    public Saisie(Scanner sc){
        this.sc=sc;
    }

    private String lireNom(String type, int numero){
        System.out.println("Saisir le nom de la " + type + " numero " + numero + " : ");
        return SaisieUtil.lirePremierMot(sc);
    }


    public void saisirPreferences(Groupe g) throws ChambresNonRempliesException , PersonneInconnueException ,ChambreIllegalException , PreferencesInvalidesException , SaisieInvalideException{
        int taille=g.getTailleGroupe();
        System.out.println("Saisir une personne suivie de ses preferences (exemple : A 1 2 3) : ");
        String [] mots = SaisieUtil.lireNMots(sc, taille+1);
        String[] chambres = new String[taille];
        for (int i = 0; i < taille; i++) {
            chambres[i]=mots[i+1];
        }
        g.remplirPreferences(mots[0],chambres);
    }


    /**
     * Saisit les noms des chambres jusqu'à en avoir g.getTaille().
     * Redemande le nom si la chambre existe déjà.
     *
     * @param g groupe à remplir
     */
    public void saisirChambres(Groupe g) {
        int i = 0;
        while (i < g.getTailleGroupe()) {
            String nom = lireNom("chambre", i + 1);
            try {
                g.remplirChambres(nom);   // 
                i++;                      // on avance seulement si l'ajout a réussi
            } catch (ChambreException e) {
                System.out.println(e.getMessage());
                System.out.println("Veuillez saisir un autre nom.");
            }
        }
    }

        /**
     * Saisit des relations (deux noms à chaque tour)
     * @param g groupe dans lequel ajouter les relations
     */
    public void saisirRelations(Groupe g) throws PersonneException , RelationInvalideException {
        System.out.println("Saisie des relations entre personnes ");
        System.out.print("Personne 1 : ");
        String nomUn = SaisieUtil.lirePremierMot(sc);
        System.out.print("Personne 2 : ");
        String nomDeux = SaisieUtil.lirePremierMot(sc);

        g.ajouterRelation(nomUn, nomDeux);
        System.out.println("Relation ajoutee entre " + nomUn + " et " + nomDeux + ".");
    }

        /**
     * Saisit les noms des personnes.
     * Redemande le nom si la personne existe déjà.
     *
     * @param g groupe à remplir
     */
    public void saisirPersonnes(Groupe g) {
        int i = 0;
        while (i < g.getTailleGroupe()) {
            String nom = lireNom("personne", i + 1);
            try {
                g.remplirPersonnes(nom);   
                i++;                       // on avance seulement si l'ajout a réussi
            } catch (PersonneException e) {
                System.out.println(e.getMessage());
                System.out.println("Veuillez saisir un autre nom.");
            }
        }
    }


        /**
     * Lit un entier entre min et max, en redemandant tant que la saisie est invalide.
     * @param min borne basse incluse
     * @param max borne haute incluse
     * @return l'entier saisi
     */
    public int lireChoix(int min, int max) {
        System.out.println("Quel est votre choix ? (entier entre (" + min + ") et (" + max + "))");
        int choix = SaisieUtil.lireEntier(sc);
        while (choix < min || choix > max) {
            System.out.println("Votre choix doit etre un entier entre (" + min + ") et (" + max + ")");
            choix = SaisieUtil.lireEntier(sc);
        }
        return choix;
    }


     /**
     * Demande le nombre de personnes, puis les noms des personnes et des chambres,
     * et construit le groupe correspondant (mode manuel).
     * @return le groupe construit
     */
    public Groupe saisirGroupe() {
        System.out.print("Entrer le nombre de personnes presentes dans le groupe : ");
        int n = lireEntier();
        while (n < 1) {
            System.out.print("Nombre invalide. Entrez un nombre superieur ou egal a 1 : ");
            n = lireEntier();
        }
        Groupe groupe = new Groupe(n);
        saisirPersonnes(groupe);
        saisirChambres(groupe);
        return groupe;
    }

        /**
     * Demande un nom de personne et le lit.
     * @param question texte affiché, par exemple "Nom de la premiere personne : "
     * @return le nom saisi
     */
    public String lireNomPersonne(String question) {
        System.out.print(question);
        return SaisieUtil.lirePremierMot(sc);
    }

    public int lireEntier(){
        return SaisieUtil.lireEntier(sc);
    }

    /**
     * Demande un nom (ou un chemin) de fichier et le lit.
     *
     * @param question texte affiche, par exemple "Nom du fichier de sauvegarde : "
     * @return le nom saisi
     * @throws SaisieInvalideException si rien n'a ete saisi
     */
    public String lireNomFichier(String question) throws SaisieInvalideException {
        System.out.print(question);
        return SaisieUtil.lireLigne(sc);
    }

    public boolean lireOuiNon(String question) {
    System.out.print(question + " (o/n) : ");
    while (true) {
        String r = SaisieUtil.lirePremierMot(sc).toLowerCase();
        if (r.equals("o") || r.equals("oui")) return true;
        if (r.equals("n") || r.equals("non")) return false;
        System.out.print("Repondez par o ou n : ");
    }
    }

}
