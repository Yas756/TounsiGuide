# TounsiGuide — Rapport officiel de développement en 3 sprints

**Statut :** baseline officielle de planification  
**Backend :** Spring Boot, architecture microservices  
**Frontend :** Angular  
**Référence :** `TounsiGuide_Master_Project_Prompt_V2.docx`

> Ce document est un support de planification Scrum destiné à l'équipe et aux enseignants. Il présente une progression claire du projet. Les choix détaillés d'infrastructure, de base de données, de broker et de fournisseurs externes restent à confirmer pendant l'analyse technique.

---

## 1. Vision globale

TounsiGuide permet de publier des recommandations locales, d'identifier progressivement les lieux concernés, puis de relier ces lieux à des pages professionnelles vérifiées.

| Service / composant | Responsabilité principale |
|---|---|
| **Community Service** | Publications, commentaires et fil général. |
| **Location & Matching Service** | Lieux canoniques, suggestions, preuves et associations publication-lieu. |
| **Business Service** | Pages professionnelles, vérification, membres et mur professionnel. |
| **Identity Service** | Comptes, authentification et autorisation, introduites progressivement. |
| **API Gateway / point d'entrée** | Accès commun du frontend Angular aux services backend. |
| **Angular Frontend** | Interface utilisateur et démonstration de tous les parcours. |

Les commentaires restent initialement dans le Community Service, le mur reste dans le Business Service et l'IA reste un fournisseur optionnel du Location & Matching Service.

## 2. Progression globale

| Sprint | Phase | Résultat principal | Maturité attendue |
|---|---|---|---|
| **Sprint 1** | Prototype communautaire distribué | Consulter le fil, publier et commenter depuis Angular. | Prototype fonctionnel |
| **Sprint 2** | Lieux, associations et sécurité initiale | Relier une publication à un lieu avec preuves, correction et comptes de base. | Prototype métier enrichi |
| **Sprint 3** | Pages professionnelles et intégration finale | Vérifier une page, la lier à un lieu et afficher les publications sur le mur. | MVP intégré démontrable |

```text
Sprint 1 : publier et discuter
        ↓
Sprint 2 : identifier et associer un lieu
        ↓
Sprint 3 : vérifier une entreprise et afficher son mur
```

L'authentification complète est reportée au Sprint 2 ou au Sprint 3 pour montrer rapidement le cœur métier. Les autorisations finales devront néanmoins être appliquées par les services propriétaires des ressources.

---

# 3. Sprint 1 — Prototype communautaire distribué

## 3.1 Fiche du sprint

| Élément | Description |
|---|---|
| **Sprint Goal** | Construire une première tranche Angular + Spring Boot permettant de publier et discuter. |
| **Services développés** | Community Service et API Gateway ou point d'entrée minimal. |
| **Frontend** | Fil général, détail, création de publication et commentaires. |
| **Sécurité** | Données de démonstration et accès contrôlé ; authentification complète différée. |
| **Incrément** | Une publication peut exister sans `Location` ni `BusinessPage`. |
| **Revue** | Fil → publication → commentaire. |

## 3.2 Périmètre

| Dans le sprint | Hors périmètre / différé |
|---|---|
| Fil général et consultation des publications. | Matching de lieux. |
| Création et détail d'une publication. | Pages professionnelles et murs. |
| Commentaires. | Authentification complète. |
| Validation et erreurs de base. | IA, cartes et évaluations. |
| Premier appel Angular → backend. | Modération avancée. |

## 3.3 User stories et exigences fonctionnelles

