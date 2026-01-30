# 🧪 GUIDE DE TEST - CABINET MÉDICAL

## 📋 Table des matières

1. [Tests dans le navigateur (MVC/Thymeleaf)](#tests-navigateur)
2. [Tests API JWT (Postman/cURL)](#tests-api-jwt)
3. [Tests de sécurité](#tests-securite)
4. [Checklist complète](#checklist)

---

## 🌐 Tests dans le navigateur (MVC/Thymeleaf) {#tests-navigateur}

### ✅ Test 1 : Page d'accueil

**URL** : `http://localhost:8080/`

**Attendu** :

- Page d'accueil s'affiche
- Pas d'erreur 403/401

---

### ✅ Test 2 : Liste des patients

**URL** : `http://localhost:8080/patients`

**Attendu** :

- Tableau avec la liste des patients
- Bouton "➕ Ajouter patient" visible
- Actions : ✏️ (modifier) et 🗑️ (supprimer) pour chaque patient

**Actions à tester** :

1. Cliquer sur "➕ Ajouter patient"
2. Remplir le formulaire et sauvegarder
3. Vérifier que le patient apparaît dans la liste
4. Cliquer sur ✏️ pour modifier
5. Cliquer sur 🗑️ pour supprimer (confirmation)

---

### ✅ Test 3 : Recherche de patients

**URL** : `http://localhost:8080/patients`

**Actions à tester** :

1. Entrer un nom dans le champ de recherche (ex: "Dupont")
2. Cliquer sur "🔍 Rechercher"
3. Vérifier que seuls les patients correspondants s'affichent
4. Cliquer sur "🔄 Réinitialiser" pour voir tous les patients

**Test avec données** :

- Rechercher "Dupont" → doit trouver Jean Dupont
- Rechercher "Martin" → doit trouver Marie Martin
- Rechercher "XYZ" → aucun résultat

---

### ✅ Test 4 : Liste des rendez-vous

**URL** : `http://localhost:8080/rendezvous`

**Attendu** :

- Tableau avec la liste des rendez-vous
- Colonnes : Date, Heure, Statut, Patient, Actions

**Actions à tester** :

1. Cliquer sur "➕ Nouveau RDV"
2. Sélectionner un patient
3. Choisir une date, heure et statut
4. Sauvegarder et vérifier dans la liste

---

### ✅ Test 5 : Filtrage des rendez-vous par date

**URL** : `http://localhost:8080/rendezvous`

**Actions à tester** :

1. Sélectionner une date dans le filtre
2. Cliquer sur "🔍 Filtrer"
3. Vérifier que seuls les RDV de cette date s'affichent
4. Cliquer sur "🔄 Réinitialiser"

**Test avec données** :

- Filtrer par la date d'aujourd'hui + 1 jour
- Filtrer par une date sans RDV → liste vide

---

### ✅ Test 6 : Consultations

**URL** : `http://localhost:8080/consultations`

**Actions à tester** :

1. Voir la liste des consultations
2. Ajouter une nouvelle consultation
3. Associer à un rendez-vous (optionnel)
4. Sélectionner un médecin
5. Voir les ordonnances d'une consultation

---

### ✅ Test 7 : Ordonnances

**URL** : `http://localhost:8080/ordonnances`

**Actions à tester** :

1. Voir la liste des ordonnances
2. Créer une ordonnance depuis une consultation
3. Créer une ordonnance indépendante

---

## 🔐 Tests API JWT (Postman/cURL) {#tests-api-jwt}

### ✅ Test 1 : Login et obtention du token JWT

#### Avec cURL :

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### Avec Postman :

1. **Méthode** : POST
2. **URL** : `http://localhost:8080/api/auth/login`
3. **Headers** : `Content-Type: application/json`
4. **Body** (raw JSON) :

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Réponse attendue** :

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "role": "ADMIN"
}
```

**✅ Vérifier** :

- Status code : `200 OK`
- Token présent dans la réponse
- Username et role corrects

---

### ✅ Test 2 : Utiliser le token JWT pour accéder aux endpoints

#### Avec cURL :

```bash
# 1. Obtenir le token (copier depuis la réponse précédente)
TOKEN="votre-token-jwt-ici"

# 2. Utiliser le token dans une requête
curl -X GET http://localhost:8080/api/patients \
  -H "Authorization: Bearer $TOKEN"
```

#### Avec Postman :

1. **Méthode** : GET
2. **URL** : `http://localhost:8080/api/patients` (si vous avez un endpoint REST)
3. **Headers** :
   - `Authorization: Bearer <votre-token>`

**✅ Vérifier** :

- Status code : `200 OK` ou `401 Unauthorized` (selon la configuration)
- Les données sont retournées si authentifié

---

### ✅ Test 3 : Tester avec différents utilisateurs

**Test avec MEDECIN** :

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "medecin",
    "password": "medecin123"
  }'
```

**Test avec SECRETAIRE** :

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "secretaire",
    "password": "secretaire123"
  }'
```

**✅ Vérifier** :

- Chaque utilisateur obtient un token différent
- Le rôle dans la réponse correspond au rôle de l'utilisateur

---

### ✅ Test 4 : Token invalide/expiré

**Test avec token invalide** :

```bash
curl -X GET http://localhost:8080/api/patients \
  -H "Authorization: Bearer token-invalide-123"
```

**✅ Attendu** :

- Status code : `401 Unauthorized` ou `403 Forbidden`
- Message d'erreur approprié

---

## 🔒 Tests de sécurité {#tests-securite}

### ✅ Test 1 : Accès sans authentification

**Test** : Accéder à une page protégée sans être connecté

**URLs à tester** :

- `http://localhost:8080/admin/**` → Doit rediriger vers `/login` ou retourner 403
- `http://localhost:8080/medecin/**` → Doit rediriger vers `/login` ou retourner 403
- `http://localhost:8080/secretaire/**` → Doit rediriger vers `/login` ou retourner 403

**✅ Attendu** :

- Redirection vers `/login` ou erreur 403
- Pas d'accès aux données

---

### ✅ Test 2 : Accès avec mauvais rôle

**Scénario** : Un utilisateur SECRETAIRE essaie d'accéder à `/admin/**`

**Test** :

1. Se connecter avec `secretaire` / `secretaire123`
2. Essayer d'accéder à `http://localhost:8080/admin/**`

**✅ Attendu** :

- Erreur 403 Forbidden
- Message d'accès refusé

---

### ✅ Test 3 : Page de login

**URL** : `http://localhost:8080/login`

**Actions à tester** :

1. Accéder à la page de login
2. Entrer des identifiants incorrects
3. Vérifier le message d'erreur
4. Entrer les bons identifiants
5. Vérifier la redirection

**✅ Attendu** :

- Formulaire de login s'affiche
- Erreur si identifiants incorrects
- Redirection après login réussi

---

### ✅ Test 4 : Logout

**Test** :

1. Se connecter
2. Accéder à `/logout` ou cliquer sur logout
3. Vérifier la déconnexion

**✅ Attendu** :

- Redirection vers `/login?logout`
- Message de déconnexion
- Plus d'accès aux pages protégées

---

## 📝 Checklist complète {#checklist}

### Semaine 2 - Fonctionnalités MVC

- [ ] Page d'accueil accessible
- [ ] Liste des patients fonctionne
- [ ] Ajout de patient fonctionne
- [ ] Modification de patient fonctionne
- [ ] Suppression de patient fonctionne
- [ ] Recherche de patient par nom fonctionne
- [ ] Liste des rendez-vous fonctionne
- [ ] Ajout de rendez-vous fonctionne
- [ ] Filtrage des rendez-vous par date fonctionne
- [ ] Liste des consultations fonctionne
- [ ] Ajout de consultation fonctionne
- [ ] Liste des ordonnances fonctionne

### Semaine 3 - Sécurité JWT

- [ ] Endpoint `/api/auth/login` fonctionne
- [ ] Token JWT est généré correctement
- [ ] Token contient username et role
- [ ] Token peut être utilisé pour authentifier les requêtes
- [ ] Filtre JWT intercepte les requêtes
- [ ] Accès refusé sans token
- [ ] Accès refusé avec token invalide
- [ ] Accès refusé avec token expiré
- [ ] Utilisateurs de test créés automatiquement
- [ ] Login avec admin fonctionne
- [ ] Login avec medecin fonctionne
- [ ] Login avec secretaire fonctionne

### Sécurité par rôle

- [ ] `/admin/**` accessible uniquement par ADMIN
- [ ] `/medecin/**` accessible par MEDECIN et ADMIN
- [ ] `/secretaire/**` accessible par SECRETAIRE et ADMIN
- [ ] Accès refusé avec mauvais rôle

---

## 🛠️ Outils recommandés

### Pour tester l'API JWT :

1. **Postman** (recommandé) : https://www.postman.com/
2. **cURL** : Inclus dans la plupart des systèmes
3. **Thunder Client** (VS Code extension)
4. **HTTPie** : `pip install httpie` puis `http POST localhost:8080/api/auth/login username=admin password=admin123`

### Pour tester dans le navigateur :

1. **Chrome DevTools** : F12 → Network tab pour voir les requêtes
2. **Application tab** : Pour voir les cookies/sessions
3. **Console** : Pour voir les erreurs JavaScript

---

## 🐛 Dépannage

### Problème : Token JWT non accepté

**Solution** :

- Vérifier que le header est : `Authorization: Bearer <token>`
- Vérifier que le token n'est pas expiré (24h par défaut)
- Vérifier les logs pour les erreurs de validation

### Problème : 401 Unauthorized

**Solution** :

- Vérifier que le token est bien inclus dans le header
- Vérifier que le format est correct : `Bearer <token>`
- Vérifier que l'utilisateur existe toujours en DB

### Problème : 403 Forbidden

**Solution** :

- Vérifier que l'utilisateur a le bon rôle
- Vérifier la configuration dans `SecurityConfig`
- Vérifier les logs pour plus de détails

### Problème : Utilisateurs non créés

**Solution** :

- Vérifier les logs au démarrage
- Vérifier que `DataTestConfig` est bien chargé
- Vérifier la connexion à la base de données

---

## 📊 Exemple de session de test complète

### 1. Démarrer l'application

```bash
mvn spring-boot:run
```

### 2. Vérifier les logs

Chercher dans les logs :

```
✅ Utilisateur créé: admin / admin123 (ADMIN)
✅ Utilisateur créé: medecin / medecin123 (MEDECIN)
✅ Utilisateur créé: secretaire / secretaire123 (SECRETAIRE)
```

### 3. Tester le login JWT

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 4. Copier le token et tester un endpoint

```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
curl -X GET http://localhost:8080/patients \
  -H "Authorization: Bearer $TOKEN"
```

### 5. Tester dans le navigateur

- Ouvrir `http://localhost:8080/patients`
- Tester la recherche
- Tester l'ajout/modification

---

**Bon test ! 🚀**
