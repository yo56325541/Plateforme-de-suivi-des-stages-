# Gestion des stages — IIT

Application Spring Boot de gestion des stages et du suivi des étudiants : interface Thymeleaf (SSR), API REST et tableaux rendus côté client (CSR), persistance MariaDB/MySQL.

## Lancer avec XAMPP

1. Démarrer MySQL dans XAMPP.
2. La base `gestion_stages` est créée automatiquement si elle n'existe pas (`root`, mot de passe vide, port `3306`).
3. Depuis ce dossier :

```bash
mvn spring-boot:run
```

4. Ouvrir http://localhost:8080

| Rôle | Identifiant | Mot de passe |
| --- | --- | --- |
| Administrateur pédagogique | `admin` | `admin123` |
| Enseignant encadrant | `ENS001` ou `ENS002` | `ens123` |
| Étudiant stagiaire | `ETU2026001`, `ETU2026002` ou `ETU2026003` | `etu123` |

Les comptes créés ensuite utilisent le matricule comme identifiant. Sans mot de passe saisi, l'étudiant reçoit `etu123` et l'enseignant `ens123`.

## Partie CSR

Dans le tableau de bord de l'administrateur, les onglets Stages, Étudiants, Enseignants et Entreprises sont rendus dans le navigateur par `static/js/tableaux.js` : ils chargent les données avec `GET /api/tableau` et envoient les créations et suppressions à l'API.

## Sécurité

| Partie | Approche | Fonctionnement |
| --- | --- | --- |
| Pages Thymeleaf | Stateful | Formulaire `/login`, session et protection CSRF |
| API `/api/**` | Stateless | Jeton JWT dans l'en-tête `Authorization: Bearer <jeton>`, aucune session |

Obtenir un jeton, puis appeler l'API (avec `curl` ou l'outil ARC) :

```bash
curl -d "username=admin&password=admin123" http://localhost:8080/auth/login
curl -H "Authorization: Bearer <jeton>" http://localhost:8080/api/tableau
```

Un jeton est valable une heure (`jwt.duree`). La clé de signature vient de la variable d'environnement `JWT_SECRET` (32 caractères ou plus). Sans elle, une clé aléatoire est créée à chaque démarrage et les anciens jetons ne sont plus acceptés.

## Client PHP

Le dossier `client-php` contient une petite application séparée qui utilise l'API avec un jeton JWT : connexion, liste des stages, ajout, modification et suppression d'une entreprise. L'application Spring Boot doit être démarrée.

```bash
C:\xampp\php\php.exe -S localhost:8000 -t client-php
```

Ouvrir ensuite http://localhost:8000. La variable `API_URL` permet d'indiquer une autre adresse que `http://localhost:8080`.

## Tests

```bash
mvn test
```

Les tests utilisent H2 et ne touchent pas à la base XAMPP.

## Docker

Le fichier `docker-compose.yml` démarre une MariaDB dédiée sur le port `3307` (pour laisser le port `3306` à XAMPP) et l'application sur http://localhost:8081.

```bash
docker compose up --build
```

## Rapport

Le rapport d'architecture est dans `RAPPORT.md`.
