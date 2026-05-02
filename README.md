# Jeu Parking

Projet J2EE en `Spring MVC` classique, sans Spring Boot, avec `Thymeleaf` et `MySQL`.

## Fonctionnalités

- Grille 6x6 de type Rush Hour / Parking
- Objectif : sortir la voiture rouge par la droite
- Trois niveaux : facile, moyen, difficile
- Score dynamique : `1000 - (mouvements * 10)`
- Sauvegarde et reprise des parties en base MySQL
- Interface 100% serveur, sans JavaScript

## Prérequis

- Java 17
- Maven 3.9+
- MySQL 8+
- Tomcat 9

Tomcat 9 est le bon choix ici car le projet utilise `javax.servlet`. Tomcat 10+ demanderait une migration vers `jakarta.servlet`.

## Base de données

1. Crée la base et la table avec [src/main/resources/schema.sql](/d:/univ/J2EE/projet_jeu/src/main/resources/schema.sql:1)
2. Pour un test rapide local, tu peux modifier [src/main/resources/database.properties](/d:/univ/J2EE/projet_jeu/src/main/resources/database.properties:1)
3. Pour Tomcat, il vaut mieux utiliser un fichier externe dans `conf/parking-game.properties`

Le projet est déjà préparé pour lire les propriétés dans cet ordre :

1. `classpath:database.properties`
2. `${catalina.base}/conf/parking-game.properties`

Le fichier externe Tomcat surcharge donc celui embarqué dans le WAR.

Exemple prêt à copier : [config/tomcat/parking-game.properties.example](/d:/univ/J2EE/projet_jeu/config/tomcat/parking-game.properties.example:1)

## Build

```bash
mvn clean package
```

Le fichier WAR généré se trouve dans `target/parking-game.war`.

## Configuration Tomcat

### Option simple : dépôt direct dans `webapps`

1. Génère le WAR avec `mvn clean package`
2. Copie `target/parking-game.war` dans `TOMCAT_HOME\webapps\`
3. Copie `config/tomcat/parking-game.properties.example` vers `TOMCAT_HOME\conf\parking-game.properties`
4. Modifie `db.url`, `db.username` et `db.password`
5. Démarre Tomcat avec `TOMCAT_HOME\bin\startup.bat`

cd D:\univ\J2EE\apache-tomcat-9.0.117\bin
.\startup.bat

6. Ouvre `http://localhost:8080/parking-game`

### Option Tomcat Manager

Si tu veux déployer via l'interface Manager :

1. Ajoute un utilisateur manager dans `TOMCAT_HOME\conf\tomcat-users.xml`
2. Tu peux partir de [config/tomcat/tomcat-users.xml.example](/d:/univ/J2EE/projet_jeu/config/tomcat/tomcat-users.xml.example:1)
3. Redémarre Tomcat
4. Ouvre `http://localhost:8080/manager/html`
5. Déploie le fichier `target/parking-game.war`

Pense à changer le mot de passe de l'exemple avant usage réel.

## Arborescence utile côté Tomcat

```text
apache-tomcat-9.x/
├── bin/
├── conf/
│   ├── parking-game.properties
│   └── tomcat-users.xml
└── webapps/
    └── parking-game.war
```

## Images

Des SVG de démonstration sont fournis dans `src/main/webapp/resources/images/`.
Tu peux les remplacer directement par tes propres images en gardant les mêmes noms de fichiers.

http://localhost:8080/parking-game


Copy-Item -Path .\target\parking-game.war -Destination D:\univ\J2EE\apache-tomcat-9.0.117\webapps\ -Force


mvn clean package

cd D:\univ\J2EE\apache-tomcat-9.0.117\bin
.\startup.bat