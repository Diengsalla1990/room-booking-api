# 🏢 Room Booking API

API REST de gestion de réservation de salles de réunion, développée avec Spring Boot 3 et Java 21.

## 🛠️ Stack technique

- **Java 21** — Virtual Threads, Records
- **Spring Boot 3.3**
- **Spring Security 6** — JWT + Refresh Token
- **MySQL** — JPA / Hibernate
- **Swagger / OpenAPI 3** — Documentation interactive
- **JUnit 5 / Mockito / Testcontainers** — Tests

## ✨ Fonctionnalités

- Authentification par **email ou username** avec confirmation de mot de passe
- Système **JWT** avec Access Token (15min) + Refresh Token (7j)
- Gestion des **salles de réunion** (CRUD admin)
- Réservation de créneaux avec **détection de chevauchement**
- **Pagination et filtres** sur les salles et réservations
- **Rôles** USER / ADMIN
- **Swagger UI** pour tester l'API

## 🚀 Lancer le projet

### Prérequis
- Java 21
- MySQL 8
- Maven

### Configuration
Crée la base de données :
```sql
CREATE DATABASE room_booking;
```

Configure `src/main/resources/application.yml` :
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/room_booking
    username: root
    password: ton_mot_de_passe
```

### Démarrage
```bash
mvn spring-boot:run
```

L'API est disponible sur `http://localhost:8080`
La documentation Swagger : `http://localhost:8080/swagger-ui/index.html`

## 📋 Endpoints principaux

| Méthode | URL | Accès | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Inscription |
| POST | `/api/auth/login` | Public | Connexion |
| POST | `/api/auth/refresh` | Public | Rafraîchir le token |
| POST | `/api/auth/logout` | Public | Déconnexion |
| GET | `/api/rooms` | Authentifié | Liste des salles |
| POST | `/api/rooms` | Admin | Créer une salle |
| POST | `/api/bookings` | Authentifié | Créer une réservation |
| PATCH | `/api/bookings/{id}/cancel` | Authentifié | Annuler |
| GET | `/api/bookings/my` | Authentifié | Mes réservations |

## 🧪 Tests
```bash
mvn test
```