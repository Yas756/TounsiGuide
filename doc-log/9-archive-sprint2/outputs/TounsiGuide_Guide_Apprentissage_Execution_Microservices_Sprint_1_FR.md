# TounsiGuide — Guide d'apprentissage et d'exécution du Sprint 1 Microservices

**Public visé :** cinq développeurs construisant leur premier projet microservices  
**Backend :** Spring Boot  
**Frontend :** Angular  
**Objectif du sprint :** prototype communautaire distribué  
**Incrément attendu :** consulter le fil général, créer une publication, consulter une publication et ajouter un commentaire via un système Angular + Spring Boot intégré.

---

## 0. Comment utiliser ce guide

Ce document est un guide pratique d'apprentissage et d'exécution, et non un simple rapport de projet. Il explique quoi faire, pourquoi c'est nécessaire, qui doit coordonner la tâche, quel livrable est attendu et quelles erreurs les débutants commettent souvent.

L'équipe ne doit pas essayer de construire toute la plateforme TounsiGuide pendant ce sprint. Le Sprint 1 est volontairement limité. Il doit permettre d'établir :

1. Un workflow de développement fonctionnel pour cinq personnes.
2. Un environnement microservices réduit mais réel.
3. Une intégration fonctionnelle entre Angular et Spring Boot.
4. Des pratiques communes de Git, d'API, de codage, de test et de documentation.
5. Une tranche verticale pouvant être présentée aux enseignants.

Le workflow ciblé est le suivant :

```text
Ouvrir l'application Angular
        ↓
Charger le fil général
        ↓
Ouvrir une publication
        ↓
Créer une publication
        ↓
Ajouter un commentaire
        ↓
Actualiser et voir le résultat intégré
```

À la fin du Sprint 1, tous les membres doivent comprendre comment les composants fonctionnent ensemble. Il vaut mieux avoir un petit système que toute l'équipe comprend qu'un grand ensemble de services que personne ne sait intégrer ou expliquer.

---

# 1. Objectif et limites du Sprint 1

## 1.1 Sprint Goal

> Construire et démontrer la première tranche intégrée de TounsiGuide : un frontend Angular communique, via un point d'entrée backend clair, avec un Community Service Spring Boot qui gère le fil général, la création de publications, le détail d'une publication et les commentaires.

## 1.2 Ce que le Sprint 1 doit prouver

Le sprint doit prouver que l'équipe sait :

- Créer et exécuter un service Spring Boot.
- Créer et exécuter une application Angular.
- Définir et consommer une API REST.
- Router les requêtes du frontend vers un point d'entrée backend commun.
- Travailler avec des branches Git et des pull requests.
- Intégrer le code de cinq développeurs sans attendre la fin du sprint.
- Écrire des tests automatisés de base.
- Démontrer un parcours vertical complet.

## 1.3 Ce que le Sprint 1 ne doit pas tenter

Ne pas essayer de terminer maintenant :

- L'authentification et l'autorisation complètes.
- La vérification des pages professionnelles.
- Le matching des lieux.
- L'intégration de l'IA.
- Les murs professionnels.
- La modération avancée.
- Les évaluations et les avis.
- La recherche géographique complète ou les cartes.
- Les notifications.
- Une décomposition en microservice pour chaque entité.
- Kubernetes ou une orchestration cloud de production.
- Une infrastructure événementielle complexe.

Ces éléments sont reportés volontairement afin de permettre à l'équipe d'apprendre les fondamentaux et de protéger le résultat du sprint.

## 1.4 Architecture recommandée pour le Sprint 1

```text
                         Angular Frontend
                                |
                                | HTTP/REST
                                v
                    API Gateway ou point d'entrée backend
                                |
                                | Routage HTTP/REST
                                v
                       Community Service
                         /          \
                        /            \
                 API Posts       API Comments
```

L'Identity Service, le Location & Matching Service et le Business Service doivent être planifiés, mais ne doivent pas encore être développés comme des services complets pendant le Sprint 1.

### Pourquoi un seul service métier maintenant ?

L'objectif est d'apprendre l'intégration sans créer une complexité distribuée inutile. Le Community Service constitue la première capacité métier réelle. Le Gateway permet d'apprendre le routage et les limites de services tout en conservant un nombre raisonnable de composants.

Si l'équipe crée immédiatement quatre ou cinq services, la majorité du sprint risque d'être consommée par la configuration, les erreurs réseau, la duplication de setup et le débogage plutôt que par la validation du produit.

---

# 2. Avant d'écrire du code : décisions à prendre

Ne commencez pas par générer cinq applications indépendantes. Consacrez une courte phase structurée aux règles communes. Ces décisions évitent les problèmes d'intégration les plus prévisibles.

## 2.1 Décisions produit pour le Sprint 1

