package projet.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import projet.exceptions.FichierDejaExistantException;
import projet.exceptions.FichierException;
import projet.modele.Groupe;
import projet.modele.Solution;

/**
 * Enregistre une solution dans un fichier : d'abord le groupe (meme format que le
 * fichier de depart), puis les lignes affectation(personne,chambre).
 */
public class EcrivainSolution {

    /** le fichier a ecrire */
    private final String chemin;

    /**
     * Garde juste le chemin, le fichier est cree quand on appelle ecrire.
     *
     * @param chemin le fichier a ecrire
     */
    public EcrivainSolution(String chemin){
        this.chemin=chemin;
    }

    /**
     * Ecrit tout le fichier. Si le dossier n'existe pas il est cree.
     *
     * @param groupe   le groupe (personnes, chambres, relations, preferences)
     * @param solution la solution a sauvegarder
     * @param ecraser  true si on a le droit de remplacer un fichier qui existe deja
     * @throws FichierDejaExistantException si le fichier existe et que ecraser vaut false
     * @throws FichierException si le fichier ne peut pas etre cree ou ecrit
     */
    public void ecrire(Groupe groupe, Solution solution, boolean ecraser) throws FichierException {
        Path fichier = Paths.get(chemin);
        if (!ecraser && Files.isRegularFile(fichier)) {
            throw new FichierDejaExistantException(chemin);
        }
        try {
        Path parent = fichier.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    } catch (IOException e) {
        throw new FichierException("Impossible de creer le dossier de " + chemin + " : verifiez le chemin",e);
    }

    try (BufferedWriter bw = Files.newBufferedWriter(fichier)) {
        ecrirePersonnes(bw, groupe);
        ecrireChambres(bw, groupe);
        ecrireDetestes(bw, groupe);
        ecrirePreferences(bw, groupe);
        ecrireAffectations(bw, groupe, solution);
    } catch (IOException e) {
            throw new FichierException("Impossible d'ecrire dans le fichier " + chemin + " : verifiez que le chemin est valide et que vous avez le droit d'y ecrire", e);
    }
}

    /** Une ligne personne(nom). par personne. */
    private void ecrirePersonnes(BufferedWriter bw, Groupe groupe) throws IOException {
       for (int i = 0; i < groupe.getTailleGroupe(); i++) {
        ecrireLigne(bw, "personne", groupe.getPersonne(i).getNom());
        }
    }

    /** Une ligne chambre(nom). par chambre. */
    private void ecrireChambres(BufferedWriter bw, Groupe groupe) throws IOException {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            ecrireLigne(bw, "chambre", groupe.getChambre(i).getNom());
        }
    }

    /**
     * Une ligne deteste(a,b). par relation. On prend seulement j > i pour ne pas ecrire
     * la meme relation deux fois.
     */
    private void ecrireDetestes(BufferedWriter bw, Groupe groupe) throws IOException {
        int n = groupe.getTailleGroupe();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (groupe.estJaloux(i, j)) {
                    ecrireLigne(bw, "deteste", groupe.getPersonne(i).getNom(), groupe.getPersonne(j).getNom());
                }
            }
        }
    }

    /** Une ligne preferences(personne,chambre1,chambre2...). par personne. */
    private void ecrirePreferences(BufferedWriter bw, Groupe groupe) throws IOException {
        int n = groupe.getTailleGroupe();
        for (int i = 0; i < n; i++) {
            int[] prefs = groupe.getPersonne(i).getPreferences();
            String[] args = new String[n + 1];
            args[0] = groupe.getPersonne(i).getNom();           // la personne
            for (int k = 0; k < n; k++) {
                args[k + 1] = groupe.getChambre(prefs[k]).getNom();   // sa k-ieme preference
            }
            ecrireLigne(bw, "preferences", args);
        }
    }

    /** Une ligne affectation(personne,chambre). par personne. */
    private void ecrireAffectations(BufferedWriter bw, Groupe groupe, Solution solution) throws IOException {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            String personne = groupe.getPersonne(i).getNom();
            String chambre = groupe.getChambre(solution.getChambreAttribuee(i)).getNom();
            ecrireLigne(bw, "affectation", personne, chambre);
        }
    }

    
    /**
     * Ecrit une ligne au bon format, avec les parentheses, les virgules et le point.
     *
     * @param bw     le fichier ouvert
     * @param motCle le debut de la ligne
     * @param args   ce qu'on met entre les parentheses
     * @throws IOException si l'ecriture ne marche pas
     */
    private void ecrireLigne(BufferedWriter bw, String motCle, String... args) throws IOException { // ...->nombre variable d'arguments
        bw.write(motCle + "(" + String.join(",", args) + ").");
        bw.newLine();
    }
}