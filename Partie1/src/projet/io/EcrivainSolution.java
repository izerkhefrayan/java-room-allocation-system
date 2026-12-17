package projet.io;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import projet.exceptions.FichierException;
import projet.modele.Groupe;
import projet.modele.Solution;

public class EcrivainSolution {

    private final String chemin;

    public EcrivainSolution(String chemin){
        this.chemin=chemin;
    }

        /**
     * @param groupe   le groupe (personnes, chambres, relations, preferences)
     * @param solution la solution a sauvegarder
     * @throws FichierException si le fichier ne peut pas etre cree ou ecrit
     */
    public void ecrire(Groupe groupe, Solution solution) throws FichierException {
        Path fichier = Paths.get(chemin);
        try {
        Path parent = fichier.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    } catch (IOException e) {
        throw new FichierException("Erreur de création du dossier", e);
    }

    try (BufferedWriter bw = Files.newBufferedWriter(fichier)) {
        ecrirePersonnes(bw, groupe);
        ecrireChambres(bw, groupe, solution);
        ecrireDetestes(bw, groupe);
        ecrirePreferences(bw, groupe);
    } catch (IOException e) {
            throw new FichierException("Erreur d'écriture", e);
    }
}

    private void ecrirePersonnes(BufferedWriter bw, Groupe groupe) throws IOException {
       for (int i = 0; i < groupe.getTailleGroupe(); i++) {
        ecrireLigne(bw, "personne", groupe.getPersonne(i).getNom());
        }
    }

    private void ecrireChambres(BufferedWriter bw, Groupe groupe, Solution solution) throws IOException {
        for (int i = 0; i < groupe.getTailleGroupe(); i++) {
            int indiceChambre = solution.getChambreAttribuee(i);   // chambre de la personne i
            ecrireLigne(bw, "chambre", groupe.getChambre(indiceChambre).getNom());
        }
    }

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

    /** Ecrit une ligne au format  motcle(arg1,arg2,...).  puis passe a la ligne. */
    private void ecrireLigne(BufferedWriter bw, String motCle, String... args) throws IOException {
        bw.write(motCle + "(" + String.join(",", args) + ").");
        bw.newLine();
    }
    //BLANC

}