| ID | User story | FR liée | Critère d'acceptation |
|---|---|---|---|
| S1-US01 | En tant que visiteur, je veux consulter le fil public afin de découvrir les discussions locales. | FR-02 | Le fil affiche les publications disponibles et un état vide. |
| S1-US02 | En tant que membre, je veux créer une publication sans sélectionner de lieu ou de page. | FR-02, FR-03 | La publication est enregistrée sans association obligatoire. |
| S1-US03 | En tant que membre, je veux consulter le détail d'une publication. | FR-02 | Le contenu, l'auteur, la date et les commentaires sont visibles. |
| S1-US04 | En tant que membre, je veux commenter une publication. | FR-04 | Le commentaire est rattaché à la bonne publication. |
| S1-US05 | En tant qu'auteur, je veux modifier ou supprimer ma publication selon la politique. | FR-03 | L'action est limitée à l'auteur dans le périmètre prévu. |
| S1-US06 | En tant qu'utilisateur, je veux signaler un contenu problématique. | FR-13 | Le signalement est enregistré sans suppression automatique. |

## 3.4 Services et tâches backend

| Service | Tâches principales | Livrable |
|---|---|---|
| **Community Service** | Initialiser Spring Boot ; créer les endpoints publication/commentaire ; valider les entrées ; gérer les statuts ; préparer la persistance. | API communautaire fonctionnelle. |
| **API Gateway** | Router les appels Angular vers le Community Service ; définir un point d'accès stable. | Accès commun du frontend. |
| **Conventions communes** | Définir JSON, identifiants, dates, pagination et erreurs. | Contrat d'API partagé. |
| **Tests backend** | Tests unitaires et premiers tests d'intégration. | Base de qualité automatisée. |

## 3.5 Tâches et jalons Angular

| ID | Tâche | Résultat attendu |
|---|---|---|
| S1-F01 | Initialiser Angular et la navigation. | Application lançable. |
| S1-F02 | Développer la page du fil. | Publications visibles. |
| S1-F03 | Développer le détail d'une publication. | Contenu et commentaires visibles. |
| S1-F04 | Développer le formulaire de publication. | Publication envoyée à l'API. |
| S1-F05 | Développer affichage et saisie des commentaires. | Discussion fonctionnelle. |
| S1-F06 | Ajouter chargement, erreurs et états vides. | Expérience utilisable. |
| S1-F07 | Centraliser les appels HTTP dans des services Angular. | Frontend maintenable. |

## 3.6 Intégrations

| Source | Cible | Type | Objectif |
|---|---|---|---|
| Angular | Gateway | REST | Consulter et modifier le contenu. |
| Gateway | Community Service | Routage REST | Acheminer les requêtes. |
| Community Service | Base du service | Accès interne | Conserver publications et commentaires. |
| Backend | Frontend | Contrat JSON | Permettre le développement parallèle. |

## 3.7 Tests et validation

| Activité | Vérification |
|---|---|
| Tests API | Création, consultation et erreurs. |
| Tests Angular | Fil, formulaire, détail et commentaires. |
| Test d'intégration | Angular → Gateway → Community Service. |
| Validation métier | Une publication existe sans lieu ni page. |
| Sprint Review | Démonstration publication-commentaire. |

## 3.8 Livrables et démonstration

| Livrable | Description |
|---|---|
| Community Service | Service Spring Boot exécutable. |
| Angular | Fil, détail, création et commentaires. |
| Intégration | Point d'entrée et premier scénario E2E. |
| Documentation | Contrats API et conventions initiales. |
| Tests | Tests backend, frontend et intégration. |

```text
Ouvrir Angular → consulter le fil → créer une publication
→ afficher la publication → ajouter un commentaire
```

**Critère de sortie :** le parcours publication-commentaire fonctionne dans un environnement intégré et les parties prenantes valident le fil général comme base du projet.

---

# 4. Sprint 2 — Lieux, associations et sécurité initiale

## 4.1 Fiche du sprint

| Élément | Description |
|---|---|
| **Sprint Goal** | Ajouter l'identification contrôlée des lieux et les premières fonctions de sécurité. |
| **Services développés** | Location & Matching Service et première version de l'Identity Service. |
| **Services étendus** | Community Service et Gateway. |
| **Frontend** | Recherche de lieux, suggestions, statuts, connexion et actions protégées. |
| **Incrément** | Une publication peut être associée à un lieu avec preuves et correction. |
| **Revue** | Publier → suggérer → confirmer ou examiner → associer ou rester non résolu. |

## 4.2 Périmètre