| Décision | Choix recommandé | Pourquoi |
|---|---|---|
| Un visiteur peut-il lire le fil ? | Oui, si l'équipe souhaite démontrer un fil public. | Cela valide l'idée communautaire sans authentification. |
| La connexion est-elle obligatoire ? | Pas de connexion complète pendant le Sprint 1. | L'authentification est volontairement différée. |
| Une publication est-elle liée à un lieu ? | Non, les publications restent non associées. | Le matching appartient au Sprint 2. |
| Les commentaires sont-ils conservés ? | Oui. | Ils démontrent une seconde opération métier utile. |
| Les utilisateurs peuvent-ils modifier ou supprimer ? | Optionnel ; seulement si la capacité le permet. | La propriété nécessite une authentification. |
| Les signalements sont-ils implémentés ? | Non, ou seulement comme élément de backlog. | Non nécessaire pour la première tranche. |
| Les médias sont-ils inclus ? | Non. | Le stockage de fichiers ajouterait de la complexité sans aider la première démonstration. |
| La base de données est-elle définitive ? | Non. | Le Sprint 1 doit utiliser une persistance simple et remplaçable. |

Consignez les décisions dans `docs/decisions/sprint-1-decisions.md`. Le but n'est pas d'ajouter de la bureaucratie, mais d'éviter que chaque développeur implémente une interprétation différente.

## 2.2 Décisions d'architecture

L'équipe doit se mettre d'accord sur les points suivants :

1. Le Community Service possède les publications et les commentaires.
2. Le Gateway est le point d'entrée du frontend.
3. Angular n'appelle pas directement le Community Service dans la démonstration finale.
4. Le Gateway ne contient pas la logique métier des publications.
5. Le Community Service ne connaît pas les composants Angular.
6. Aucun service n'accède directement à la base d'un autre service.
7. L'authentification est différée, mais la conception ne doit pas empêcher son ajout futur.
8. Les réponses utilisent une stratégie commune d'erreur et de pagination, même si la pagination reste minimale.
9. Le Sprint 1 utilise REST ; aucun broker de messages n'est requis à ce stade.
10. Tous les développeurs doivent pouvoir exécuter le système localement avec des commandes documentées.

## 2.3 Définition de terminé

Une tâche est terminée uniquement lorsque :

- Le code est commité sur une branche.
- La branche est poussée vers le dépôt partagé.
- Une pull request a été revue par au moins un autre développeur.
- Les tests concernés passent.
- Le code est intégré dans la branche de développement.
- Le comportement est documenté lorsqu'il s'agit d'une API ou d'une interface.
- La fonctionnalité peut être vérifiée ou démontrée.
- Toute modification importante de contrat est documentée.

« Cela fonctionne sur ma machine » n'est pas une définition de terminé.

---

# 3. Dépôt et organisation du projet

## 3.1 Structure recommandée du dépôt

Pour une équipe débutante, un monorepo est plus simple à coordonner que plusieurs dépôts indépendants.

```text
TounsiGuide/
├── README.md
├── .gitignore
├── .editorconfig
├── docs/
│   ├── architecture/
│   ├── api/
│   ├── decisions/
│   └── development/
├── backend/
│   ├── community-service/
│   │   ├── pom.xml ou build.gradle
│   │   ├── src/main/java/...
│   │   ├── src/main/resources/...
│   │   └── src/test/...
│   └── api-gateway/
│       ├── pom.xml ou build.gradle
│       ├── src/main/java/...
│       ├── src/main/resources/...
│       └── src/test/...
├── frontend/
│   └── web-app/
│       ├── package.json
│       ├── angular.json
│       ├── src/
│       └── tests/
├── infrastructure/
│   └── local/
│       └── docker-compose.yml
└── .github/
    └── workflows/
        └── ci.yml
```

L'équipe peut choisir Maven ou Gradle. L'essentiel est de choisir un outil, de l'utiliser partout et de le documenter.

## 3.2 Pourquoi un monorepo maintenant ?

Un monorepo fournit :

- Un emplacement unique pour la documentation.
- Un seul workflow de pull request.
- Un setup local plus simple.
- Des tests de bout en bout plus faciles.
- Des limites de services visibles sans coût de coordination entre dépôts.
- Un pipeline CI unique pour le système du Sprint 1.

## 3.3 Règles du dépôt

La branche principale doit toujours rester dans un état exécutable et démontrable. Aucun travail incomplet ne doit y être poussé directement.

```text
main       → stable et démontrable
develop    → travail intégré du sprint
feature/*  → changements individuels
fix/*      → corrections
docs/*     → documentation
```

---

# 4. Workflow Git pour débutants

## 4.1 Stratégie de branches

Utilisez des branches courtes dérivées de `develop` :

```text
main
  ↑
  └── develop
         ↑
         ├── feature/community-post-api
         ├── feature/angular-feed
         ├── feature/gateway-routing
         ├── docs/sprint-1-setup
         └── test/community-integration
```

Workflow de base :

```bash
git switch develop
git pull origin develop
git switch -c feature/community-post-api
# réaliser une petite modification
git add .
git commit -m "feat(community): add post creation endpoint"
git push -u origin feature/community-post-api
# ouvrir une pull request vers develop
```

