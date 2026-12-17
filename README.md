
## Démarrage Windows / IntelliJ
1. Extraire le ZIP. Ouvrir le dossier contenant pom.xml dans IntelliJ IDEA, importer Maven et sélectionner JDK 21.
2. Exécuter RegistryApplication.java ou, si Maven est installé, `mvn spring-boot:run` depuis ce dossier.
3. Ouvrir http://localhost:8080/users (port 8080). Arrêter toute autre application occupant ce port.
4. Importer ML-Registry.postman_collection.json dans Postman. Exécuter les 25 requêtes dans l'ordre avec Collection Runner. Les identifiants sont enregistrés automatiquement. Capturer les résultats réels avant les suppressions.
5. Exécuter `mvn test` (ou Maven > Lifecycle > test dans IntelliJ). Le test utilise une base H2 mémoire indépendante.

## Architecture
Controller -> Service transactionnel -> Repository JDBC -> H2. Les payloads JSON conservent les formes de l'énoncé, les clés étrangères relationnelles garantissent l'intégrité. Les listes sont triées et paginées en Java (adapté à un petit devoir, pas à un registre massif). Les validations sont explicites dans Validation.java. Aucun service externe requis à l'exécution. Pas d'authentification imposée par l'énoncé.

## Conventions choisies
- UUID, dates UTC ISO, tri décroissant, page à partir de 0, limit par défaut 20 et maximum 100.
- POST 201 ; GET/PATCH/DELETE 200 ; DELETE renvoie {"id":"..."} ; PATCH partiel, email/owner immuables. GET sûr et idempotent ; DELETE idempotent quant à l'état, une deuxième requête renvoie 404 ; POST non idempotent ; nos PATCH remplacent des valeurs et sont idempotents dans leur effet.
- Champs facultatifs absents : null (title vide, tags tableau vide, downloads 0). Un objet location fourni doit être complet. Les descriptions longues sont tronquées à 50 caractères dans Model Preview ; les champs facultatifs non fournis restent null.
- Suppression utilisateur : supprimer ses évaluations et ses modèles ainsi que toutes les évaluations attachées à ces modèles. Suppression modèle : supprimer ses évaluations. Cela évite les références orphelines. Toutes ces opérations sont transactionnelles.
- Une référence inexistante dans un corps vaut BODY_NOT_VALID ; un identifiant valide absent dans un chemin vaut RESOURCE_NOT_FOUND. Les tags sont dérivés des modèles, dédupliqués et triés.
- Stockage local dans data/registry.mv.db. Ne pas publier les données locales.

## Livraison
Créer un dépôt GitHub vide, puis `git init`, `git add .`, `git commit -m "Implement ML model registry REST API"`, `git branch -M main`, `git remote add origin URL_DU_DEPOT`, `git push -u origin main`. Remplacer URL_DU_DEPOT par le vrai lien. Ajouter les deux noms, les captures et le lien dans rapport/rapport.tex, compiler et renommer REST_API_NOM1_NOM2.pdf.

## État de vérification
Les classes Java indépendantes ApiError et Validation ont été compilées. Le projet Spring complet et la collection HTTP n'ont pas été exécutés dans l'environnement de génération : Maven absent et accès réseau aux dépendances indisponible. Les tests fournis doivent être exécutés localement avant remise. Le rapport est un modèle à compléter avec preuves réelles.
