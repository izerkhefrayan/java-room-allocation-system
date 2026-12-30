package projet.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.nio.charset.StandardCharsets;

import projet.modele.Groupe;
import projet.exceptions.*;
/**
 * Lit un fichier de description de groupe, verifie son contenu et sa validité
 * puis construit le Groupe correspondant.
 */
public class LecteurFichier {

    /** le fichier a lire */
    private String chemin;

    /** les noms des personnes, dans l'ordre du fichier */
    private List<String> personnes;
    /** les noms des chambres, dans l'ordre du fichier */
    private List<String> chambres;
    /** les relations, chaque case est une paire {nom1, nom2} */
    private List<String[]> detestes;
    /** personne -> ses chambres, de la preferee a la moins aimee */
    private Map<String, String[]> preferences;
    /** les relations deja lues, dans les deux sens ("a,b" et "b,a") */
    private Set<String> relationsVues;

    /** @param chemin le fichier a lire */
    public LecteurFichier(String chemin) {
        this.chemin = chemin;
        this.personnes=new ArrayList<>();
        this.chambres=new ArrayList<>();
        this.detestes=new ArrayList<>();
        this.preferences=new HashMap<>();
        this.relationsVues=new HashSet<>(); 
    }

    /**
     * Point d'entree : lit, verifie, puis construit et retourne un groupe.
     *
     * @return le groupe decrit dans le fichier
     * @throws ProjetException des qu'on trouve une erreur, le message dit laquelle et a quelle ligne si possible
     */
    public Groupe lire() throws ProjetException{
        lireEtVerifier();
        return construireGroupe();
    }

    // etape 1 : lecture et verification

    /**
     * Lit le fichier ligne par ligne et s'arrete a la premiere erreur. On verifie la forme
     * de la ligne, l'ordre des lignes, puis le contenu selon la categorie. Les lignes vides
     * sont acceptees seulement a la fin du fichier.
     *
     * @throws ProjetException si le fichier est illisible ou contient une erreur
     */
    private void lireEtVerifier() throws ProjetException {
        Categorie derniere = Categorie.PERSONNE;
        int numeroLigne = 0;

        //JAVA ferme automatiquement le flux meme si une exception est declanché 
        try (BufferedReader br = new BufferedReader(new FileReader(chemin, StandardCharsets.UTF_8))) {
            String ligne;
            int ligneVide = 0; //une ligne vide n'est accepte que si elle est a la fin du fichier
            while ((ligne = br.readLine()) != null) {
                numeroLigne++;
                if (numeroLigne == 1 && ligne.startsWith("\uFEFF")) {
                    ligne = ligne.substring(1); // caractere invisible (BOM) ajoute par certains editeurs
                }
                if (ligne.trim().isEmpty()) {
                    ligneVide = numeroLigne;          // on retient la ligne vide
                } else if (ligneVide > 0) {           // il y a du texte apres une ligne vide : erreur
                    throw new LigneFichierException("Ligne " + ligneVide + " : cette ligne est vide, supprimez-la");
                } else {
                    Categorie courante = FormatLigne.verifier(ligne, numeroLigne);

                    if (courante.compareTo(derniere) < 0) { // ordre non respecte (ex : une personne apres une chambre)
                        throw new LigneFichierException("Ligne " + numeroLigne + " : les lignes " + courante.getMotCle() + " doivent etre placees avant les lignes " + derniere.getMotCle());
                    }
                    if (courante.compareTo(Categorie.CHAMBRE) > 0 && chambres.size() != personnes.size()) {
                        throw new NombreChambresSuperieurPersonnesException("Ligne " + numeroLigne + " : il manque des chambres avant cette ligne (" + chambres.size() + " chambre(s) pour " + personnes.size() + " personne(s))");
                    }
                    derniere = courante;

                    String[] args = FormatLigne.getArguments(ligne);
                    switch (courante) {
                        case PERSONNE:    traiterPersonne(args, numeroLigne);
                            break;
                        case CHAMBRE:     traiterChambre(args, numeroLigne);
                            break;
                        case DETESTE:     traiterDeteste(args, numeroLigne);
                            break;
                        case PREFERENCES: traiterPreferences(args, numeroLigne);
                            break;
                    }
                }
            }
        } catch (IOException e) {
            throw new LigneFichierException("Impossible de lire le fichier \"" + chemin
                    + "\" : verifiez le nom et l'emplacement du fichier");
        }

        verifierFinDeFichier();
    }

    /**
     * Memorise une personne.
     *
     * @param args  les noms de la ligne
     * @param ligne numero de la ligne, pour le message
     * @throws PersonneDoublonException si on l'a deja vue
     */
    private void traiterPersonne(String[] args, int ligne) throws PersonneDoublonException{
        if (personnes.contains(args[0])) {
            throw new PersonneDoublonException("Ligne " + ligne + " : la personne " + args[0] + " est deja definie");
        }
        personnes.add(args[0]);
    }