| Dans le sprint | Hors périmètre / différé |
|---|---|
| Annuaire et recherche de lieux. | IA obligatoire. |
| Suggestions, preuves et provenance. | Cartographie complète. |
| Confirmation, rejet, contestation et correction. | Fusion automatique de doublons. |
| Publications non résolues. | Notifications avancées et évaluations. |
| Inscription, connexion et rôles de base. | Toutes les fonctions de production. |

## 4.3 User stories et exigences fonctionnelles

| ID | User story | FR liée | Critère d'acceptation |
|---|---|---|---|
| S2-US01 | En tant que membre, je veux rechercher un lieu afin d'identifier l'endroit évoqué. | FR-06, FR-14 | Des lieux candidats sont retournés. |
| S2-US02 | En tant que membre, je veux suggérer un lieu dans un commentaire. | FR-04, FR-08 | La suggestion devient une preuve, pas une association directe. |
| S2-US03 | En tant qu'auteur, je veux confirmer, rejeter ou clarifier un lieu. | FR-03, FR-08 | L'action est authentifiée et traçable. |
| S2-US04 | En tant que plateforme, je veux laisser une publication non résolue si les preuves sont insuffisantes. | FR-07, FR-08 | Aucune association forcée n'est créée. |
| S2-US05 | En tant que réviseur autorisé, je veux décider du statut d'une association. | FR-08, FR-15 | Statut, preuve, acteur et date sont conservés. |
| S2-US06 | En tant qu'utilisateur, je veux demander la correction d'une mauvaise association. | FR-08, FR-13 | La publication originale n'est pas supprimée. |
| S2-US07 | En tant que membre, je veux créer un compte et me connecter. | FR-01 | Le compte peut être authentifié. |
| S2-US08 | En tant que système, je veux contrôler les actions protégées. | FR-01 | Les permissions sont vérifiées côté backend. |

## 4.4 Services et tâches backend

| Service | Tâches principales | Livrable |
|---|---|---|
| **Location & Matching** | Lieux, alias, candidats, preuves et associations. | Service de résolution fonctionnel. |
| **Community Service** | Exposer les publications nécessaires ; afficher le statut d'association ; préserver le fil. | Contrat stable avec Location. |
| **Identity Service** | Comptes, connexion, identité et rôles membre/administrateur. | Authentification de base. |
| **Gateway** | Router les nouveaux services et propager l'identité. | Point d'accès intégré. |
| **Matching fallback** | Règles déterministes ou revue manuelle. | Fonctionnement sans IA. |

## 4.5 Tâches et jalons Angular

| ID | Tâche | Résultat attendu |
|---|---|---|
| S2-F01 | Écran de recherche et consultation des lieux. | Candidats consultables. |
| S2-F02 | Affichage des suggestions et preuves. | Évidence compréhensible. |
| S2-F03 | Confirmation, rejet et clarification par l'auteur. | Actions métier disponibles. |
| S2-F04 | Affichage du statut, de la confiance et de la provenance. | Association explicable. |
| S2-F05 | Correction et contestation. | Parcours de rectification. |
| S2-F06 | Inscription et connexion. | Compte utilisateur fonctionnel. |
| S2-F07 | Affichage conditionnel des actions selon les rôles. | Interface adaptée, sans remplacer le backend. |
| S2-F08 | États en attente, non résolu, confirmé et contesté. | Cycle de vie visible. |

## 4.6 Intégrations

| Source | Cible | Type | Objectif |
|---|---|---|---|
| Community Service | Location Service | REST ou événement `PostCreated` | Fournir le contenu nécessaire. |
| Location Service | Angular via Gateway | REST | Retourner candidats, preuves et statuts. |
| Angular | Identity Service via Gateway | REST | Inscription et connexion. |
| Identity Service | Services protégés | Token ou identité propagée | Identifier l'appelant. |

## 4.7 Tests et validation

