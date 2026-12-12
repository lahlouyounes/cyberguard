# CyberGuard

Gestion des incidents informatiques : Java 21, JavaFX (FXML), JDBC, MySQL, Maven.
Trois rôles : administrateur, technicien, utilisateur.

## Prérequis
JDK 21, Maven 3.9+, MySQL 8 (ou MariaDB via XAMPP, voir la note plus bas), et un accès Internet au premier build.

## 1. Base de données
Dans MySQL Workbench, ouvrir et exécuter **dans cet ordre** :
1. `database/creer_base.sql`
2. `database/schema.sql`
3. `database/donnees_demo.sql` (une seule fois)

En ligne de commande (Invite de commandes Windows, pas PowerShell, ou Linux/macOS) :

    mysql -u root -p < database/creer_base.sql
    mysql -u root -p --default-character-set=utf8mb4 < database/schema.sql
    mysql -u root -p --default-character-set=utf8mb4 < database/donnees_demo.sql

Si vos identifiants MySQL diffèrent : `src/main/resources/db.properties`.

Note XAMPP/MariaDB : le projet utilise le pilote MySQL. En cas de problème de connexion, utiliser MySQL 8.

## 2. Lancement

    mvn javafx:run

Dans IntelliJ ou Eclipse : importer comme projet Maven et exécuter `com.cyberguard.Lanceur`.

## Comptes de démonstration

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | admin@cyberguard.local | admin123 |
| Technicien | tech@cyberguard.local | tech123 |
| Utilisateur | user@cyberguard.local | user123 |

## Scénario de démonstration
1. Utilisateur : « Nouvel incident » → « Email de phishing », priorité Élevée.
2. Administrateur : Incidents → sélectionner → « Assigner ».
3. Technicien : « Prendre en charge », saisir la solution, « Marquer résolu ».
4. Administrateur : vérifier le tableau de bord, puis Rapports → « Exporter en PDF ».

## Tests

    mvn test

Ils utilisent une base H2 en mémoire : MySQL n'est pas nécessaire.

## Organisation
`models` → `dao` (SQL) → `services` (validation, droits, règles) → `controllers` → vues FXML.

Compléments par rapport au cahier des charges : vues `main`, `formulaire`, `rapports` et leurs contrôleurs,
`RapportService` (PDF), `PasswordUtils` (hachage PBKDF2), et un compteur « En cours » au tableau de bord.
La création de comptes ne fait pas partie du périmètre : les comptes viennent de la base.