Après la revue et la fusion :

```bash
git switch develop
git pull origin develop
git branch -d feature/community-post-api
```

## 4.2 Noms des branches

Utilisez des noms explicites :

```text
feature/community-post-api
feature/community-comment-api
feature/angular-feed
feature/gateway-community-routing
chore/project-documentation
fix/community-invalid-post
test/community-post-api
```

Évitez `my-branch`, `new-code`, `final-version`, `work` ou `last-update`.

## 4.3 Convention de commits

Utilisez des commits petits et ciblés :

```text
<type>(<scope>): <description courte>
```

Exemples :

```text
feat(community): add post creation endpoint
feat(frontend): render general feed
fix(gateway): correct community route
test(community): cover empty post validation
docs(setup): explain local startup commands
chore(ci): add backend test workflow
```

Ne mélangez pas des travaux sans rapport dans un même commit.

## 4.4 Checklist de pull request

Chaque pull request doit préciser :

- Quel problème est résolu ?
- Quelle user story ou tâche est concernée ?
- Comment tester la modification ?
- Quels fichiers ou services ont changé ?
- Le contrat API a-t-il changé ?
- Des tests ont-ils été ajoutés ou mis à jour ?
- Les instructions de setup ont-elles changé ?
- Quelles sont les limites connues ?

## 4.5 Esprit de revue de code

La revue protège le projet ; ce n'est pas un jugement personnel. Le reviewer doit vérifier la correction, la lisibilité, les tests, les contrats API, les limites de services, les secrets accidentels et la compatibilité avec les futurs sprints.

---

# 5. Standards communs de code et de nommage

## 5.1 Règles générales

- Utiliser l'anglais pour les identifiants de code.
- Préférer les noms explicites aux abréviations.
- Garder les méthodes et composants ciblés.
- Éviter les grandes classes qui mélangent HTTP, métier et persistance.
- Ne pas dupliquer les règles métier dans Angular et le backend.
- Garder la configuration hors du code lorsque cela est possible.
- Ne jamais commiter de mots de passe, tokens, clés privées ou chemins locaux.
- Préférer le code explicite au code « intelligent ».
- Documenter les décisions, pas la syntaxe évidente.

## 5.2 Nommage Spring Boot

```text
PostController
PostService
PostRepository
PostRequest
PostResponse
PostMapper
CommentController
```

Une organisation par fonctionnalité peut ressembler à :

```text
com.tounsiguide.community.post
├── PostController
├── PostService
├── PostRepository
├── PostRequest
└── PostResponse
```

Séparez les responsabilités :

```text
Controller → reçoit la requête HTTP et renvoie la réponse
Service    → applique les règles métier
Repository → accède à la persistance
DTO        → définit la forme des entrées et sorties API
```

## 5.3 Nommage Angular

```text
feed-page.component.ts
post-detail.component.ts
create-post-form.component.ts
community-api.service.ts
post.model.ts
comment.model.ts
```

Organisation recommandée :

```text
Component → présentation et interaction
Service   → appels HTTP et mapping API
Model     → structures de données typées
```

Ne placez pas les appels HTTP bruts dans chaque composant.

## 5.4 Règles REST

Utilisez des noms de ressources :

```text
GET    /api/v1/posts
GET    /api/v1/posts/{postId}
POST   /api/v1/posts
GET    /api/v1/posts/{postId}/comments
POST   /api/v1/posts/{postId}/comments
```

Évitez les URLs orientées actions lorsque l'opération sur une ressource suffit :

```text
À éviter : POST /api/createNewPost
Préférer : POST /api/v1/posts
```

| Méthode | Utilisation |
|---|---|
| GET | Lire une ou plusieurs ressources. |
| POST | Créer une ressource. |
| PUT | Remplacer une ressource. |
| PATCH | Modifier partiellement. |
| DELETE | Supprimer ou désactiver logiquement. |

Utilisez `/api/v1` dès le début afin de laisser une place à l'évolution du contrat.

## 5.5 Codes HTTP et erreurs

| Situation | Code |
|---|---:|
| Lecture réussie | 200 |
| Création réussie | 201 |
| Opération sans contenu | 204 |
| Entrée invalide | 400 |
| Non authentifié, plus tard | 401 |
| Non autorisé, plus tard | 403 |
| Ressource absente | 404 |
| Conflit | 409 |
| Erreur inattendue | 500 |

Format d'erreur partagé recommandé :

```json
{
  "timestamp": "2026-11-01T12:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Le contenu de la publication est invalide",
  "path": "/api/v1/posts",
  "details": [
    {
      "field": "content",
      "message": "Le contenu ne peut pas être vide"
    }
  ]
}
```

---

# 6. Communication et collaboration

## 6.1 Coordination quotidienne

Organisez une réunion courte où chacun répond à quatre questions :

1. Qu'ai-je terminé ?
2. Que vais-je faire ensuite ?
3. Qu'est-ce qui me bloque ?
4. Ai-je besoin d'un autre service ou membre de l'équipe ?

