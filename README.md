# 🏥 Système de Gestion de Cabinet Médical

Application web complète de gestion de cabinet médical développée avec **Spring Boot 4.1** et **Java 21 LTS**.

## 📋 Table des matières

- [Fonctionnalités](#-fonctionnalités)
- [Technologies](#-technologies)
- [Architecture](#-architecture)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Utilisation](#-utilisation)
- [Sécurité](#-sécurité)
- [Structure du projet](#-structure-du-projet)
- [Tests](#-tests)
- [Documentation](#-documentation)

## ✨ Fonctionnalités

### Gestion des entités
- ✅ **Patients** : CRUD complet avec recherche et pagination
- ✅ **Rendez-vous** : Gestion des rendez-vous avec filtrage par date et statut
- ✅ **Consultations** : Enregistrement et suivi des consultations médicales
- ✅ **Ordonnances** : Gestion des ordonnances liées aux consultations

### Sécurité
- ✅ **Authentification JWT** : Tokens JWT pour l'API REST
- ✅ **Authentification par formulaire** : Sessions pour l'interface web
- ✅ **Autorisation par rôle** : ADMIN, MEDECIN, SECRETAIRE
- ✅ **Protection CSRF** : Activée pour les endpoints MVC

### Interface utilisateur
- ✅ **Design moderne** : Interface responsive avec Tailwind CSS
- ✅ **Navigation intuitive** : Navbar responsive avec menu mobile
- ✅ **Notifications toast** : Messages de succès/erreur élégants
- ✅ **Pagination** : Navigation par pages pour les grandes listes
- ✅ **Recherche et filtres** : Recherche de patients, filtrage des rendez-vous

### Expérience utilisateur
- ✅ **Gestion d'erreurs globale** : Messages d'erreur user-friendly
- ✅ **Confirmations** : Dialogues de confirmation pour les actions critiques
- ✅ **Données de démonstration** : Utilisateurs et données de test automatiques

## 🛠 Technologies

### Backend
- **Spring Boot 4.1.0** : Framework principal
- **Java 21 LTS** : Langage de programmation
- **Spring Security 6.x** : Authentification et autorisation
- **Spring Data JPA** : Accès aux données
- **JWT (jjwt 0.12.5)** : Tokens d'authentification
- **Lombok** : Réduction du code boilerplate

### Frontend
- **Thymeleaf** : Moteur de templates
- **Tailwind CSS** : Framework CSS utilitaire
- **JavaScript** : Interactivité côté client

### Base de données
- **MySQL 8.0+** : Base de données relationnelle

### Outils
- **Maven** : Gestion des dépendances
- **Spring Boot DevTools** : Développement rapide

## 🏗 Architecture

L'application suit une architecture **MVC (Model-View-Controller)** avec séparation claire des responsabilités :

```
Web Layer (Controller)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
Database (MySQL)
```

### Packages

```
com.cabinetmedical/
├── controller/      # Contrôleurs MVC et REST
├── service/         # Logique métier
├── repository/      # Accès aux données (JPA)
├── entity/          # Entités JPA
├── dto/             # Data Transfer Objects (Records)
├── security/        # Configuration sécurité et JWT
├── config/          # Configuration Spring
└── exception/       # Gestion des exceptions
```

## 📦 Prérequis

- **Java 21** ou supérieur
- **Maven 3.8+**
- **MySQL 8.0+**
- **IDE** (IntelliJ IDEA, Eclipse, VS Code)

## 🚀 Installation

### 1. Cloner le projet

```bash
git clone <repository-url>
cd cabinetmedical
```

### 2. Créer la base de données

```sql
CREATE DATABASE cabinet_medical_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configurer la base de données

Éditez `src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cabinet_medical_db
spring.datasource.username=votre_username
spring.datasource.password=votre_password
```

### 4. Compiler et exécuter

```bash
# Compiler le projet
mvn clean install

# Lancer l'application
mvn spring-boot:run
```

L'application sera accessible sur : **http://localhost:8080**

## ⚙️ Configuration

### Application Properties

Les principales configurations se trouvent dans `application.properties` :

```properties
# Base de données
spring.datasource.url=jdbc:mysql://localhost:3306/cabinet_medical_db
spring.datasource.username=root
spring.datasource.password=password

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Thymeleaf
spring.thymeleaf.cache=false

# Logging
logging.level.com.cabinetmedical=INFO
```

### Utilisateurs de test

L'application crée automatiquement des utilisateurs de test au démarrage :

| Rôle | Username | Password | Accès |
|------|----------|----------|-------|
| **ADMIN** | `admin` | `admin123` | Tous les accès |
| **MEDECIN** | `medecin` | `medecin123` | Patients, Rendez-vous, Consultations |
| **SECRETAIRE** | `secretaire` | `secretaire123` | Patients, Rendez-vous |

## 💻 Utilisation

### Interface Web

1. **Connexion** : Accédez à `/login` et connectez-vous avec un compte de test
2. **Navigation** : Utilisez la navbar pour accéder aux différentes sections
3. **Gestion** : CRUD complet pour toutes les entités
4. **Recherche** : Utilisez les formulaires de recherche pour filtrer les données

### API REST (JWT)

Pour utiliser l'API REST, vous devez d'abord obtenir un token JWT :

```bash
# Authentification
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Utiliser le token dans les requêtes suivantes
curl -X GET http://localhost:8080/api/patients \
  -H "Authorization: Bearer <votre-token>"
```

Voir `TESTING_GUIDE.md` pour plus de détails.

## 🔒 Sécurité

### Authentification

- **JWT** : Pour l'API REST
- **Form Login** : Pour l'interface web (sessions)

### Autorisation

Les rôles définissent les permissions :

- **ADMIN** : Accès complet à toutes les fonctionnalités
- **MEDECIN** : Gestion des patients, rendez-vous et consultations
- **SECRETAIRE** : Gestion des patients et rendez-vous

### Protection CSRF

- **Activée** : Pour tous les endpoints MVC
- **Désactivée** : Pour les endpoints API REST (utilisation de JWT)

## 📁 Structure du projet

```
cabinetmedical/
├── src/
│   ├── main/
│   │   ├── java/com/cabinetmedical/
│   │   │   ├── controller/          # Contrôleurs
│   │   │   ├── service/             # Services métier
│   │   │   ├── repository/          # Repositories JPA
│   │   │   ├── entity/              # Entités JPA
│   │   │   ├── dto/                 # DTOs (Records)
│   │   │   ├── security/            # Configuration sécurité
│   │   │   ├── config/              # Configuration Spring
│   │   │   └── exception/           # Gestion exceptions
│   │   └── resources/
│   │       ├── templates/           # Templates Thymeleaf
│   │       └── application.properties
│   └── test/                         # Tests unitaires
├── pom.xml                           # Configuration Maven
└── README.md                         # Ce fichier
```

## 🧪 Tests

### Tests manuels

Utilisez les scripts fournis :

```bash
# Windows
test-jwt.bat

# Linux/Mac
chmod +x test-jwt.sh
./test-jwt.sh
```

### Tests Postman

Importez la collection Postman (si disponible) pour tester l'API REST.

## 📚 Documentation

- **STATUS_REPORT.md** : Rapport de progression détaillé
- **TESTING_GUIDE.md** : Guide complet de test de l'API JWT
- **.cursorrules** : Règles de développement et best practices

## 🎯 Fonctionnalités futures

- [ ] Export PDF des ordonnances
- [ ] Calendrier interactif pour les rendez-vous
- [ ] Notifications par email
- [ ] Statistiques et rapports
- [ ] API REST complète avec documentation Swagger
- [ ] Tests unitaires et d'intégration complets

## 👥 Contribution

Ce projet est développé dans le cadre d'un projet académique (S7 JEE).

## 📄 Licence

Ce projet est à des fins éducatives.

---

**Développé avec ❤️ en utilisant Spring Boot 4.1 & Java 21**
