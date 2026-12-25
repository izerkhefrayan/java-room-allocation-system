package optimisationtests;

import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import projet.algo.Solver;
import projet.algo.SolverPrincipalOptimiser;
import projet.modele.Solution;

/**
 * Teste toutes les combinaisons (T_DEBUT, ALPHA) a temps egal et cherche la meilleure.
 * Resultats : la console, reglage.csv (detail) et reglage.html (courbes).
 *
 * Score = 100 * cout / cout de la solution naive. Plus c'est bas, mieux c'est.
 */
public class ReglageParametres {

    // ----- les valeurs a tester : a modifier librement (T doit rester > 0.05) -----
    private static final double[] TEMPERATURES = {0.1, 0.3, 1, 3};
    private static final double[] ALPHAS = {0, 0.01, 0.1, 0.3};       // 5 valeurs au maximum
    private static final int NB_GRAINES = 3;                          // groupes par type
    private static final long DUREE = 2_000_000_000L;                 // 2 s par essai

    private static final String[] NOMS = {
        "n100", "n200", "n500 hasard", "n1000", "zero n200", "zero n1000"};

    private static Scenario creer(int type, long graine) {
        switch (type) {
            case 0:  return Scenario.generer(100, 0.30, 1, graine);
            case 1:  return Scenario.generer(200, 0.30, 1, graine);
            case 2:  return Scenario.generer(500, 0.30, 0, graine);
            case 3:  return Scenario.generer(1000, 0.15, 1, graine);
            case 4:  return Scenario.genererCoutZero(200, 0.30, 1, graine);
            default: return Scenario.genererCoutZero(1000, 0.30, 1, graine);
        }
    }

    public static void main(String[] args) throws Exception {
        int nbT = TEMPERATURES.length, nbA = ALPHAS.length, nbS = NOMS.length;
        double[][][] score = new double[nbS][nbT][nbA];   // moyenne par type de groupe
        long minutes = nbS * NB_GRAINES * nbT * nbA * DUREE / 60_000_000_000L;
        System.out.println("Duree estimee : environ " + minutes + " min");

        // tour a vide : Java est lent au demarrage
        Scenario essai = creer(0, 999);
        SolverPrincipalOptimiser.resoudre(essai.getPersonnes(), essai.getDeteste(), 1, 0.1, DUREE, new Random(1));

        try (PrintWriter csv = new PrintWriter("reglage.csv")) {
            csv.println("groupe;graine;T_DEBUT;ALPHA;cout;cout_naif");
            for (int k = 0; k < nbS; k++) {
                for (int graine = 1; graine <= NB_GRAINES; graine++) {
                    Scenario s = creer(k, graine);
                    int naif = s.cout(Solver.SolutionNaive(s.getPersonnes()));
                    for (int t = 0; t < nbT; t++) {
                        for (int a = 0; a < nbA; a++) {
                            Solution sol = SolverPrincipalOptimiser.resoudre(s.getPersonnes(),
                                    s.getDeteste(), TEMPERATURES[t], ALPHAS[a], DUREE, new Random(graine));
                            int cout = s.cout(sol);
                            score[k][t][a] += 100.0 * cout / naif / NB_GRAINES;
                            csv.println(NOMS[k] + ";" + graine + ";" + TEMPERATURES[t] + ";"
                                    + ALPHAS[a] + ";" + cout + ";" + naif);
                        }
                    }
                    csv.flush();
                    System.out.println(NOMS[k] + ", graine " + graine + " : fini");
                }
            }
        }

        // moyenne sur tous les types de groupes : chaque type compte autant
        double[][] global = new double[nbT][nbA];
        for (int t = 0; t < nbT; t++)
            for (int a = 0; a < nbA; a++)
                for (int k = 0; k < nbS; k++) global[t][a] += score[k][t][a] / nbS;

        System.out.println();
        afficherMeilleur("TOUS LES GROUPES", global);
        for (int k = 0; k < nbS; k++) afficherMeilleur(NOMS[k], score[k]);
        ecrireHtml(global, score);
        System.out.println("\nCourbes : ouvre reglage.html dans ton navigateur.");
    }

    private static void afficherMeilleur(String nom, double[][] sc) {
        int mt = 0, ma = 0;
        for (int t = 0; t < sc.length; t++)
            for (int a = 0; a < sc[t].length; a++)
                if (sc[t][a] < sc[mt][ma]) { mt = t; ma = a; }
        System.out.printf("%-17s meilleur : T_DEBUT = %-5s ALPHA = %-5s score %.1f%n",
                nom, TEMPERATURES[mt], ALPHAS[ma], sc[mt][ma]);
    }

    // ------------------------------------------------------------------
    // Page des courbes
    // ------------------------------------------------------------------

    private static String json(double[][] sc) {
        StringBuilder sb = new StringBuilder("[");
        for (int t = 0; t < sc.length; t++) {
            sb.append(t > 0 ? ",[" : "[");
            for (int a = 0; a < sc[t].length; a++) {
                sb.append(a > 0 ? "," : "").append(String.format(Locale.US, "%.2f", sc[t][a]));
            }
            sb.append("]");
        }
        return sb.append("]").toString();
    }

