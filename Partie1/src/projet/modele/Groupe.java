package projet.modele;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import projet.exceptions.ChambreIllegalException;
import projet.exceptions.PersonneInconnueException;
import projet.exceptions.PersonneSansPreferenceException;
import projet.exceptions.PreferencesInvalidesException;
import projet.exceptions.RelationInvalideException;
import projet.exceptions.ChambresNonRempliesException;
import projet.exceptions.*;
import projet.util.*;

public class Groupe {

    private int taille;
    private List<Personne> personnes ;
    private Map<String, Integer> nomPersonneIndice;
    private GraphRelation graphe;
    private List<Chambre> chambres;
    private Map<String,Integer> nomChambreIndice;


    public Groupe(int n){
        this.taille= n;
        this.personnes= new ArrayList<>();
        this.chambres= new ArrayList<>();
        this.graphe = new GraphRelation(n);
        this.nomPersonneIndice= new HashMap<>();
        this.nomChambreIndice= new HashMap<>();

    }
    

    /**recup le numero de la personne a partir de son nom
     * 
     * @param nom 
     * @return
     */
    public int getIndiceAPartirDeNomPersonne(String nom) throws PersonneInconnueException{
        Integer i = nomPersonneIndice.get(nom);
        if (i==null) throw new PersonneInconnueException(nom);
        return i ; 
    }

    public int getIndiceAPartirDeNomChambre(String nom) throws ChambreIllegalException{
        Integer i = nomChambreIndice.get(nom);
        if (i==null) throw new ChambreIllegalException("la chambre "+nom+" n'existe pas");
        return i ; 
    }

    public boolean estJaloux(int i , int j) throws IllegalArgumentException{
        return graphe.estJaloux(i,j);
    }


    public List<Personne> getPersonnes() {
        return this.personnes;
    }

    public void setPersonnes(List<Personne> personnes) {
        this.personnes = personnes;
    }

    public GraphRelation getGraphe() {
        return this.graphe;
    }

    public void setGraphe(GraphRelation graphe) {
        this.graphe = graphe;
    }

    public List<Chambre> getChambres() {
        return this.chambres;
    }

    public Chambre getChambre(int i ){
        return chambres.get(i);
    }

    public void setChambres(List<Chambre> chambres) {
        this.chambres = chambres;
    }

    public Map<String, Integer> getNomPersonneIndice() {
        return this.nomPersonneIndice;
    }

    public void setNomPersonneIndice(Map<String, Integer> nomPersonneIndice) {
        this.nomPersonneIndice = nomPersonneIndice;
    }

    public Map<String, Integer> getNomChambreIndice() {
        return this.nomChambreIndice;
    }

    public void setNomChambreIndice(Map<String, Integer> nomChambreIndice) {
        this.nomChambreIndice = nomChambreIndice;
    } 

    public Personne getPersonne(int i ){
        return personnes.get(i);
    }

