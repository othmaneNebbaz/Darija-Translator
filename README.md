# Darija Translator

Extension Chrome (Manifest V3) et API RESTful Spring Boot (Tomcat embarqué) permettant de traduire instantanément du texte sélectionné (anglais ou français) vers la **Darija marocaine** via l'API Google Gemini (`gemini-3.5-flash-lite`).

---

## Architecture du projet

```text
Darija-Translator/
├── .env.example                 # Modèle de configuration (GEMINI_API_KEY)
├── .env                         # Clé API locale (ignorée par Git)
├── .gitignore                   # Exclut .env, target/, .idea/, *.iml, .DS_Store
├── README.md
├── backend/                     # API RESTful Spring Boot (Tomcat embarqué) / Maven
│   ├── pom.xml
│   ├── http-tests/              # Tests HTTP (cURL, .http, collection Postman)
│   └── src/main/
│       ├── java/com/darija/translator/
│       │   ├── client/          # LlmClient (interface) & GeminiClient
│       │   ├── config/          # ApiKeyProvider (interface), EnvApiKeyProvider, SecurityConfig
│       │   ├── controller/      # TranslatorController (POST /api/translate)
│       │   ├── dto/             # TranslationRequest, TranslationResponse, ErrorResponse
│       │   ├── exception/       # GlobalExceptionHandler (@RestControllerAdvice)
│       │   └── service/         # TranslationService (interface) & DarijaTranslationService
│       └── resources/           # application.properties
└── extension/                   # Extension Chrome Manifest V3
    ├── manifest.json
    ├── background.js            # Service worker (sidePanel + contextMenus)
    ├── sidepanel.html
    ├── sidepanel.js             # Auto-capture sélection + appels API Basic Auth
    └── sidepanel.css
```

---

## 1. Configuration de la clé API Gemini

1. Copiez `.env.example` vers `.env` à la racine du projet (si ce n'est pas déjà fait) :
   ```bash
   cp .env.example .env
   ```
2. Renseignez votre clé API gratuite Google AI Studio dans `.env` :
   ```env
   GEMINI_API_KEY=votre_cle_gemini_ici
   ```
   > Le backend lit en priorité la variable d'environnement système `GEMINI_API_KEY`, puis charge automatiquement le fichier `.env` à la racine du projet. Le fichier `.env` est listé dans `.gitignore` et n'est jamais versionné.

---

## 2. Compiler et démarrer le backend (Spring Boot / Tomcat)

### Prérequis
- **Java 17+** (JDK)
- **Apache Maven 3.9+**

### Compilation et lancement (Tomcat embarqué)
Depuis le dossier `backend/` :
```bash
cd backend
mvn clean package
mvn spring-boot:run
```

Le serveur Tomcat démarre sur `http://localhost:8080` et expose l'endpoint :
- **URL** : `POST http://localhost:8080/api/translate`
- **Authentification** : HTTP Basic Auth (`admin` / `darija123`)
- **Modèle Gemini** : `gemini-3.5-flash-lite`

---

## 3. Tester l'API REST

Des requêtes prêtes à l'emploi se trouvent dans `backend/http-tests/` :
- `backend/http-tests/translate.http` (compatible IntelliJ IDEA / VS Code REST Client)
- `backend/http-tests/curl-tests.sh` (script cURL)
- `backend/http-tests/darija-translator.postman_collection.json` (collection Postman)

### Exemple rapide avec cURL

- **401 Unauthorized** (sans identifiants) :
  ```bash
  curl -i -X POST http://localhost:8080/api/translate \
    -H "Content-Type: application/json" \
    -d '{"text":"Bonjour","sourceLanguage":"fr"}'
  ```
- **200 OK** (français → Darija) :
  ```bash
  curl -i -X POST http://localhost:8080/api/translate \
    -u admin:darija123 \
    -H "Content-Type: application/json" \
    -d '{"text":"Bonjour, comment ça va ?","sourceLanguage":"fr"}'
  ```
- **400 Bad Request** (texte vide) :
  ```bash
  curl -i -X POST http://localhost:8080/api/translate \
    -u admin:darija123 \
    -H "Content-Type: application/json" \
    -d '{"text":"","sourceLanguage":"fr"}'
  ```

---

## 4. Charger et utiliser l'extension Chrome

1. Ouvrez Google Chrome et accédez à `chrome://extensions`.
2. Activez le **Mode développeur** (en haut à droite).
3. Cliquez sur **Charger l'extension non empaquetée** et sélectionnez le dossier `extension/` du projet.
4. Assurez-vous que le backend tourne sur `http://localhost:8080`.
5. **Utilisation** :
   - Sélectionnez un texte en français ou en anglais sur n'importe quelle page web, faites **clic droit → Traduire en Darija** : le Side Panel s'ouvre, colle automatiquement le texte sélectionné et lance la traduction.
   - Ou cliquez directement sur l'icône de l'extension : si du texte est sélectionné sur l'onglet actif, il est automatiquement capturé et traduit.
   - Les identifiants Basic Auth (`admin` / `darija123` par défaut) et l'URL du backend sont modifiables dans la section **Paramètres API & Basic Auth** du Side Panel.