Les débats techniques longs doivent être séparés de cette réunion et documentés.

## 6.2 Décisions techniques partagées

Lorsqu'une décision touche plusieurs services, consignez-la dans `docs/decisions/` :

- Ports et adresses locales.
- Identifiants UUID ou numériques.
- Dates en UTC.
- Format des erreurs.
- Versionnement des API.
- Persistance du premier prototype.
- Choix du Gateway.

Format recommandé :

```text
Décision :
Contexte :
Options étudiées :
Option choisie :
Raison :
Conséquences :
Date :
Participants :
```

## 6.3 Responsabilité sans silo

Chaque service doit avoir :

- Un responsable principal de coordination.
- Un responsable secondaire.
- Un README.
- Au moins un test exécutable par un autre développeur.

Le responsable principal n'est pas la seule personne autorisée à modifier le service.

## 6.4 Pair programming et rotation

Faites du pair programming pour les tâches inconnues ou risquées :

- Première configuration Spring Boot.
- Configuration du Gateway.
- Premier contrat API.
- Premier test de bout en bout.
- Premier pipeline CI.

Faites tourner les binômes afin que l'intégration ne dépende jamais d'une seule personne.

---

# 7. Répartition des responsabilités pour cinq développeurs

| Développeur | Focus principal | Responsabilité secondaire |
|---|---|---|
| **Développeur 1** | Fondations du Community Service et API des publications. | Conventions API et revue backend. |
| **Développeur 2** | Commentaires et tests du Community Service. | Persistance et support de test. |
| **Développeur 3** | API Gateway et intégration locale. | CI, environnement et dépannage. |
| **Développeur 4** | Application Angular et interface du fil. | Intégration frontend/API et cohérence UX. |
| **Développeur 5** | Formulaires Angular, détail et validation E2E. | Documentation, démonstration et tests interservices. |

Cette répartition est une coordination pour le Sprint 1, pas une division permanente du projet. Tous les membres doivent comprendre le workflow complet.

## 7.1 Travail parallèle possible

Après accord sur les contrats :

```text
Développeur 1 → API des publications
Développeur 2 → API des commentaires et tests
Développeur 3 → Gateway et démarrage local
Développeur 4 → Fil Angular avec données simulées
Développeur 5 → Formulaire/détail Angular et plan E2E
```

## 7.2 Dépendances

| Tâche dépendante | Dépend de |
|---|---|
| Intégration Angular avec l'API réelle | Contrat API et endpoint disponible. |
| Routage Gateway | Route du Community Service et adresse du service. |
| Test E2E | Gateway, Community Service et parcours Angular. |
| Démonstration finale | Fonctionnalités fusionnées dans `develop`. |
| Pipeline CI | Commandes de build et de test définies. |

Ne laissez pas le frontend attendre la fin du backend et ne laissez pas le backend développer des endpoints sans montrer comment ils seront consommés.

---

# 8. Guide d'exécution étape par étape

## Phase 0 — Kickoff et alignement

### Tâche 0.1 — Confirmer la cible du Sprint 1

**Objectif :** convenir du workflow démontrable exact.

**Pourquoi :** sans cible commune, chacun optimise un résultat différent.

**Responsable :** toute l'équipe ; le Développeur 5 consigne la décision.

**Livrable :** `docs/decisions/sprint-1-decisions.md`.

**Erreurs fréquentes :** ajouter des fonctionnalités au fil de l'eau ou traiter toutes les exigences du master prompt comme des exigences du Sprint 1.

**Lien avec l'architecture :** le Community Service devient clairement propriétaire des publications et commentaires que les futurs services référenceront.

### Tâche 0.2 — Définir la tranche verticale

**Objectif :** écrire le parcours utilisateur et les critères d'acceptation.

**Critères recommandés :**

- Angular démarre.
- Le fil est chargé via le Gateway.
- Une publication valide peut être envoyée.
- La publication peut être récupérée.
- Un commentaire peut être envoyé pour une publication.
- Les entrées invalides produisent une erreur claire.
- Le workflow fonctionne depuis un setup local propre.

**Responsables :** Développeurs 1, 4 et 5 ; revue par l'équipe entière.

**Erreur fréquente :** écrire « la fonctionnalité fonctionne » sans expliquer comment elle sera testée.

---

## Phase 1 — Dépôt et standards

### Tâche 1.1 — Créer la structure du dépôt

**Objectif :** établir les dossiers avant de créer les services.

**Responsable :** Développeur 3 ; documentation par le Développeur 5.

**Livrable :** squelette avec `backend`, `frontend`, `docs` et `infrastructure`.

**Erreurs fréquentes :** tout mettre à la racine, commiter des fichiers IDE ou donner des noms incohérents aux services.

### Tâche 1.2 — Ajouter `.gitignore` et `.editorconfig`

**Objectif :** éliminer les fichiers machine et divergences de formatage.

**Livrable :** exclusions Java, Maven/Gradle, Node, Angular, IDE, logs, fichiers environnement et artefacts de build.

