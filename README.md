# Prestavice (backend)

API REST de Prestavice, qui met en relation les citoyens et les artisans.

## Technologies

Java 21, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL 8.4, Swagger, Docker

## Configuration

Profils : `dev` (par défaut) et `prod` (`SPRING_PROFILES_ACTIVE=prod`).

Fichier `.env` à la racine, à ne jamais versionner :

```
DATASOURCE_URL=jdbc:mysql://db:3306/presta?allowPublicKeyRetrieval=true&useSSL=false
MYSQL_DATABASE=presta
MYSQL_USER=presta
MYSQL_PASSWORD=
MYSQL_ROOT_PASSWORD=
JWT_SECRET=
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

## Développement

```bash
docker compose up -d db
./mvnw spring-boot:run
```

Définissez `DB_PASSWORD` (même valeur que `MYSQL_PASSWORD`) et `JWT_SECRET` dans votre terminal ou votre IDE : Spring ne lit pas `.env` seul.

## Déploiement

```bash
docker compose up -d --build
docker compose logs -f app
```

L’API écoute sur le port **8082**. Au premier démarrage sur une base vide, `ddl-auto` doit permettre la création des tables (`update`), puis repasser à `validate`. Les rôles par défaut sont créés par `RoleSeeder`.

## Authentification

| Méthode | Route | Rôle |
|---|---|---|
| POST | `/api/v1/auth/register` | Inscription |
| POST | `/api/v1/auth/login` | Connexion |
| GET | `/api/v1/auth/user` | Utilisateur connecté |

Les routes protégées attendent un jeton JWT (`Authorization: Bearer <jeton>`).