| Activité | Vérification |
|---|---|
| Tests unitaires | États, preuves et règles d'association. |
| Tests de contrats | Compatibilité Community / Location / Identity. |
| Tests de sécurité | Actions interdites aux utilisateurs non autorisés. |
| Tests de résilience | Fonctionnement sans matching automatique. |
| Tests Angular | États, actions d'auteur et connexion. |
| Validation métier | Un commentaire ne modifie jamais directement une association. |

## 4.8 Livrables et démonstration

| Livrable | Description |
|---|---|
| Location Service | Annuaire, recherche, preuves et associations. |
| Identity Service | Connexion et premiers rôles. |
| Workflow métier | Suggestion, confirmation, correction et contestation. |
| Angular | Lieux, statuts, comptes et actions protégées. |
| Qualité | Tests d'intégration et de contrats. |

```text
Se connecter → publier → suggérer un lieu → afficher les preuves
→ confirmer ou rejeter → voir le statut → corriger ou contester
```

**Critère de sortie :** l'association est contrôlée, traçable et réversible ; une publication non résolue reste visible dans le fil général.

---

# 5. Sprint 3 — Pages professionnelles et MVP intégré

## 5.1 Fiche du sprint

| Élément | Description |
|---|---|
| **Sprint Goal** | Compléter le parcours publication → lieu → page professionnelle → mur. |
| **Service développé** | Business Service. |
| **Services intégrés** | Community, Location & Matching, Identity et Gateway. |
| **Frontend** | Demande de page, revue, page officielle, mur et masquage. |
| **Sécurité** | Authentification et autorisation appliquées au parcours complet. |
| **Incrément** | MVP intégré démontrant la valeur distinctive de TounsiGuide. |
| **Revue** | Publication → association → vérification → mur → masquage sans suppression du fil. |

## 5.2 Périmètre

| Dans le sprint | Hors périmètre / différé |
|---|---|
| Demande et vérification d'une page. | Analytics avancées. |
| Liaison page-lieu. | Réputation complète. |
| Membres et rôles de page. | Notifications temps réel. |
| Informations officielles. | Navigation cartographique complète. |
| Mur et publications historiques. | Modération automatisée à grande échelle. |
| Masquage propre au mur. | IA obligatoire pour le matching. |

## 5.3 User stories et exigences fonctionnelles

| ID | User story | FR liée | Critère d'acceptation |
|---|---|---|---|
| S3-US01 | En tant que représentant, je veux demander une page afin d'établir une présence officielle. | FR-09 | La demande contient demandeur, cible, preuves et statut. |
| S3-US02 | En tant qu'administrateur, je veux vérifier ou rejeter une demande. | FR-09, FR-15 | La décision est protégée et traçable. |
| S3-US03 | En tant qu'administrateur, je veux lier une page à un lieu existant. | FR-10 | Aucun lieu doublon inutile n'est créé. |
| S3-US04 | En tant que membre de page, je veux gérer les informations officielles autorisées. | FR-09 | Les droits dépendent du rôle et du statut. |
| S3-US05 | En tant que visiteur ou membre, je veux consulter le mur professionnel. | FR-11 | Le mur retourne les publications éligibles. |
| S3-US06 | En tant que représentant, je veux masquer une publication de mon mur sans la supprimer du fil. | FR-12 | Le masquage est propre au mur. |
| S3-US07 | En tant que représentant, je veux signaler un contenu problématique. | FR-13 | Le signalement ne supprime pas automatiquement le contenu. |
| S3-US08 | En tant que partie prenante, je veux voir les publications historiques après la création d'une page. | FR-11, FR-15 | Les publications apparaissent sans copie ni republication. |

## 5.4 Services et responsabilités

| Service | Travaux prévus | Règle de responsabilité |
|---|---|---|
| **Business Service** | Page, vérification, membres, informations officielles, mur et masquage. | Ne modifie pas directement le contenu original. |
| **Identity Service** | Rôles administrateur, membre et représentant ; validation des droits. | Fournit l'identité ; le service propriétaire vérifie les droits métier. |
| **Location Service** | Lieu lié et statut des associations. | Reste propriétaire de l'identité du lieu. |
| **Community Service** | Publications et statuts de publication. | Reste propriétaire des publications originales. |
| **Gateway** | Routage et accès frontend. | Ne remplace pas les autorisations métier. |