Ne commitez jamais `.env`, `target/`, `node_modules/`, `.idea/` ou des paramètres IDE personnels.

### Tâche 1.3 — Établir les branches et les pull requests

**Responsables :** Développeur 5 pour le processus ; Développeur 3 pour les réglages du dépôt.

**Livrable :** guide de contribution contenant branches, commits, revue obligatoire et commandes de test.

**Erreurs fréquentes :** travailler directement sur `main`, garder une branche unique pendant tout le sprint ou fusionner sans revue.

### Tâche 1.4 — Choisir les conventions de build et d'exécution

**Décisions :** version Java, Spring Boot, Maven ou Gradle, Node, Angular, gestionnaire de paquets, persistance et commandes de démarrage.

**Responsables :** Développeurs 1, 3 et 4 ; validation de toute l'équipe.

**Livrable :** section prérequis du README et guide de setup local.

**Erreur fréquente :** supposer que tout le monde utilise la même version du JDK ou de Node.

---

## Phase 2 — Contrat API avant implémentation

### Tâche 2.1 — Définir la ressource publication

**Responsable :** Développeur 1 ; revue par les Développeurs 4 et 5.

**Réponse recommandée :**

```json
{
  "id": "post-123",
  "content": "Une recommandation locale utile",
  "authorName": "Demo User",
  "createdAt": "2026-11-01T12:00:00Z",
  "status": "PUBLISHED",
  "commentsCount": 0
}
```

Ne rendez pas `locationId` obligatoire. Une publication doit pouvoir exister sans lieu.

**Erreurs fréquentes :** exposer directement des noms propres à la base, utiliser des noms différents sans mapping explicite ou rendre obligatoires des champs d'une fonctionnalité future.

### Tâche 2.2 — Définir la ressource commentaire

```text
GET  /api/v1/posts/{postId}/comments
POST /api/v1/posts/{postId}/comments
```

Requête recommandée :

```json
{
  "content": "Cela semble utile."
}
```

Un commentaire doit référencer le bon `postId`, mais un commentaire mentionnant un lieu ne crée aucune association en Sprint 1.

### Tâche 2.3 — Définir les erreurs

**Objectif :** rendre la gestion des erreurs prévisible pour Angular.

**Erreur fréquente :** chaque endpoint retourne une forme d'erreur différente.

### Tâche 2.4 — Choisir l'emplacement des contrats

Pour le Sprint 1, un document Markdown avec requêtes et réponses exemples suffit. OpenAPI peut être ajouté si l'équipe souhaite l'apprendre sans bloquer le sprint. Le contrat doit refléter l'API réelle.

---

## Phase 3 — Community Service Spring Boot

### Tâche 3.1 — Générer le Community Service

**Objectif :** créer une application Spring Boot indépendante et exécutable.

**Responsables :** Développeur 1 et Développeur 2 en binôme.

**Livrable :** `backend/community-service` avec endpoint de santé, package clair, test de démarrage et commandes documentées.

**Erreurs fréquentes :** copier un tutoriel sans le comprendre, ajouter trop de dépendances ou créer un service qui ne démarre que dans l'IDE.

**Lien architecture :** chaque futur service reprendra un baseline similaire.

### Tâche 3.2 — Implémenter l'API des publications

```text
GET  /api/v1/posts
GET  /api/v1/posts/{postId}
POST /api/v1/posts
```

**Responsable :** Développeur 1.

**Livrable :** contrôleur, DTO, service, persistance ou stockage temporaire, validation et tests.

Validation recommandée : contenu obligatoire, longueur maximale, contenu non vide, date générée par le backend et statut initial `PUBLISHED`.

**Erreurs fréquentes :** accepter toute entrée, exposer des exceptions internes, placer toute la logique dans le contrôleur ou utiliser une liste globale non contrôlée.

### Tâche 3.3 — Implémenter l'API des commentaires

**Responsable :** Développeur 2.

**Livrable :**

```text
GET  /api/v1/posts/{postId}/comments
POST /api/v1/posts/{postId}/comments
```

Validation : la publication existe, le contenu n'est pas vide et la date est générée par le backend.

**Erreurs fréquentes :** accepter un commentaire pour une publication inexistante, dupliquer la récupération des publications ou transformer un commentaire en association de lieu.

### Tâche 3.4 — Ajouter validation et erreurs

**Responsables :** Développeurs 1 et 2.

**Livrable :** réponse d'erreur commune et tests pour entrées invalides et ressources absentes.

N'utilisez pas HTTP 200 pour signaler une erreur dans le corps de réponse et ne renvoyez jamais de stack trace au frontend.

---

## Phase 4 — API Gateway ou point d'entrée commun

### Tâche 4.1 — Décider de l'introduire maintenant

**Recommandation :** introduire un Gateway minimal en Sprint 1 si l'équipe dispose de la capacité nécessaire. Il doit router les requêtes, pas devenir un système d'entreprise complet.

### Pourquoi l'introduire maintenant ?

