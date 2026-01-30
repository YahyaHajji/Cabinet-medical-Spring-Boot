# 🚀 Guide de Déploiement - Cabinet Médical

Ce document fournit les instructions pour déployer l'application Cabinet Médical en production.

## 📋 Prérequis

- **Java 21** ou supérieur
- **Maven 3.8+**
- **MySQL 8.0+**
- **Serveur d'application** (Tomcat, ou exécution standalone avec Spring Boot)

## 🔧 Configuration de Production

### 1. Base de données

Créez la base de données de production :

```sql
CREATE DATABASE cabinet_medical_db_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Configuration application.properties

Créez un fichier `application-prod.properties` :

```properties
# Base de données de production
spring.datasource.url=jdbc:mysql://localhost:3306/cabinet_medical_db_prod
spring.datasource.username=votre_username_prod
spring.datasource.password=votre_password_prod

# JPA - Production
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# Thymeleaf - Cache activé en production
spring.thymeleaf.cache=true

# Logging - Production
logging.level.com.cabinetmedical=INFO
logging.level.org.springframework.security=WARN
logging.file.name=logs/cabinet-medical.log
logging.file.max-size=10MB
logging.file.max-history=30

# Sécurité - Production
# Désactiver la création automatique d'utilisateurs de test
# Commenter ou supprimer le bean DataTestConfig en production
```

### 3. Variables d'environnement

Pour une meilleure sécurité, utilisez des variables d'environnement :

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/cabinet_medical_db_prod
export SPRING_DATASOURCE_USERNAME=username
export SPRING_DATASOURCE_PASSWORD=password
```

## 🏗 Build de Production

### Option 1: JAR exécutable (Recommandé)

```bash
# Compiler le projet
mvn clean package -DskipTests

# Le JAR sera créé dans target/cabinetmedical-0.0.1-SNAPSHOT.jar

# Exécuter avec le profil de production
java -jar target/cabinetmedical-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### Option 2: WAR pour Tomcat

1. Modifiez `pom.xml` pour changer le packaging en `war`
2. Créez une classe qui étend `SpringBootServletInitializer`
3. Build le WAR : `mvn clean package`
4. Déployez le WAR sur Tomcat

## 🔒 Sécurité en Production

### 1. Désactiver les données de test

En production, commentez ou supprimez le bean `DataTestConfig` :

```java
// @Configuration
// public class DataTestConfig { ... }
```

### 2. Changer les mots de passe par défaut

Assurez-vous que tous les utilisateurs ont des mots de passe forts et uniques.

### 3. Configuration HTTPS

Configurez HTTPS avec un certificat SSL valide :

```properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=password
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
```

### 4. Headers de sécurité

Ajoutez des headers de sécurité dans `SecurityConfig` :

```java
.headers(headers -> headers
    .contentSecurityPolicy("default-src 'self'")
    .frameOptions().deny()
    .xssProtection().block()
)
```

## 📊 Monitoring

### Logs

Les logs sont configurés pour être écrits dans `logs/cabinet-medical.log`.

### Health Check

Spring Boot Actuator peut être ajouté pour le monitoring :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

## 🐳 Docker (Optionnel)

Créez un `Dockerfile` :

```dockerfile
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/cabinetmedical-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

Build et exécution :

```bash
docker build -t cabinet-medical .
docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=... cabinet-medical
```

## ✅ Checklist de Déploiement

- [ ] Base de données créée et configurée
- [ ] Variables d'environnement configurées
- [ ] Application compilée avec le profil de production
- [ ] Données de test désactivées
- [ ] Mots de passe changés
- [ ] HTTPS configuré (si nécessaire)
- [ ] Logs configurés
- [ ] Monitoring en place
- [ ] Backup de la base de données planifié
- [ ] Tests de charge effectués

## 🔄 Mise à jour

Pour mettre à jour l'application :

1. Arrêter l'application
2. Sauvegarder la base de données
3. Déployer la nouvelle version
4. Vérifier les logs
5. Tester les fonctionnalités critiques

---

**Note** : Ce guide est une base. Adaptez-le selon vos besoins spécifiques de production.