## 5.5 Tâches backend et frontend

| ID | Tâche | Responsable technique | Livrable |
|---|---|---|---|
| S3-B01 | Créer le Business Service Spring Boot. | Backend | Service exécutable. |
| S3-B02 | Implémenter demande, revue, approbation et rejet. | Backend | Vérification professionnelle. |
| S3-B03 | Implémenter membres et rôles de page. | Backend | Accès de page contrôlé. |
| S3-B04 | Implémenter liaison BusinessPage-Location. | Backend | Page liée au lieu canonique. |
| S3-B05 | Implémenter le mur à partir des associations existantes. | Backend | Publications éligibles visibles. |
| S3-B06 | Implémenter le masquage sans modifier le fil. | Backend | Visibilité propre au mur. |
| S3-B07 | Appliquer autorisation et sécurité complètes. | Backend / intégration | Parcours protégé. |
| S3-F01 | Ajouter demande et revue de page dans Angular. | Frontend | Formulaires fonctionnels. |
| S3-F02 | Ajouter page officielle et gestion des informations. | Frontend | Présence professionnelle visible. |
| S3-F03 | Ajouter le mur et les publications historiques. | Frontend | Vue professionnelle cohérente. |
| S3-F04 | Ajouter masquage, erreurs et indisponibilités. | Frontend | Curation locale démontrable. |
| S3-T01 | Ajouter contrats, tests E2E et régression. | Toute l'équipe | MVP validé. |

## 5.6 Intégrations

| Source | Cible | Type | Objectif |
|---|---|---|---|
| Business Service | Location Service | REST ou événement | Vérifier le lieu lié et les associations. |
| Business Service | Community Service | REST ou projection contrôlée | Obtenir les publications sans les modifier. |
| Business Service | Identity Service | Token / validation | Vérifier le rôle du représentant ou administrateur. |
| Angular | Gateway | REST | Utiliser un point d'accès commun. |
| Tous les services | Tests E2E | Contrats et scénarios | Valider le parcours complet. |

## 5.7 Tests et validation

| Activité | Vérification |
|---|---|
| Vérification | Approbation, rejet, suspension et rôles. |
| Autorisation | Un utilisateur non autorisé ne gère pas une page ni le mur. |
| Liaison | La page utilise le lieu canonique existant. |
| Mur | Publications confirmées, historiques, supprimées, restreintes et contestées. |
| Intégrité | Le masquage du mur ne modifie pas la publication originale. |
| Contrats | Compatibilité Business / Location / Community / Identity. |
| Frontend | Page, mur, masquage et erreurs. |
| Régression | Scénarios des Sprints 1 et 2. |
| Validation finale | Démonstration selon la définition de réussite du master prompt. |

## 5.8 Livrables et démonstration

| Livrable | Description |
|---|---|
| Business Service | Pages, vérification, membres et mur. |
| Intégration | Liaison page-lieu et récupération des publications. |
| Sécurité | Authentification et autorisation du parcours. |
| Angular | Page, mur, historique et masquage. |
| Qualité | Tests contrats, intégration, sécurité et régression. |
| MVP | Démonstrateur complet et limites connues documentées. |

```text
Se connecter comme membre → publier → associer à un lieu
→ demander une page → validation administrateur → lier au lieu
→ consulter le mur → masquer sur le mur → vérifier le fil général
```

**Critère de sortie :** le parcours complet est démontrable avec permissions, décisions traçables, publications historiques et séparation entre mur et fil général.

---

# 6. Dépendances et jalons inter-sprints

| Transition | Dépendance | Jalon de validation |
|---|---|---|
| Préparation → Sprint 1 | Contrats de base et environnement local. | Angular appelle le premier service Spring Boot. |
| Sprint 1 → Sprint 2 | Publications et commentaires stables. | Une publication existe sans lieu ni page. |
| Sprint 2 → Sprint 3 | Lieux et associations traçables. | Une publication peut être confirmée, contestée ou rester non résolue. |
| Sprint 3 → MVP | Services intégrés et tests passants. | Publication → lieu → page → mur fonctionne de bout en bout. |