- Angular dispose d'un seul point d'entrée.
- Les futurs services peuvent être ajoutés derrière le même point.
- Le routage est appris tôt.
- Le frontend ne connaît pas les adresses réseau internes.

### Tâche 4.2 — Créer et configurer le Gateway

**Objectif :** router `/api/v1/posts/**` vers le Community Service.

**Responsable :** Développeur 3, avec le Développeur 1.

Le Gateway doit démarrer indépendamment, utiliser une configuration pour l'adresse du Community Service, router posts et commentaires, gérer l'indisponibilité et documenter son port.

**Erreurs fréquentes :** coder l'IP d'une machine, placer les règles métier dans le routage, faire appeler directement les services par Angular ou ajouter trop tôt les filtres de sécurité.

### Tâche 4.3 — Tester le routage

Tester le chemin :

```text
Angular ou client HTTP → Gateway → Community Service → réponse
```

Tester également :

```text
Community Service indisponible → erreur claire du Gateway → état d'erreur Angular
```

C'est la première vraie intégration microservices. Le test d'échec est aussi important que le test de succès.

---

## Phase 5 — Développement du frontend Angular

Le frontend doit être développé pendant tout le sprint, et non après le backend.

### Tâche 5.1 — Initialiser Angular

**Responsables :** Développeurs 4 et 5.

Structure suggérée :

```text
src/app/
├── core/
│   ├── api/
│   ├── layout/
│   └── models/
├── features/
│   └── community/
│       ├── feed/
│       ├── post-detail/
│       ├── post-form/
│       └── comment-list/
└── shared/
    ├── loading/
    ├── error-state/
    └── empty-state/
```

Ne sur-architecturez pas Angular. Séparez simplement l'infrastructure, les fonctionnalités et les états d'interface réutilisables.

### Tâche 5.2 — Construire le fil avec des données simulées

**Responsable :** Développeur 4.

**Objectif :** permettre au frontend d'avancer avant la disponibilité du backend.

**Erreurs fréquentes :** laisser les mocks en production, inventer des champs absents du contrat ou concevoir une interface dépendante de timings irréalistes.

### Tâche 5.3 — Créer les services API Angular

**Responsable :** Développeur 5, revue du Développeur 4.

Service recommandé :

```text
CommunityApiService
```

Méthodes :

```text
getPosts()
getPost(id)
createPost(request)
getComments(postId)
createComment(postId, request)
```

Le service doit utiliser l'URL du Gateway depuis la configuration Angular, jamais une URL de service codée dans les composants.

### Tâche 5.4 — Intégrer l'API réelle

Séquence :

1. Conserver éventuellement les mocks derrière un mode de développement simple.
2. Pointer `CommunityApiService` vers le Gateway.
3. Mapper les réponses vers des modèles typés.
4. Afficher chargement et erreurs.
5. Tester les résultats vides.
6. Supprimer les appels directs accidentels vers le Community Service.

**Responsables :** Développeurs 4 et 5 ; support Gateway par le Développeur 3.

### Tâche 5.5 — Construire création et commentaires

**Responsable :** Développeur 5, validation par le Développeur 2.

Le formulaire doit valider le contenu vide, désactiver les doubles soumissions, afficher un succès, rafraîchir l'état et présenter les erreurs lisiblement.

---

# 9. Stratégie d'intégration pendant le travail parallèle

## 9.1 Contrat d'abord, dépendance ensuite

Le frontend et le backend doivent s'accorder sur la forme des requêtes et réponses avant de terminer séparément leurs implémentations. Le contrat doit rester petit et maintenable.

```text
Le backend promet une forme de réponse.
Le frontend consomme cette forme.
Les deux testent les mêmes exemples.
```

## 9.2 Utiliser des réponses simulées

Les mocks Angular doivent utiliser exactement la structure prévue par l'API réelle. Ils ne doivent pas devenir une solution permanente.

## 9.3 Intégrer tôt

Intégrez dans cet ordre :

```text
Health check
  ↓
GET du fil via Gateway
  ↓
POST d'une publication via Gateway
  ↓
GET du détail
  ↓
POST d'un commentaire
  ↓
GET des commentaires
  ↓
Gestion des erreurs et de l'indisponibilité
```

Chaque étape doit être fusionnée et vérifiée avant d'ajouter la suivante.

## 9.4 Éviter les raccourcis de base de données

Correct :

```text
Angular → Gateway → Community Service → base du Community Service
```

Incorrect :

```text
Angular → base de données
Business Service → tables Community
Location Service → tables Community
```

La propriété des données est une leçon centrale des microservices.

---

# 10. Stratégie de test du Sprint 1

## 10.1 Pyramide de tests

```text
Beaucoup de tests unitaires
          ↑
Quelques tests d'intégration service/API
          ↑
Un petit nombre de tests de bout en bout
```

## 10.2 Tests unitaires backend

Tester création valide, contenu vide, longueur maximale, commentaire valide, commentaire pour publication absente, récupération et cas not-found.

## 10.3 Tests API

