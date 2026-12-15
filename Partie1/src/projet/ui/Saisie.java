package projet.ui;
import java.util.ArrayList;
import java.util.Scanner;

import projet.exceptions.ChambreIllegalException;
import projet.exceptions.ChambresNonRempliesException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PreferencesInvalidesException;
import projet.exceptions.RelationInvalideException;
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


    public void saisirPreferences(Groupe g) {
        System.out.println("Nom de la personne : ");
        String nomPersonne = SaisieUtil.lirePremierMot(sc);
        int taille=g.getTailleGroupe();
        String[] chambres = new String[taille];
        for (int i = 0; i < taille; i++) {
            System.out.println("Préférence numéro " + (i + 1) + " : ");
            String chambre = SaisieUtil.lirePremierMot(sc);
            chambres[i]=chambre;
        }

        try {
            g.remplirPreferences(nomPersonne,chambres);
        } catch (ChambresNonRempliesException |
                PersonneInconnueException |
                ChambreIllegalException |
                PreferencesInvalidesException e) {
            System.out.println(e.getMessage());
        }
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
     * Saisit des relations (deux noms à chaque tour) jusqu'à la saisie de 0.
     * @param g groupe dans lequel ajouter les relations
     */
    public void saisirRelations(Groupe g) {
        System.out.println("Saisie des relations entre personnes (0 pour terminer).");
        System.out.print("Personne 1 : ");
        String nomUn = SaisieUtil.lirePremierMot(sc);
        System.out.print("Personne 2 : ");
        String nomDeux = SaisieUtil.lirePremierMot(sc);

        try {
            g.ajouterRelation(nomUn, nomDeux);
            System.out.println("Relation ajoutee entre " + nomUn + " et " + nomDeux + ".");            
        } catch (PersonneException e) {
            System.out.println(e.getMessage());
        } catch( RelationInvalideException e){
            System.out.println(e.getMessage());
        }
    }





}
