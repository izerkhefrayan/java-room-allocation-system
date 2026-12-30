package projet.outils;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.function.Consumer;

import projet.ui.Saisie;

/** Simule le clavier et recupere ce que le programme affiche. */
public final class Console {

    private Console() {}

    /** Execute l'action comme si l'utilisateur tapait les lignes, et renvoie l'affichage. */
    public static String simuler(Consumer<Saisie> action, String... lignes) {
        PrintStream ancienne = System.out;
        ByteArrayOutputStream tampon = new ByteArrayOutputStream();
        System.setOut(new PrintStream(tampon, true, StandardCharsets.UTF_8));
        try {
            action.accept(new Saisie(new Scanner(String.join("\n", lignes) + "\n")));
        } finally {
            System.setOut(ancienne);
        }
        return tampon.toString(StandardCharsets.UTF_8);
    }
}