Tester méthodes, chemins, codes HTTP, formes JSON, erreurs de validation et ressources absentes.

## 10.4 Tests Gateway

Tester le routage, le passage de réponse et le comportement lorsque le service cible est indisponible.

## 10.5 Tests Angular

Tester rendu du fil, état vide, état d'erreur, rejet d'un formulaire vide et appel du service API pour un commentaire.

## 10.6 Test de bout en bout

```text
Démarrer les services
  → charger le fil Angular
  → créer une publication
  → afficher ou récupérer la publication
  → ajouter un commentaire
  → vérifier que le commentaire apparaît
```

Un seul scénario intégré vaut mieux que l'absence totale de preuve d'intégration, mais il ne doit pas remplacer tous les tests unitaires.

---

# 11. Développement local et environnement

## 11.1 Objectif « une commande »

À la fin du sprint, un nouveau développeur doit pouvoir suivre le README et démarrer le système avec peu de commandes :

```bash
# terminal 1
cd backend/community-service
./mvnw spring-boot:run

# terminal 2
cd backend/api-gateway
./mvnw spring-boot:run

# terminal 3
cd frontend/web-app
npm install
npm start
```

Docker Compose peut être utilisé si l'équipe le comprend et s'il améliore réellement la reproductibilité :

```bash
docker compose -f infrastructure/local/docker-compose.yml up --build
```

## 11.2 Configuration

Mettez dans la configuration les ports, l'URL du Community Service utilisée par le Gateway et l'URL du Gateway utilisée par Angular. Ne codez pas ces valeurs dans les sources Java ou TypeScript.

Ne commitez jamais de secrets.

## 11.3 Endpoints de santé

Chaque service backend doit exposer une vérification simple, par exemple :

```text
GET /actuator/health
```

Cela permet de distinguer un service arrêté, une route incorrecte et une dépendance indisponible.

---

# 12. Planning suggéré du Sprint 1

## Phase A — Alignement et setup

- Confirmer le périmètre et les critères.
- Créer la structure du dépôt.
- Choisir les versions et commandes.
- Définir les conventions API.
- Créer les branches et le tableau de tâches.

**Sortie :** chaque développeur peut cloner le dépôt et expliquer la démonstration.

## Phase B — Premier service et frontend

- Générer Community Service.
- Ajouter endpoint de santé et premier endpoint post.
- Générer Angular.
- Ajouter fil et données mockées.
- Accorder la première forme de réponse.

**Sortie :** le backend retourne un exemple et Angular affiche une donnée équivalente.

## Phase C — Parcours publication

- Terminer liste, détail, création et validation.
- Remplacer le fil mocké par l'API réelle.
- Ajouter formulaire, chargement et erreurs.

**Sortie :** une publication peut être créée depuis Angular et récupérée du backend.

## Phase D — Gateway et commentaires

- Configurer le routage.
- Ajouter endpoints commentaires.
- Ajouter détail et formulaire commentaire.
- Tester Angular → Gateway → Community Service.

**Sortie :** le workflow complet fonctionne via le point d'entrée commun.

## Phase E — Qualité et revue

- Ajouter tests unitaires, API, Angular et E2E.
- Corriger les problèmes d'intégration.
- Finaliser la documentation et les données de démonstration.
- Répéter la Sprint Review.
- Documenter les sujets du Sprint 2.

**Sortie :** un poste propre peut lancer le système avec les instructions documentées.

---

# 13. Erreurs fréquentes des débutants

## Erreur 1 — Créer trop de services

**Problème :** services séparés pour posts, commentaires, utilisateurs, recherche, notifications et IA avant d'avoir un seul flux.

**Correction :** conserver publications et commentaires dans Community Service pendant le Sprint 1.

## Erreur 2 — Transformer le Gateway en service métier

**Correction :** le Gateway route ; les règles des publications appartiennent au Community Service.

## Erreur 3 — Faire appeler tous les services directement par Angular

**Correction :** utiliser le Gateway comme point d'entrée de la démonstration.

## Erreur 4 — Partager la base entre services

**Correction :** le service propriétaire expose une API. En Sprint 1, Community Service possède publications et commentaires.

## Erreur 5 — Développer le backend isolément

**Correction :** définir des exemples API tôt et intégrer endpoint par endpoint.

## Erreur 6 — Garder les mocks en permanence

**Correction :** les remplacer par les appels Gateway avant la revue.

## Erreur 7 — Ajouter l'authentification trop tôt

**Correction :** utiliser un accès contrôlé de démonstration et introduire l'identité réelle au Sprint 2, sauf exigence bloquante.

## Erreur 8 — Placer la logique métier dans les contrôleurs

**Correction :** contrôleur pour HTTP, service pour règles métier, repository pour persistance.

## Erreur 9 — Négliger les erreurs

**Correction :** définir une forme d'erreur et des états frontend dès le Sprint 1.

## Erreur 10 — Tout fusionner le dernier jour

**Correction :** intégrer et tester les tranches verticales continuellement.