## Conditions de passage

- Le Location Service ne commence pas sans contrat stable pour les publications.
- Le Business Service ne dépend pas d'une copie indépendante des publications.
- Angular est développé pendant le même sprint que les endpoints concernés.
- Les intégrations sont testées pendant les sprints et non uniquement à la fin.

---

# 7. Risques et mesures de réduction

| Risque | Impact | Mesure |
|---|---|---|
| Trop de microservices | Charge d'intégration excessive. | Limiter les services aux domaines principaux. |
| Frontend développé en retard | Démonstrations incomplètes. | Angular est un livrable de chaque sprint. |
| Contrats instables | Blocage entre équipes. | Documenter et tester les contrats dès le Sprint 1. |
| Sécurité reportée trop longtemps | Reprise importante au Sprint 3. | Introduire comptes et permissions de base au Sprint 2. |
| Base partagée sans règles | Couplage entre services. | Chaque service possède ses données et expose des contrats. |
| Matching IA obligatoire | Blocage si l'IA est indisponible. | Règles et revue manuelle avant l'IA. |
| Business Service modifie les publications | Violation des règles métier. | Le Community Service reste propriétaire du contenu. |
| Intégration tardive | Échec de la démonstration finale. | Scénario de bout en bout à chaque Sprint Review. |

---

# 8. Répartition indicative et collaboration

Cette répartition organise le travail sans créer de silos permanents. Chaque service doit avoir un responsable principal et au moins un membre secondaire capable de le maintenir.

| Domaine | Sprint 1 | Sprint 2 | Sprint 3 |
|---|---|---|---|
| Community Service | Développement principal | Extension et contrat Location | Régression et intégration Business |
| Location & Matching | Analyse des besoins | Développement principal | Intégration avec Business |
| Identity | Données de démonstration | Développement ou intégration initiale | Sécurité complète et rôles |
| Business Service | Préparation des contrats | Analyse et conception | Développement principal |
| Angular | Fil et publication | Lieux, associations et connexion | Pages, mur et parcours final |
| Intégration et tests | Premier E2E | Contrats et résilience | E2E, sécurité et régression |

Les développeurs doivent travailler sur des parcours verticaux :

```text
Sprint 1 : écran de publication + endpoint + test d'intégration
Sprint 2 : écran d'association + contrat Location + autorisation
Sprint 3 : écran du mur + appels interservices + test E2E
```

---

# 9. Définition de terminé

Une fonctionnalité est terminée lorsque :

- Elle est intégrée dans Angular et les services Spring Boot concernés.
- Les critères d'acceptation sont respectés.
- Les erreurs et états invalides sont traités.
- Les permissions sont contrôlées au niveau backend lorsque nécessaire.
- Les tests concernés passent.
- Le contrat interservice est documenté et stable.
- La fonctionnalité peut être démontrée avec des données préparées.
- Les limites et décisions ouvertes sont documentées.
- Elle respecte les distinctions du master prompt : publication, lieu, page, association et visibilité du mur.

---

# 10. Résultat final attendu

```text
Un membre publie une recommandation
        ↓
La communauté discute
        ↓
Un lieu est proposé et associé de manière contrôlée
        ↓
Une entreprise demande une page
        ↓
Un administrateur vérifie la demande
        ↓
La page est liée au lieu canonique
        ↓
Les publications éligibles apparaissent sur le mur
        ↓
Le mur peut masquer une publication sans supprimer le fil général
```

À la fin des trois sprints, le projet doit démontrer :

- Une architecture microservices Spring Boot limitée et compréhensible.
- Une application Angular développée à chaque sprint.
- Des contrats et intégrations entre services.
- Une progression visible à chaque Sprint Review.
- Une authentification et une autorisation introduites progressivement.
- Une base compatible avec l'ajout futur d'un matching IA.
- Le respect des distinctions entre publication, lieu, page professionnelle, association et visibilité du mur.
