package optimisationtests;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.nio.file.Paths;

import javax.imageio.ImageIO;

import projet.algo.Solver;
import projet.algo.SolverPrincipalOptimiser;
import projet.algo.SolverProf;
import projet.modele.Solution;

/**
 * Compare les trois algorithmes (naif, sujet, optimise) sur beaucoup de groupes aleatoires.
 * Cree dans le dossier docs : resultats.csv, comparaison_taille.png et comparaison_densite.png.
 *
 * Un point d'une courbe = pourcentage moyen de personnes jalouses sur NB_GROUPES groupes.
 */
public class Comparaison {

    /** Groupes par point : 5 pour un essai rapide, 20 pour les chiffres du README. */
    private static final int NB_GROUPES = 20;
    /** Les graines 1 a 3 ont servi a regler l'algorithme : on mesure sur d'autres groupes. */
    private static final int PREMIERE_GRAINE = 101;

    private static final int[] TAILLES = {10, 26, 50, 100, 200, 500};
    private static final double DENSITE_BASE = 0.3;
    private static final double[] DENSITES = {0.05, 0.1, 0.3, 0.5, 0.7};
    private static final int TAILLE_BASE = 100;
    private static final double POPULARITE = 1;

    private static final String[] ALGOS = {"Naif", "Sujet", "Notre algorithme"};
    private static final Color[] COULEURS = {
        new Color(0x257de0), new Color(0xf47230), new Color(0x00b894)};
    private static final String DOSSIER = Paths.get("docs", "Algorithmes", "comparaisons des algorithmes").toString();

    // bilan de notre algorithme contre celui du sujet, sur tous les groupes
    private static int gagnes = 0;
    private static int egalites = 0;
    private static int perdus = 0;
    private static final long[] tempsMax = new long[ALGOS.length]; // en ms

    public static void main(String[] args) throws Exception {
        new File(DOSSIER).mkdirs();
        double[][] parTaille = new double[TAILLES.length][];
        double[][] parDensite = new double[DENSITES.length][];

        // tour a vide : Java est lent au demarrage
        lancer(Scenario.generer(50, DENSITE_BASE, POPULARITE, 999));
        java.util.Arrays.fill(tempsMax, 0);

        try (PrintWriter csv = new PrintWriter(new File(DOSSIER, "resultats.csv"))) {
            csv.println("n;densite;graine;naif;sujet;optimise");
            for (int i = 0; i < TAILLES.length; i++) {
                parTaille[i] = mesurer(TAILLES[i], DENSITE_BASE, csv);
            }
            for (int i = 0; i < DENSITES.length; i++) {
                parDensite[i] = dejaMesure(DENSITES[i], parTaille);
                if (parDensite[i] == null) {
                    parDensite[i] = mesurer(TAILLE_BASE, DENSITES[i], csv);
                }
            }
        }

        dessiner("comparaison_taille.png", "Personnes jalouses selon la taille du groupe",
                "Nombre de personnes (densite d'ennemis : " + DENSITE_BASE + ")", textes(TAILLES), parTaille);
        dessiner("comparaison_densite.png", "Personnes jalouses selon le nombre d'ennemis",
                "Densite d'ennemis (groupes de " + TAILLE_BASE + " personnes)", textes(DENSITES), parDensite);

        System.out.println("\n--- Tableaux a copier dans le README ---");
        afficherTableau("n", textes(TAILLES), parTaille);
        afficherTableau("Densite", textes(DENSITES), parDensite);
        System.out.println("\nContre l'algorithme du sujet : " + gagnes + " groupes gagnes, "
                + egalites + " egalites, " + perdus + " perdus.");
        System.out.println("Temps maximum : sujet " + tempsMax[1] + " ms, notre algorithme " + tempsMax[2] + " ms.");
        if (Math.abs(tempsMax[1] - tempsMax[2]) > 1000) {
            System.out.println("ATTENTION : les deux algorithmes n'ont pas eu le meme temps, "
                    + "verifiez DUREE_MAX dans SolverProf.");
        }
        System.out.println("Fichiers crees dans : " + new File(DOSSIER).getAbsolutePath());
    }

    /** @return les moyennes a TAILLE_BASE si cette densite est deja dans le premier graphe, sinon null */
    private static double[] dejaMesure(double densite, double[][] parTaille) {
        for (int i = 0; i < TAILLES.length; i++) {
            if (TAILLES[i] == TAILLE_BASE && densite == DENSITE_BASE) return parTaille[i];
        }
        return null;
    }

    /** Lance les trois algorithmes sur NB_GROUPES groupes. @return le % moyen de jaloux de chacun */
    private static double[] mesurer(int n, double densite, PrintWriter csv) throws Exception {
        double[] moyenne = new double[ALGOS.length];
        for (int g = 0; g < NB_GROUPES; g++) {
            int graine = PREMIERE_GRAINE + g;
            int[] couts = lancer(Scenario.generer(n, densite, POPULARITE, graine));
            for (int a = 0; a < ALGOS.length; a++) {
                moyenne[a] += 100.0 * couts[a] / n / NB_GROUPES;
            }
            if (couts[2] < couts[1]) gagnes++;
            else if (couts[2] == couts[1]) egalites++;
            else perdus++;
            csv.println(n + ";" + densite + ";" + graine + ";" + couts[0] + ";" + couts[1] + ";" + couts[2]);
        }
        csv.flush();
        System.out.printf(Locale.US, "n = %3d, densite %.2f : naif %.1f %% | sujet %.1f %% | notre algo %.1f %%%n",
                n, densite, moyenne[0], moyenne[1], moyenne[2]);
        return moyenne;
    }

