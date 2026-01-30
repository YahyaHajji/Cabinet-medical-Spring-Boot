#!/bin/bash

# Script de test rapide pour l'API JWT
# Usage: ./test-jwt.sh

BASE_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}🧪 Tests JWT - Cabinet Médical${NC}"
echo "=================================="
echo ""

# Test 1: Login avec admin
echo -e "${YELLOW}Test 1: Login avec admin${NC}"
RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

TOKEN=$(echo $RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
  echo -e "${RED}❌ Échec: Token non reçu${NC}"
  echo "Réponse: $RESPONSE"
  exit 1
else
  echo -e "${GREEN}✅ Succès: Token reçu${NC}"
  echo "Token: ${TOKEN:0:50}..."
  echo ""
fi

# Test 2: Login avec medecin
echo -e "${YELLOW}Test 2: Login avec medecin${NC}"
RESPONSE2=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "medecin",
    "password": "medecin123"
  }')

TOKEN2=$(echo $RESPONSE2 | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN2" ]; then
  echo -e "${RED}❌ Échec: Token non reçu${NC}"
else
  echo -e "${GREEN}✅ Succès: Token reçu${NC}"
  echo ""
fi

# Test 3: Login avec secretaire
echo -e "${YELLOW}Test 3: Login avec secretaire${NC}"
RESPONSE3=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "secretaire",
    "password": "secretaire123"
  }')

TOKEN3=$(echo $RESPONSE3 | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN3" ]; then
  echo -e "${RED}❌ Échec: Token non reçu${NC}"
else
  echo -e "${GREEN}✅ Succès: Token reçu${NC}"
  echo ""
fi

# Test 4: Login avec mauvais mot de passe
echo -e "${YELLOW}Test 4: Login avec mauvais mot de passe${NC}"
RESPONSE4=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "wrongpassword"
  }')

HTTP_CODE=$(echo $RESPONSE4 | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)

if [ "$HTTP_CODE" = "401" ] || [ "$HTTP_CODE" = "403" ]; then
  echo -e "${GREEN}✅ Succès: Accès refusé comme attendu (HTTP $HTTP_CODE)${NC}"
else
  echo -e "${RED}❌ Échec: Devrait retourner 401/403, mais a retourné HTTP $HTTP_CODE${NC}"
fi
echo ""

# Test 5: Utiliser le token pour accéder à une ressource
if [ ! -z "$TOKEN" ]; then
  echo -e "${YELLOW}Test 5: Utiliser le token pour accéder à /patients${NC}"
  RESPONSE5=$(curl -s -w "\nHTTP_CODE:%{http_code}" -X GET "$BASE_URL/patients" \
    -H "Authorization: Bearer $TOKEN")
  
  HTTP_CODE5=$(echo $RESPONSE5 | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)
  
  if [ "$HTTP_CODE5" = "200" ]; then
    echo -e "${GREEN}✅ Succès: Accès autorisé avec token (HTTP 200)${NC}"
  else
    echo -e "${YELLOW}⚠️  Note: HTTP $HTTP_CODE5 (peut être normal selon la configuration)${NC}"
  fi
  echo ""
fi

echo -e "${GREEN}✅ Tests terminés!${NC}"
echo ""
echo "Pour tester manuellement:"
echo "  curl -X POST $BASE_URL/api/auth/login -H 'Content-Type: application/json' -d '{\"username\":\"admin\",\"password\":\"admin123\"}'"
echo ""
echo "Copiez le token et utilisez-le:"
echo "  curl -X GET $BASE_URL/patients -H 'Authorization: Bearer <votre-token>'"