    /**
     * Memorise une chambre.
     *
     * @param args  les noms de la ligne
     * @param ligne numero de la ligne, pour le message
     * @throws ChambreDoublonException si on l'a deja vue
     * @throws NombreChambresSuperieurPersonnesException si il y a plus de chambres que de personnes
     */
    private void traiterChambre(String[] args, int ligne)
        throws ChambreDoublonException, NombreChambresSuperieurPersonnesException{
        if (chambres.contains(args[0])) {
            throw new ChambreDoublonException("Ligne " + ligne + " : la chambre \"" + args[0] + "\" est deja definie");
        }
        if (chambres.size() >= personnes.size()) {
            throw new NombreChambresSuperieurPersonnesException("Ligne " + ligne + " : il y a plus de chambres que de personnes");
        }
        chambres.add(args[0]);
    }

/**
 * Memorise une relation deteste(a,b).
 *
 * @param args  les noms de la ligne
 * @param ligne numero de la ligne, pour le message
 * @throws PersonneInconnueException si a ou b n'est pas definie
 * @throws RelationInvalideException si a et b sont la meme personne ou si la relation est deja la
 */
private void traiterDeteste(String[] args, int ligne) throws PersonneInconnueException, RelationInvalideException {
    String a = args[0];
    String b = args[1];

    if (!personnes.contains(a)) {
        throw new PersonneInconnueException(a,ligne);
    }
    if (!personnes.contains(b)) {
        throw new PersonneInconnueException(b,ligne);
    }
    if (a.equals(b)) {
        throw new RelationInvalideException("Ligne " + ligne + " : une personne ne peut pas se detester elle-meme (" + a + ")");
    }
    if (relationDejaDeclaree(a, b)) {
        throw new RelationInvalideException("Ligne " + ligne + " : la relation entre " + a + " et "
                + b + " a deja ete declaree (deteste(x,y) et deteste(y,x) sont equivalents)");
    }
    detestes.add(new String[]{a, b});
    relationsVues.add(a + "," + b);
    relationsVues.add(b + "," + a);
}

/*si deja {a,b} alors {b,a} invalide*/
    /**
     * Cherche si la relation est deja memorisee, dans un sens ou dans l'autre.
     *
     * @param a premiere personne
     * @param b deuxieme personne
     * @return true si deteste(a,b) ou deteste(b,a) est deja la
     */
    private boolean relationDejaDeclaree(String a, String b) {
        return relationsVues.contains(a + "," + b);
    }

    /**
     * Memorise les preferences d'une personne. Elle doit classer toutes les chambres, une
     * seule fois chacune.
     *
     * @param args  la personne puis ses chambres
     * @param ligne numero de la ligne, pour le message
     * @throws LigneFichierException si il n'y a pas le bon nombre de chambres
     * @throws PersonneInconnueException si la personne n'est pas definie
     * @throws PersonnePreferanceDejaDonneeException si elle a deja une ligne preferences
     * @throws ChambreIllegalException si une chambre n'existe pas ou est donnee deux fois
     */
    private void traiterPreferences(String[] args, int ligne) throws LigneFichierException,
        PersonneInconnueException, PersonnePreferanceDejaDonneeException, ChambreIllegalException{
    int n = personnes.size();

    String nom = args[0];
    if (!personnes.contains(nom)) {
        throw new PersonneInconnueException("Ligne " + ligne + " : " + nom + " n'est pas une personne du groupe");
    }
    if (preferences.containsKey(nom)) {
        throw new PersonnePreferanceDejaDonneeException("Ligne " + ligne + " : les preferences de " + nom + " ont deja ete donnees");
    }
    if (args.length != n + 1) {
        throw new LigneFichierException("Ligne " + ligne + " : il faut donner la personne suivie de ses " + n
                + " chambres, mais " + (args.length - 1) + " chambre(s) ont ete donnees");
    }

    Set<String> dejaVues = new HashSet<>();
    String[] choix = new String[n];
    for (int k = 0; k < n; k++) {
        String chambre = args[k + 1];
        if (!chambres.contains(chambre)) {
            throw new ChambreIllegalException("Ligne " + ligne + " : " + chambre + " n'est pas une chambre definie");
        } 
        if (!dejaVues.add(chambre)) {   // add renvoie false si l'element etait deja present
            throw new ChambreIllegalException("Ligne " + ligne + " : la chambre " + chambre
                    + " apparait plusieurs fois dans les preferences de " + nom + " ");
        }
        choix[k] = chambre; //le tableau de la liste des preferance Construit
    }
    preferences.put(nom, choix);
}

    /**
     * Les verifications qu'on peut faire seulement quand tout est lu.
     *
     * @throws FichierException si il n'y a personne dans le fichier ou si des preferences manquent
     * @throws ChambreException si il n'y a pas autant de chambres que de personnes
     * @throws PersonneException jamais lance pour l'instant
     */
    private void verifierFinDeFichier() throws FichierException, ChambreException, PersonneException{
    if (personnes.isEmpty()) {
        throw new LigneFichierException("Le fichier ne definit aucune personne");
    }
    if (chambres.size() != personnes.size()) {
        throw new NombreChambresSuperieurPersonnesException();
    }
    for (String nom : personnes) {
        if (!preferences.containsKey(nom)) {
            throw new LigneFichierException("Les preferences de " + nom + " ne sont pas definies dans le fichier");
        }
    }
}

    /**
     * Cree le groupe avec ce qu'on a memorise. A ce moment la tout est deja verifie.
     *
     * @return le groupe complet
     * @throws ProjetException ne devrait pas arriver, vu que tout a ete verifie avant
     */
    private Groupe construireGroupe() throws ProjetException {
        Groupe groupe = new Groupe(personnes.size());
        groupe.remplirPersonnes(personnes);
        groupe.remplirChambres(chambres);
        groupe.remplirPreferences(preferences);
        groupe.ajouterRelations(detestes);
        return groupe;
    }

}