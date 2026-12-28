package projet.ui;
import java.util.Scanner;

import projet.exceptions.ChambreIllegalException;
import projet.exceptions.ChambresNonRempliesException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PersonnePreferanceDejaDonneeException;
import projet.exceptions.PreferencesInvalidesException;
import projet.exceptions.RelationInvalideException;
import projet.exceptions.SaisieInvalideException;
import projet.exceptions.PersonneException;
import projet.modele.Groupe;
import projet.util.SaisieUtil;
import projet.exceptions.ChambreException;

/**
 * Tout ce qui se passe au clavier : on pose les questions et on lit les reponses.
 * Les autres classes passent par ici, comme ca le modele ne touche jamais au Scanner.
 */
public class Saisie {
    /** le scanner sur le clavier, on utilise le meme partout */
    private Scanner sc;

    /** @param sc le scanner cree dans App */
    public Saisie(Scanner sc){
        this.sc=sc;
    }

    /**
     * Lit une ligne du type "A 1 2 3" et enregistre les preferences de la personne.
     * Si elle en a deja, on ne les remplace pas : l'exception garde ce qui a ete tape et
     * c'est le menu qui demande quoi faire.
     *
     * @param g le groupe a remplir
     * @throws ChambresNonRempliesException si les chambres du groupe ne sont pas encore creees
     * @throws PersonneInconnueException si la personne n'existe pas
     * @throws ChambreIllegalException si une chambre n'existe pas ou est donnee deux fois
     * @throws PreferencesInvalidesException si il n'y a pas le bon nombre de chambres
     * @throws SaisieInvalideException si il n'y a pas le bon nombre de mots sur la ligne
     * @throws PersonnePreferanceDejaDonneeException si la personne a deja ses preferences
     */
    public void saisirPreferences(Groupe g) throws ChambresNonRempliesException, PersonneInconnueException,
            ChambreIllegalException, PreferencesInvalidesException, SaisieInvalideException,
            PersonnePreferanceDejaDonneeException {
        int taille = g.getTailleGroupe();
        System.out.println("Saisir une personne suivie de ses preferences (exemple : A 1 2 3) : ");
        String[] mots = SaisieUtil.lireNMots(sc, taille + 1);
        String[] chambres = new String[taille];
        for (int i = 0; i < taille; i++) {
            chambres[i] = mots[i + 1];
        }

    int indice = g.getIndiceAPartirDeNomPersonne(mots[0]);
    if (g.getPersonne(indice).estComplete()) {
        throw new PersonnePreferanceDejaDonneeException(mots[0], chambres);
    }
    g.remplirPreferences(mots[0], chambres);
    }
    /**
     * Demande le nombre de personnes et recommence tant que ce n'est pas entre 1 et 26.
     *
     * @return le nombre de personnes
     */
    public int saisirNombrePersonnes() {
        int max = Groupe.NB_MAX_NOMS_PAR_DEFAUT;
        System.out.print("Entrer le nombre de personnes (entre 1 et " + max + ") : ");
        int n = lireEntier();
        while (n < 1 || n > max) {
            System.out.print("Nombre invalide. Entrez un nombre entre 1 et " + max + " : ");
            n = lireEntier();
        }
        return n;
    }

    /**
     * Saisit des relations (deux noms à chaque tour)
     * @param g groupe dans lequel ajouter les relations
     * @throws PersonneException si un des deux noms n'existe pas
     * @throws RelationInvalideException si c'est deux fois la meme personne ou si la relation existe deja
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
     * Demande le nombre de personnes et construit le groupe avec des noms
     * automatiques : A, B, C... et 1, 2, 3... (mode manuel).
     * @return le groupe construit
     */
    public Groupe saisirGroupe() {
        Groupe groupe = new Groupe(saisirNombrePersonnes());
        try {
            groupe.remplirNomsParDefaut();
        } catch (PersonneException | ChambreException e) {
            // impossible : le groupe est vide et les noms sont tous differents
            throw new IllegalStateException(e);
        }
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

    /** @return un entier, on redemande tant que ce n'en est pas un */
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

    /**
     * Pose une question et attend o ou n (oui et non marchent aussi, meme en majuscules).
     *
     * @param question la question, sans le (o/n) qui est ajoute tout seul
     * @return true pour oui, false pour non
     */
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