    private static void ecrireHtml(double[][] global, double[][][] score) throws Exception {
        StringBuilder d = new StringBuilder("[{nom:'Tous les groupes (moyenne)',v:" + json(global) + "}");
        for (int k = 0; k < score.length; k++) d.append(",{nom:'").append(NOMS[k]).append("',v:").append(json(score[k])).append("}");
        d.append("]");
        try (PrintWriter w = new PrintWriter("reglage.html", "UTF-8")) {
            w.print(PAGE.replace("@T@", java.util.Arrays.toString(TEMPERATURES))
                        .replace("@A@", java.util.Arrays.toString(ALPHAS))
                        .replace("@D@", d));
        }
    }

    private static final String PAGE = String.join("\n", List.of(
        "<!DOCTYPE html><html lang='fr'><head><meta charset='utf-8'><title>Reglage du recuit</title><style>",
        ":root{color-scheme:light;--bg:#fff;--tx:#191919;--t2:#666;--gr:#e6e6e6;--s0:#257de0;--s1:#f47230;--s2:#00b894;--s3:#f2a600;--s4:#ee7fac}",
        "@media(prefers-color-scheme:dark){:root{color-scheme:dark;--bg:#191919;--tx:#efefef;--t2:#9c9c9c;--gr:#333;--s0:#338ced;--s1:#e76624;--s2:#00a888;--s3:#d28e05;--s4:#e24d8b}}",
        "body{background:var(--bg);color:var(--tx);font:15px system-ui,sans-serif;max-width:760px;margin:24px auto;padding:0 16px}",
        "h1{font-size:22px}h2{font-size:17px;margin:36px 0 4px}p{color:var(--t2);margin:4px 0}svg{width:100%;height:auto;display:block}",
        "text{fill:var(--t2);font-size:12px}.lg span{margin-right:16px;color:var(--t2)}.lg i{display:inline-block;width:14px;height:3px;margin-right:6px;vertical-align:middle}",
        "table{border-collapse:collapse;margin-top:8px}td,th{padding:4px 14px;text-align:right;border-bottom:1px solid var(--gr);font-variant-numeric:tabular-nums}.m{font-weight:700;outline:2px solid var(--tx)}",
        "</style></head><body><h1>Quel T_DEBUT et quel ALPHA ?</h1>",
        "<p>Score = 100 x cout / cout naif. Plus la courbe est basse, mieux c'est. L'axe vertical ne part pas de 0.</p><div id='r'></div><script>",
        "const T=@T@,A=@A@,D=@D@;",
        "document.getElementById('r').innerHTML=D.map(g=>{",
        " const all=g.v.flat(),lo=Math.min(...all),hi=Math.max(...all),pad=(hi-lo||1)*.1,y0=lo-pad,y1=hi+pad;",
        " const X=i=>60+i*600/Math.max(1,T.length-1),Y=v=>20+(y1-v)/(y1-y0)*230;let s='';",
        " for(let k=0;k<=4;k++){const v=y0+(y1-y0)*k/4;s+=`<line x1='50' x2='670' y1='${Y(v)}' y2='${Y(v)}' stroke='var(--gr)'/><text x='44' y='${Y(v)+4}' text-anchor='end'>${v.toFixed(1)}</text>`}",
        " T.forEach((t,i)=>s+=`<text x='${X(i)}' y='272' text-anchor='middle'>${t}</text>`);",
        " s+=`<text x='360' y='292' text-anchor='middle'>T_DEBUT</text>`;",
        " A.forEach((a,j)=>{s+=`<polyline fill='none' stroke='var(--s${j})' stroke-width='2' points='${T.map((t,i)=>X(i)+','+Y(g.v[i][j])).join(' ')}'/>`;",
        "  T.forEach((t,i)=>s+=`<circle cx='${X(i)}' cy='${Y(g.v[i][j])}' r='5' fill='var(--s${j})' stroke='var(--bg)' stroke-width='2'/><circle cx='${X(i)}' cy='${Y(g.v[i][j])}' r='12' fill='transparent'><title>T_DEBUT ${t}, ALPHA ${a} : ${g.v[i][j].toFixed(1)}</title></circle>`)});",
        " const lg=A.map((a,j)=>`<span><i style='background:var(--s${j})'></i>ALPHA ${a}</span>`).join('');",
        " const tb='<table><tr><th>T_DEBUT</th>'+A.map(a=>`<th>ALPHA ${a}</th>`).join('')+'</tr>'+T.map((t,i)=>`<tr><th>${t}</th>`+A.map((a,j)=>`<td class='${g.v[i][j]===lo?'m':''}'>${g.v[i][j].toFixed(1)}</td>`).join('')+'</tr>').join('')+'</table>';",
        " return `<h2>${g.nom}</h2><div class='lg'>${lg}</div><svg viewBox='0 0 700 300'>${s}</svg>${tb}`}).join('');",
        "</script></body></html>"));
}