## Erreur 11 — Une seule personne comprend l'intégration

**Correction :** faire du pair programming sur le Gateway, le contrat API et les tests E2E.

## Erreur 12 — Confondre commentaire et association de lieu

**Correction :** en Sprint 1, une mention de café dans un commentaire reste uniquement du contenu de discussion. L'association contrôlée arrive au Sprint 2.

---

# 14. Ce que les enseignants doivent voir en Sprint Review

La revue doit être une démonstration live et reproductible, pas seulement une présentation de diapositives.

## Script recommandé

1. Montrer brièvement la structure du dépôt.
2. Démarrer Community Service.
3. Démarrer le Gateway.
4. Démarrer Angular.
5. Ouvrir le fil général.
6. Afficher les données de démonstration.
7. Ouvrir le détail d'une publication.
8. Créer une publication depuis Angular.
9. Confirmer la réponse backend.
10. Montrer la nouvelle publication dans le fil.
11. Ajouter un commentaire.
12. Actualiser la page.
13. Montrer à nouveau le commentaire.
14. Démontrer une erreur de validation.
15. Arrêter Community Service et montrer l'état d'erreur.
16. Expliquer ce qui a été volontairement reporté.
17. Montrer le contrat API et un test d'intégration.

## Questions auxquelles l'équipe doit répondre

- Quel service possède les publications ?
- Pourquoi Angular appelle-t-il le Gateway ?
- Que se passe-t-il si Community Service est indisponible ?
- Où se trouve la logique métier ?
- Comment l'équipe a-t-elle travaillé en parallèle ?
- Quel est le contrat API ?
- Comment les erreurs sont-elles représentées ?
- Quel service sera ajouté au Sprint 2 ?
- Pourquoi l'authentification n'est-elle pas complète ?
- Comment le futur Location Service utilisera-t-il les publications sans en devenir propriétaire ?

---

# 15. Critères de réussite du Sprint 1

## Comportement produit

- Angular affiche le fil général.
- Angular peut créer une publication.
- Angular affiche le détail.
- Angular peut ajouter un commentaire.
- Les données viennent du backend et non de mocks permanents.
- Une publication ne nécessite ni `Location` ni `BusinessPage`.

## Architecture

- Community Service possède publications et commentaires.
- Angular utilise le Gateway ou point d'entrée commun.
- Le Gateway ne contient pas de logique métier des publications.
- Les limites des services sont explicites.
- Aucun service n'accède directement à la base d'un autre.

## Pratiques d'ingénierie

- La structure du dépôt est documentée.
- Les branches et pull requests sont utilisées.
- Les contrats API et erreurs sont documentés.
- Les changements sont revus.
- Le setup fonctionne depuis un clone propre.
- Des tests unitaires, API, Angular et au moins un test E2E existent.
- L'équipe peut expliquer ses décisions et limites.

## Résultat d'apprentissage

Chaque membre doit pouvoir expliquer :

- Ce qu'est un microservice dans ce projet.
- Pourquoi Community Service possède les publications.
- Comment Angular atteint le backend.
- Ce que fait et ne fait pas le Gateway.
- Comment une requête REST traverse le système.
- Comment une pull request rejoint la branche intégrée.
- Comment le Sprint 2 peut ajouter les lieux sans réécrire Community Service.

---

# 16. Travail volontairement reporté

| Élément différé | Direction prévue |
|---|---|
| Authentification | Identity Service ou solution externe approuvée au Sprint 2 ou 3. |
| Autorisation | Contrôler propriété et rôles dans le service propriétaire. |
| Annuaire des lieux | Location & Matching Service au Sprint 2. |
| Preuves d'association | Suggestions et cycle de vie contrôlé au Sprint 2. |
| Pages professionnelles | Business Service au Sprint 3. |
| Mur professionnel | Vue éligible sur les associations au Sprint 3. |
| Matching IA | Fournisseur optionnel derrière une interface après règles et revue manuelle. |
| Notifications | Après stabilisation des workflows principaux. |
| Cartes | Après validation du besoin MVP. |
| Évaluations et réputation | Hors Sprint 1 sauf changement explicite du périmètre. |

---

# 17. Conseil final à l'équipe

Ne mesurez pas le Sprint 1 au nombre de classes, endpoints ou services créés. Mesurez-le à la capacité de cinq débutants à expliquer et exécuter ensemble un workflow complet.

Le résultat important n'est pas simplement :

```text
« Nous avons créé un service Spring Boot et une application Angular. »
```

Le résultat important est :

```text
« Nous avons défini une limite de service, un contrat API,
travaillé en parallèle, intégré via un Gateway,
testé le résultat et expliqué pourquoi le service suivant
pourra être ajouté sans devenir propriétaire des mauvaises données. »
```

Cette base rendra le matching des lieux du Sprint 2 et les pages professionnelles du Sprint 3 beaucoup plus faciles à réaliser. Une première tranche intégrée, petite et propre est le meilleur point de départ pour une équipe qui apprend les microservices.
