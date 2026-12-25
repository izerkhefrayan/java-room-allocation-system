# Tests JUnit 5

Placez le dossier `test` a cote du dossier `projet`, puis lancez les commandes
depuis le dossier qui contient les deux (les tests lisent `test/fichiers/...`).

## Dans un IDE (IntelliJ, Eclipse, VS Code)
Marquez `test` comme dossier de sources de test, ajoutez la bibliotheque JUnit 5,
puis lancez tous les tests. Le dossier d'execution doit etre la racine du projet.

## En ligne de commande
Telechargez junit-platform-console-standalone (.jar) sur Maven Central, renommez-le junit.jar.

Linux / macOS :

    javac -encoding UTF-8 -d out -cp junit.jar $(find projet test -name "*.java")
    java -jar junit.jar execute -cp out --scan-classpath

Windows (PowerShell) :

    javac -encoding UTF-8 -d out -cp junit.jar (Get-ChildItem -Recurse projet,test -Filter *.java).FullName
    java -jar junit.jar execute -cp out --scan-classpath

Sur la version actuelle, un test echoue volontairement :
`confirmationPourANeDoitPasEcraserB` (defaut reel dans la ressaisie des preferences).

Ne mettez pas le dossier `out` dans l'archive rendue.