    /** @return le cout trouve par chaque algorithme, dans l'ordre de ALGOS */
    private static int[] lancer(Scenario s) throws Exception {
        int[] couts = new int[ALGOS.length];
        for (int a = 0; a < ALGOS.length; a++) {
            long debut = System.nanoTime();
            Solution solution;
            if (a == 0) solution = Solver.solutionNaive(s.getPersonnes());
            else if (a == 1) solution = SolverProf.resoudre(s.getPersonnes(), s.getDeteste());
            else solution = SolverPrincipalOptimiser.resoudre(s.getPersonnes(), s.getDeteste());
            tempsMax[a] = Math.max(tempsMax[a], (System.nanoTime() - debut) / 1_000_000);
            couts[a] = s.cout(solution);
        }
        return couts;
    }

    // ------------------------------------------------------------------
    // Affichage des resultats
    // ------------------------------------------------------------------

    private static String[] textes(int[] valeurs) {
        String[] t = new String[valeurs.length];
        for (int i = 0; i < t.length; i++) t[i] = String.valueOf(valeurs[i]);
        return t;
    }

    private static String[] textes(double[] valeurs) {
        String[] t = new String[valeurs.length];
        for (int i = 0; i < t.length; i++) t[i] = String.valueOf(valeurs[i]);
        return t;
    }

    private static void afficherTableau(String titre, String[] x, double[][] v) {
        System.out.println("\n| " + titre + " | " + String.join(" | ", ALGOS) + " |");
        System.out.println("|---|---|---|---|");
        for (int i = 0; i < x.length; i++) {
            System.out.printf(Locale.US, "| %s | %.1f %% | %.1f %% | %.1f %% |%n", x[i], v[i][0], v[i][1], v[i][2]);
        }
    }

    /** Dessine une courbe par algorithme. v[i][a] = valeur de l'algorithme a au point i. */
    private static void dessiner(String fichier, String titre, String axeX, String[] x, double[][] v)
            throws IOException {
        int largeur = 1400, hauteur = 860;
        int gauche = 110, droite = 1330, haut = 190, bas = 740;
        Color encre = new Color(0x222222), gris = new Color(0x666666), grille = new Color(0xe6e6e6);

        BufferedImage image = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, largeur, hauteur);

        g.setColor(encre);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
        g.drawString(titre, 40, 60);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 22));
        g.setColor(gris);
        g.drawString("% de personnes jalouses, moyenne sur " + NB_GROUPES
                + " groupes par point. Plus c'est bas, mieux c'est.", 40, 98);

        // legende
        int lx = 40;
        for (int a = 0; a < ALGOS.length; a++) {
            g.setColor(COULEURS[a]);
            g.fillRoundRect(lx, 134, 34, 6, 6, 6);
            g.setColor(encre);
            g.drawString(ALGOS[a], lx + 46, 145);
            lx += 46 + g.getFontMetrics().stringWidth(ALGOS[a]) + 44;
        }

        // grille horizontale de 0 a 100 %
        for (int p = 0; p <= 100; p += 20) {
            int y = bas - p * (bas - haut) / 100;
            g.setColor(grille);
            g.setStroke(new BasicStroke(2));
            g.drawLine(gauche, y, droite, y);
            g.setColor(gris);
            String t = p + " %";
            g.drawString(t, gauche - 14 - g.getFontMetrics().stringWidth(t), y + 8);
        }

        // axe horizontal
        int[] px = new int[x.length];
        for (int i = 0; i < x.length; i++) {
            px[i] = gauche + 50 + i * (droite - gauche - 100) / (x.length - 1);
            g.setColor(gris);
            g.drawString(x[i], px[i] - g.getFontMetrics().stringWidth(x[i]) / 2, bas + 36);
        }
        g.drawString(axeX, (gauche + droite - g.getFontMetrics().stringWidth(axeX)) / 2, bas + 84);

        // courbes
        for (int a = 0; a < ALGOS.length; a++) {
            int[] py = new int[x.length];
            for (int i = 0; i < x.length; i++) {
                py[i] = bas - (int) Math.round(v[i][a] * (bas - haut) / 100);
            }
            g.setColor(COULEURS[a]);
            g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawPolyline(px, py, x.length);
            for (int i = 0; i < x.length; i++) {
                g.setColor(Color.WHITE);
                g.fillOval(px[i] - 11, py[i] - 11, 22, 22);
                g.setColor(COULEURS[a]);
                g.fillOval(px[i] - 8, py[i] - 8, 16, 16);
            }
        }
        g.dispose();
        ImageIO.write(image, "png", new File(DOSSIER, fichier));
    }
}