# BiblioJDBCL3 - Gestion des livres (Licence 3)

Application Java console de gestion d'une bibliotheque universitaire (livres, auteurs,
categories, etudiants, emprunts, statistiques). Persistance en JDBC pur, sans ORM.

## Prerequis

- Java 17 ou superieur
- Maven 3.9+ (ou le Maven integre a IntelliJ IDEA)
- Docker Desktop (pour PostgreSQL)
- Git

## Creation de la base de donnees

Le fichier `docker-compose.yml` demarre PostgreSQL 16 et charge automatiquement
`sql/schema-postgres.sql` puis `sql/data.sql` au premier demarrage :

```
docker compose up -d postgres
```

Pour repartir d'une base vide : `docker compose down -v` puis relancer la commande ci-dessus.

Pour MySQL, utiliser `docker compose up -d mysql`, puis changer `db.url` dans `db.properties`
et ajouter la dependance `com.mysql:mysql-connector-j` dans `pom.xml`.

## Configuration de db.properties

Copier le fichier d'exemple, puis l'adapter si besoin :

```
copy src\main\resources\db.properties.example src\main\resources\db.properties
```

Contenu par defaut :

```
db.url=jdbc:postgresql://localhost:5432/biblio_l3
db.user=biblio
db.password=biblio
```

Le fichier `db.properties` n'est pas versionne (voir `.gitignore`).

## Lancement

```
mvn compile exec:java
```

Dans IntelliJ : clic droit sur `Main` puis **Run 'Main.main()'**.

## Tests

```
mvn test
```

Les tests necessitent la base demarree avec `data.sql`. Le test `LoanServiceTest` verifie
qu'un emprunt refuse ne modifie ni la table `loan` ni le stock des livres (rollback).

## Construction

```
mvn clean package
```

## Architecture

```
src/main/java/sn/isi/biblio/
  Main.java
  config/     DatabaseConnection (lit db.properties)
  model/      Category, Author, Book, Student, Loan, BookDetail, StatRow
  dao/        interfaces et implementations JDBC (GenericDao, PreparedStatement)
  service/    regles metier, transactions (LoanService)
  ui/         menus console
  exception/  DaoException, BusinessRuleException
sql/          schema-postgres.sql, schema-mysql.sql, data.sql
```

## Fonctionnalites

1. Categories : ajout, modification, suppression (refusee si elle contient des livres), liste avec nombre de livres.
2. Auteurs : CRUD, recherche partielle insensible a la casse, livres d'un auteur.
3. Livres : CRUD, association d'un auteur, recherche (titre, ISBN, auteur, categorie), detail avec JOIN.
4. Etudiants : CRUD, recherche par matricule ou nom, historique des emprunts.
5. Emprunts : regles metier (stock, 3 emprunts maximum, aucun retard), emprunt et retour en transaction
   (`commit` / `rollback`), liste des emprunts en cours et en retard, penalite de 100 FCFA par jour de retard.
6. Statistiques calculees en SQL : 5 livres les plus empruntes, emprunts par categorie,
   5 etudiants les plus actifs, taux d'occupation du fonds.

## Auteur

Khadija Kane - Licence 3 Genie Logiciel, ISI Dakar