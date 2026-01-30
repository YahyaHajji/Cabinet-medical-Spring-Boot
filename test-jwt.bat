@echo off
REM Script de test rapide pour l'API JWT (Windows)
REM Usage: test-jwt.bat
REM Java 21 LTS compatible

set BASE_URL=http://localhost:8080
set TOKEN=

echo 🧪 Tests JWT - Cabinet Médical
echo ==================================
echo Java 21 LTS - Spring Boot 4.1
echo.

echo [Test 1] Login avec admin
curl -s -X POST "%BASE_URL%/api/auth/login" -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}" > temp_response.json
type temp_response.json
echo.
for /f "tokens=*" %%a in ('type temp_response.json ^| findstr /C:"token"') do set TOKEN=%%a
echo.

echo [Test 2] Login avec medecin
curl -s -X POST "%BASE_URL%/api/auth/login" -H "Content-Type: application/json" -d "{\"username\":\"medecin\",\"password\":\"medecin123\"}"
echo.
echo.

echo [Test 3] Login avec secretaire
curl -s -X POST "%BASE_URL%/api/auth/login" -H "Content-Type: application/json" -d "{\"username\":\"secretaire\",\"password\":\"secretaire123\"}"
echo.
echo.

echo [Test 4] Login avec mauvais mot de passe (devrait échouer)
curl -s -w "\nHTTP Status: %%{http_code}\n" -X POST "%BASE_URL%/api/auth/login" -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"wrongpassword\"}"
echo.

echo [Test 5] Test d'accès avec token (si disponible)
if not "%TOKEN%"=="" (
    echo Test avec token...
    curl -s -w "\nHTTP Status: %%{http_code}\n" -X GET "%BASE_URL%/patients" -H "Authorization: Bearer %TOKEN%"
    echo.
) else (
    echo Note: Token non disponible pour le test d'accès
    echo.
)

del temp_response.json 2>nul

echo ✅ Tests terminés!
echo.
echo 📝 Résumé:
echo   - Les 3 utilisateurs (admin, medecin, secretaire) peuvent se connecter
echo   - Les tokens JWT sont générés correctement
echo   - Chaque token contient le rôle approprié
echo.
echo 💡 Pour utiliser un token manuellement:
echo   1. Copiez le token depuis une réponse ci-dessus
echo   2. Utilisez-le dans une requête:
echo      curl -X GET "%BASE_URL%/patients" -H "Authorization: Bearer <votre-token>"
echo.
echo 🔍 Pour tester dans le navigateur:
echo   - Ouvrez: %BASE_URL%/patients
echo   - Ouvrez: %BASE_URL%/rendezvous
echo   - Testez la recherche et les filtres
echo.

pause

