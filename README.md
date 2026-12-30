# Organisation des chambres pour un voyage de groupe

Projet 2026-2027, Programmation avancée et application (L3 Informatique,
Université Paris Cité).

Membres du projet :
  - Rayan Izerkhef
  - Mehdi Ait Taleb
  - Amir Barça

Le programme attribue une chambre à chaque personne d'un groupe en essayant de
minimiser le nombre de personnes jalouses. Une personne est jalouse si une
personne qu'elle n'aime pas a une chambre qu'elle aurait préféré avoir.

## Prérequis

- **JDK (Java Development Kit)** : il faut un JDK complet et pas seulement un
  JRE, car la commande `javac` est nécessaire pour compiler. Java 11 ou plus
  suffit pour le code source ; le projet et ses tests ont été vérifiés avec
  Java 21.
- **Aucune bibliothèque externe pour l'application** : elle n'utilise que la
  bibliothèque standard de Java.
- **JUnit 5, pour les tests seulement** : il n'est pas fourni dans l'archive et
  doit être installé avant de lancer les tests (voir [Tests](#tests)). Une
  connexion à Internet est nécessaire pour le télécharger.
- **Un terminal** : PowerShell sous Windows, ou un terminal sous Linux et macOS.

Pour vérifier que Java est bien installé, ces deux commandes doivent chacune
afficher un numéro de version :

```
java -version
javac -version
```

Si `javac` n'est pas reconnu, il faut installer un JDK (par exemple Eclipse
Temurin ou Oracle JDK) et vérifier qu'il est bien ajouté au `PATH`.

## Classe à exécuter

La méthode `main` se trouve dans la classe **`projet.App`**
(fichier `src/projet/App.java`).

## Compilation et exécution

Depuis le dossier `java-room-allocation-system` (celui qui contient `src`).

**Windows (PowerShell)**
```powershell
mkdir out -Force
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
java -cp out projet.App                          # mode manuel
java -cp out projet.App chemin\vers\groupe.txt   # mode fichier
```

**Linux / macOS**
```sh
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out projet.App                          # mode manuel
java -cp out projet.App chemin/vers/groupe.txt   # mode fichier
```

Le dossier `out` contient les fichiers compilés. Il peut être supprimé à tout
moment.

## Utilisation

### Mode manuel (sans argument)

1. Saisir le nombre de personnes (de 1 à 26). Les personnes sont nommées A, B,
   C... et les chambres 1, 2, 3...
2. Menu principal :
   - **1** : ajouter une relation « ne s'aiment pas » entre deux personnes ;
   - **2** : ajouter les préférences d'une personne, par exemple `A 2 1 3`
     (A préfère la chambre 2, puis la 1, puis la 3). Si ses préférences existent
     déjà, le programme demande s'il faut les remplacer ;
   - **3** : terminer. Chaque personne doit avoir ses préférences.
3. Une première solution naïve est affichée, puis le menu d'affectation permet
   d'échanger les chambres de deux personnes, d'afficher le nombre de personnes
   jalouses, ou de quitter.

### Mode fichier (chemin du fichier en argument)

Le fichier doit définir, dans cet ordre : les personnes, les chambres, les
relations puis les préférences.

```
personne(A).
personne(B).
chambre(c1).
chambre(c2).
deteste(A,B).
preferences(A,c1,c2).
preferences(B,c2,c1).
```

Les noms ne contiennent que des lettres sans accent et des chiffres. Le fichier
est vérifié avant tout : en cas d'erreur, le programme s'arrête avec un message
qui indique la cause et, si possible, la ligne.

Menu :
1. afficher l'affectation actuelle et son coût ;
2. lancer la résolution automatique ;
3. sauvegarder la solution actuelle (même format, suivi des lignes
   `affectation(personne,chambre).`) ;
4. fin.

## Algorithme de résolution automatique

La classe `SolverPrincipalOptimiser` va plus loin que l'algorithme approximatif
proposé dans le sujet.

1. **Solution naïve** comme point de départ. Si son coût est 0, on s'arrête.
2. **Petits groupes (10 personnes ou moins)** : toutes les affectations sont
   essayées (algorithme de Heap). Le résultat est **optimal**.
3. **Grands groupes** (limite d'environ 5 secondes) :
   - **30 départs** : la solution naïve et 29 solutions naïves obtenues avec un
     ordre aléatoire des personnes ; on garde la meilleure ;
   - **recuit simulé** : on échange deux chambres, en visant surtout les
     personnes jalouses. Un échange qui dégrade la solution est parfois accepté,
     de moins en moins souvent (température de 0,3 à 0,05), pour sortir des
     minima locaux ;
   - **descente locale** sur la meilleure solution trouvée.

Pour départager des solutions de même coût, on ajoute une petite pénalité :
0,1 fois la somme des racines carrées du nombre de personnes enviées par chacun.
Après un échange, seules les deux personnes concernées et leurs voisins sont
recalculés.

Pour les grands groupes, la solution n'est pas garantie optimale et peut varier
d'une exécution à l'autre. Elle n'est jamais moins bonne que la solution naïve.

Sur 200 groupes aléatoires, notre algorithme a fait mieux que celui du sujet
200 fois sur 200, avec le même temps de calcul (5 secondes maximum).

**L'explication complète** (formules, complexité, comparaison, choix des
paramètres et limites) est dans
[docs/Algorithmes/explication_algorithme_optimisation.pdf](docs/Algorithmes/explication_algorithme_optimisation.pdf).

Les paramètres `T_DEBUT` et `ALPHA` ont été choisis avec 288 simulations, dont
les résultats sont dans `docs/Algorithmes/parametrage de l'algorithme/`. Le
programme qui les a lancées n'est pas dans le rendu.

Les diagrammes de classes sont dans [docs/Diagramme](docs/Diagramme/README.md).
## Arborescence du projet

```
java-room-allocation-system/
├── README.md            Ce fichier
├── installer-junit.ps1  Installation de JUnit (Windows)
├── installer-junit.sh   Installation de JUnit (Linux, macOS)
├── docs/
|   ├── Algorithmes/
│   │   ├── comparaisons des algorithmes/
│   │   │   ├── comparaison_densite.png  Courbes selon la densité d'ennemis
│   │   │   ├── comparaison_taille.png   Courbes selon la taille du groupe
│   │   │   └── resultats.csv            Résultats bruts des comparaisons
│   │   └── parametrage de l'algorithme/
│   │   │    ├── reglage.csv              Données de réglage (T_DEBUT, ALPHA)
│   │   │    └── reglage.html             Page HTML du réglage
│   │   └── explication_algorithme_optimisation.pdf
│   └── Diagramme/
│       ├── 1_modele_et_algorithmes.mmd  Source Mermaid (modèle et algos)
│       ├── 1_modele_et_algorithmes.png  Diagramme modèle et algorithmes
│       ├── 2_menus_et_fichiers.mmd      Source Mermaid (menus et fichiers)
│       ├── 2_menus_et_fichiers.png      Diagramme menus, saisie et fichiers
│       ├── 3_exceptions.mmd             Source Mermaid (exceptions)
│       ├── 3_exceptions.png             Diagramme des exceptions
│       └── README.md                    Présentation des diagrammes
├── optimisationtests/   Comparaison des algorithmes
├── src/projet/
│   ├── App.java         Point d'entrée (main)
│   ├── algo/            Algorithmes d'attribution
│   ├── exceptions/      Exceptions du projet
│   ├── io/              Lecture et écriture des fichiers
│   ├── menu/            Menus des modes manuel et fichier
│   ├── modele/          Données du problème
│   ├── ui/              Dialogue avec l'utilisateur
│   └── util/            Lecture sécurisée du clavier
└── test/
    ├── fichiers/        Fichiers de test valides et erronés
    └── projet/          Tests JUnit
```

## Les packages et leur utilité

### `projet` (racine)
- **`App`** : choisit le mode manuel ou le mode fichier selon les arguments.

### `projet.modele`
- **`Groupe`** : le groupe complet (personnes, chambres, relations) et la
  validation de ses données.
- **`Personne`** : un nom et la liste ordonnée de ses préférences.
- **`Chambre`** : une chambre et son nom.
- **`GraphRelation`** : graphe symétrique des relations « ne s'aiment pas ».
- **`Solution`** : une attribution des chambres ; échange, coût et affichage.

### `projet.menu`
- **`Menu`** : classe abstraite commune (affichage des options, lecture du choix).
- **`MenuModeManuel`** : saisie des relations et des préférences.
- **`MenuAffectation`** : échange de chambres et nombre de jaloux (mode manuel).
- **`MenuModeFichier`** : les quatre options du mode fichier.

### `projet.ui` et `projet.util`
- **`Saisie`** : les questions posées à l'utilisateur.
- **`SaisieUtil`** : lecture du clavier qui redemande la saisie tant qu'elle est
  invalide.

### `projet.io`
- **`LecteurFichier`** : lit et vérifie un fichier, puis construit le groupe.
- **`FormatLigne`** : vérifie la syntaxe d'une ligne.
- **`Categorie`** : les types de lignes, dans l'ordre imposé.
- **`EcrivainSolution`** : sauvegarde le groupe et la solution.

### `projet.algo`
- **`Solver`** : solution naïve, où chaque personne reçoit sa première préférence
  encore disponible.
- **`SolverPrincipalOptimiser`** : résolution automatique décrite ci-dessus.
- **`SolverProf`** : algorithme approximatif du sujet, limité en temps. Le
  programme ne l'utilise pas ; il sert à la comparaison.

### `projet.exceptions`
Toutes héritent de **`ProjetException`**.

| Famille | Exceptions |
|---|---|
| `PersonneException` | `PersonneDoublonException`, `PersonneInconnueException`, `PersonnesCompletesException` |
| `ChambreException` | `ChambreDoublonException`, `ChambreIllegalException`, `ChambresNonRempliesException`, `NombreChambresSuperieurPersonnesException` |
| `PreferencesException` | `PreferencesInvalidesException`, `PersonneSansPreferenceException`, `PersonnePreferanceDejaDonneeException` |
| `FichierException` | `LigneFichierException`, `FichierDejaExistantException` |
| Autres | `RelationInvalideException`, `SaisieInvalideException` |

## Comparaison des algorithmes

Le dossier `optimisationtests` permet de comparer les performances de la
solution naïve (`Solver`), de l'algorithme du sujet (`SolverProf`) et du nôtre
(`SolverPrincipalOptimiser`) sur des groupes aléatoires :

- **`Scenario`** : génère des instances de test reproductibles (taille, densité
  de relations « ne s'aiment pas », homogénéité des préférences et graine),
  propose aussi des scénarios garantis de coût optimal 0 (`genererCoutZero`), et
  calcule le nombre de personnes jalouses d'une solution de façon indépendante.
- **`Comparaison`** : lance les trois algorithmes sur 20 groupes aléatoires par
  point (à partir de la graine `101`, distincte des graines `1` à `3` utilisées
  pour le réglage), d'abord en faisant varier la taille du groupe (`10`, `26`,
  `50`, `100`, `200`, `500` à densité `0.3`), puis en faisant varier la densité
  d'ennemis (`0.05`, `0.1`, `0.3`, `0.5`, `0.7` pour `100` personnes). Elle
  affiche en console les tableaux de résultats, le bilan face à `SolverProf` et
  un contrôle des temps maximums d'exécution.

L'exécution peut durer une demi-heure et les résultats sont écrits dans docs/
(resultats.csv, comparaison_taille.png et comparaison_densite.png).

Depuis `java-room-allocation-system`, sous Windows :
```powershell
mkdir out -Force
$sources = Get-ChildItem src,optimisationtests -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
java -cp out optimisationtests.Comparaison
```

Sous Linux ou macOS :

```sh
mkdir -p out
javac -encoding UTF-8 -d out $(find src optimisationtests -name '*.java')
java -cp out optimisationtests.Comparaison
```

L'exécution peut durer une demi-heure. Les résultats sont écrits dans `docs/`
(`resultats.csv` et deux graphiques).

## Tests

Les 79 tests JUnit couvrent le mode manuel, le mode fichier (fichiers corrects et
erronés), la sauvegarde, le calcul du coût et la résolution automatique. Ils se
lancent depuis `java-room-allocation-system`, car ils lisent `test/fichiers/`.

### 1. Installer JUnit (une seule fois)

Le script télécharge JUnit 1.11.4 depuis Maven Central, vérifie le fichier et le
place dans `lib/junit.jar`.

**Windows (PowerShell)**
```powershell
powershell -ExecutionPolicy Bypass -File .\installer-junit.ps1
```

**Linux / macOS**
```sh
sh installer-junit.sh
```

Si le script ne fonctionne pas, télécharger
[junit-platform-console-standalone 1.11.4](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar),
le renommer `junit.jar` et le placer dans un dossier `lib`.

### 2. Compiler et lancer les tests

**Windows (PowerShell)**
```powershell
mkdir out -Force
$sources = Get-ChildItem src,test -Recurse -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out -cp lib\junit.jar $sources
java -jar lib\junit.jar execute -cp out --scan-classpath
```

**Linux / macOS**
```sh
mkdir -p out
javac -encoding UTF-8 -d out -cp lib/junit.jar $(find src test -name '*.java')
java -jar lib/junit.jar execute -cp out --scan-classpath
```

## Fonctionnalités

### Implémentées
- Mode manuel : création du groupe, relations, préférences avec vérification,
  confirmation avant de les remplacer
- Solution naïve, échange de chambres, calcul du coût et affichage
- Mode fichier : lecture et vérification avec messages d'erreur
- Résolution automatique
- Sauvegarde, avec confirmation avant d'écraser un fichier existant et refus
  d'écraser le fichier qui décrit le groupe
- Gestion des choix de menu et des saisies invalides

### Manquantes ou présentant des problèmes
- En mode manuel, le groupe est limité à 26 personnes (noms de A à Z).

## Utilisation de l'intelligence artificielle

Des outils d'intelligence artificielle générative ont été utilisés en appui au
cours de ce projet, sur les aspects suivants :

- **Conception des algorithmes** : aide à la réflexion et à la conception des
  algorithmes d'attribution et d'optimisation (`SolverPrincipalOptimiser`).
- **Tests de performance** : aide à l'élaboration des scénarios de comparaison
  (`optimisationtests`) et écriture du code permettant de générer les graphiques
  présents dans `docs/`.
- **Tests** : génération d'une partie des tests du dossier `test/`.

## Répartition du travail

### Rayan Izerkhef
- Conception et implémentation des classes du menu en mode manuel
- Définition des classes de saisie
- Tests unitaires du projet (partie 2)
- Conception et définition de l'architecture
- Simulations de performance (`optimisationtests`) et calibrage des paramètres
- Implémentation d'heuristiques et évaluation de l'apport de chacune (optimisation de l'algorithme)
- Script d'installation de JUnit
- Création des diagrammes de classes

### Mehdi Ait Taleb
- Conception et définition de l'architecture du projet
- Conception et implémentation de l'ensemble des fonctionnalités liées à la gestion des fichiers : lecture, vérification et sauvegarde (`projet.io`)
- Conception et implémentation du menu du mode fichier (`MenuModeFichier`)
- Implémentation de certaines exceptions (`projet.exceptions`)
- Amélioration de l'algorithme de résolution par l'ajout d'heuristiques (`SolverPrincipalOptimiser`)
- Réalisation de simulations de performance (`optimisationtests`) et calibrage des paramètres
- Amélioration de la conception globale du projet
- Débogage et amélioration de certaines méthodes (calcul du coût, saisie, etc.)
- Rédaction du document `explication_algorithme_optimisation.pdf`

### Travail en commun
- La majorité du travail réalisé par Rayan Izerkhef et Mehdi Ait Taleb a été réfléchie et menée conjointement, sans répartition strictement cloisonnée entre l'un et l'autre.

### Amir Barça
- Partie 1 : 
  version 1 du menu 
  tests partie 1 
- Partie 2 : 
  implementation de la v1 de l'algo de resolution

Les aides reçues d'outils d'intelligence artificielle sont décrites dans la
section [Utilisation de l'intelligence artificielle](#utilisation-de-lintelligence-artificielle).