    /**
     * Verifier que chaque personne possede sa liste de preference qui est complete
     * les personnes a default de preferences sont affichées avec leur probleme ("absente" ou "incomplete")
     * 
     * @return true -> si toutes les preferences sont completes pour chaque personnes 
     *         false -> si il existe au moins une personne avec une liste de preferences non complete
     */
    public boolean verifierPreferences() {
        List<String> personnesAvecProbleme = new ArrayList<>();

        for (Personne personne : personnes) {
            int[] preferences = personne.getPreferences();
            boolean[] dejaSaisie = new boolean[personnes.size() + 1];
            boolean auMoinsUnePreference = false;
            boolean complete = true;

            for (int preference : preferences) {
                if (preference != -1) {
                    auMoinsUnePreference = true;
                }

                if (preference < 0 || preference > personnes.size()-1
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
    
        /**
     * Saisie les preferences de chambres d'une personne
     * Le programme est interompue en cas de mauvaise saisie (nom de personne invalide)
     * La saisie reprend a l'indice ou elle s'est arretée
     * @param sc lire les saisies de l'utilisateur
     * @see Personne
     */
    public void remplirPreferences(Scanner sc) throws PersonneInconnueException, ChambresNonRempliesException {
        if (!chambreEstInitialisee()) {
            throw new ChambresNonRempliesException("les chambres n'ont pas été initialisées completement");
        }
        System.out.println("Saisir le nom de la personne : ");
        String nom = SaisieUtil.lirePremierMot(sc);
        Personne p = personnes.get(getIndiceAPartirDeNomPersonne(nom));

        System.out.println("------ Saisie des preferences de " + nom + " ------");
        int rang = 0;
        while (rang < taille) {
            System.out.println("Saisissez votre " + (rang + 1) + "eme preference (nom de chambre) : ");
            String nomChambre = SaisieUtil.lirePremierMot(sc);
            try {
                int numChambre = getIndiceAPartirDeNomChambre(nomChambre); // nom -> numero
                p.setPreference(rang, numChambre);                         // stockage
                rang++;                                                    // on avance seulement si tout est OK
            } catch (ChambreIllegalException e) {
                System.out.println(e.getMessage());
                System.out.println("Veuillez refaire cette saisie.");
            }
        }
    }

    /**
 * Remplit les preferences d'une personne a partir des noms de chambres,
 * de la plus preferee a la moins preferee.
 */
    public void remplirPreferences(String nomPersonne, String[] nomsChambres)
            throws PersonneInconnueException, ChambreIllegalException, PreferencesInvalidesException {

        int indicePersonne = getIndiceAPartirDeNomPersonne(nomPersonne);  
        int n = chambres.size();

        if (nomsChambres.length != n) {
            throw new PreferencesInvalidesException("Il faut " + n + " chambres pour " + nomPersonne  + ", mais " + nomsChambres.length + " ont ete donnees");
        }

        int[] preferance = new int[n];
        boolean[] dejaVue = new boolean[n];
        for (int k = 0; k < n; k++) {
            int indiceChambre = getIndiceAPartirDeNomChambre(nomsChambres[k]);   // leve ChambreIllegalException
            if (dejaVue[indiceChambre]) {
                throw new ChambreIllegalException("La chambre " + nomsChambres[k] + " apparait plusieurs fois dans les preferences de " + nomPersonne);
            }
            dejaVue[indiceChambre] = true;
            preferance[k] = indiceChambre + 1;      // convention du modele : chambres numerotees de 1 a n
        }
        personnes.get(indicePersonne).setPreferences(preferance);
    }

        /**
     * Remplit les preferences de toutes les personnes du groupe.
     * @param preferencesParPersonne nom de la personne -> ses chambres, de la plus preferee a la moins preferee
     */
    public void remplirPreferences(Map<String, String[]> preferencesParPersonne)
            throws PersonneException, ChambreException,
                PreferencesException{

        for (Personne p : personnes) {
            String[] nomsChambres = preferencesParPersonne.get(p.getNom());
            if (nomsChambres == null) {
                throw new PersonneSansPreferenceException(p.getNom());   // personne absente de la map
            }
            remplirPreferences(p.getNom(), nomsChambres);                // la methode pour une personne
        }
    }



    

    public void remplirChambres(Scanner sc) {
        for (int i = 0; i < this.taille; i++) {
            System.out.println("Saisir le nom de la chambre numero: " + (i + 1));
            String nom=SaisieUtil.lirePremierMot(sc);
            while(nomChambreIndice.containsKey(nom)){
                System.out.println("La chambre que vous voulez ajouter existe deja saisissez en une nouvelle");
                nom=SaisieUtil.lirePremierMot(sc);
            }
            chambres.add(new Chambre(nom));
            nomChambreIndice.put(nom,i);
        }
    }

    public void remplirPersonnes(Scanner sc) {
        for (int i = 0; i < this.taille; i++) {
            System.out.println("Saisir le nom de la personne numero: " + (i + 1));
            String nom=SaisieUtil.lirePremierMot(sc);
            while(nomPersonneIndice.containsKey(nom)){
                System.out.println("La personne que vous voulez ajouter existe deja saisissez en une nouvelle");
                nom=SaisieUtil.lirePremierMot(sc);
            }
            personnes.add(new Personne(nom, this.taille));
            nomPersonneIndice.put(nom,i);
        }
    }

    public void saisirRelations(Scanner sc) {
        System.out.println("Saisie des relations entre personnes.");
        System.out.println("Entrez deux noms de personnes: celui de la premier personne puis celui de la deuxieme personne  puis appuyez sur Entree.");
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

            /* traiter l'exception PersonneInconnueException OU RelationInvalideException
            Si l'exception est soulever dans la methode ajouterRelation() de GrapheRelation 
            ET continue la saisie */
            try{
                graphe.ajouterRelation(getIndiceAPartirDeNomPersonne(premierePersonne), getIndiceAPartirDeNomPersonne(deuxiemePersonne));
                System.out.println("Relation ajoutee entre " + premierePersonne + " et "
                    + deuxiemePersonne + ".");
            }catch(PersonneInconnueException e){
                System.out.println(e.getMessage());
                continue;
            }catch(RelationInvalideException e){
                System.out.println(e.getMessage());
                continue;
            }
        }
    }

    public boolean chambreEstInitialisee(){
        if(chambres.size()==personnes.size()){
            return true;
        }
        return false;
    }

    
}
