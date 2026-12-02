# TounsiGuide — Roadmap Microservices en 3 sprints

**Statut :** document de planification initiale  
**Backend :** Spring Boot, architecture microservices  
**Frontend :** Angular  
**Objectif :** construire progressivement une application fonctionnelle tout en développant, intégrant et validant les microservices.

> Cette feuille de route reste volontairement simple et informelle. Elle sert à discuter de la direction du projet et à répartir le travail. Elle ne fige pas encore tous les choix techniques, les outils d'infrastructure ou les détails de conception.

---

## 1. Vision générale

Le projet sera développé comme une petite architecture distribuée composée de quelques services métier clairement séparés. L'objectif n'est pas de créer un microservice pour chaque entité, mais de construire progressivement les services nécessaires au workflow principal de TounsiGuide.

### Services envisagés

```text
Angular Frontend
       |
 API Gateway / point d'entrée
       |
 +------------------+-------------------+-------------------+
 |                  |                   |                   |
Community       Location &         Business          Identity
Service         Matching Service   Service            Service
```

Les services seront introduits progressivement :

- **Community Service :** publications, commentaires, fil général et contenu communautaire.
- **Location & Matching Service :** lieux canoniques, suggestions, preuves et associations publication-lieu.
- **Business Service :** pages professionnelles, vérification, membres de page et mur professionnel.
- **Identity Service :** comptes, authentification et autorisation, introduit après la première démonstration métier.
- **API Gateway :** point d'accès commun pour Angular et intégration entre les services, selon le niveau de simplicité retenu.

Les commentaires restent initialement dans le Community Service. Le mur professionnel reste dans le Business Service. La recherche, la modération avancée, les notifications et l'IA ne deviennent pas automatiquement des microservices séparés.

---

## 2. Progression globale des trois sprints

| Sprint | Objectif principal | Maturité attendue |
|---|---|---|
| Sprint 1 | Construire un prototype communautaire distribué | L'utilisateur peut consulter le fil, créer une publication et commenter depuis Angular. |
| Sprint 2 | Ajouter les lieux, les associations et la sécurité de base | Une publication peut être reliée à un lieu de manière contrôlée, avec confirmation et correction. Les comptes et permissions commencent à être protégés. |
| Sprint 3 | Ajouter les pages professionnelles et finaliser l'intégration | Le parcours complet publication → lieu → page professionnelle → mur est démontrable avec authentification, autorisation et tests d'intégration. |

### Principe de progression

```text
Sprint 1 : le produit fonctionne
Sprint 2 : le produit comprend les lieux et commence à être sécurisé
Sprint 3 : le produit devient une application intégrée et cohérente
```

La sécurité n'est pas ignorée pendant le Sprint 1. Les endpoints peuvent utiliser des données de démonstration, des identifiants temporaires ou un environnement contrôlé. En revanche, l'implémentation complète de l'authentification et de l'autorisation est volontairement repoussée afin de montrer rapidement la valeur métier.

---

# 3. Sprint 1 — Prototype distribué et communauté

## Objectif du sprint

Obtenir une première version démontrable de TounsiGuide avec Angular et plusieurs services Spring Boot capables de communiquer. Le résultat principal est le fil communautaire, sans dépendre encore de la résolution des lieux ni d'une infrastructure de sécurité complète.

## Microservices développés

### Community Service — première version

Responsabilités :

- Créer une publication.
- Consulter le fil général.
- Consulter le détail d'une publication.
- Ajouter un commentaire.
- Gérer les statuts de base d'une publication.
- Utiliser des utilisateurs de démonstration temporaires si nécessaire.

### API Gateway ou point d'entrée commun — version minimale

Responsabilités :

- Exposer un point d'accès clair pour Angular.
- Router les appels vers le Community Service.
- Préparer l'intégration future des autres services.

Le Gateway peut rester très simple au début. L'objectif est de valider le flux global, pas de construire toute l'infrastructure d'une plateforme de production.

## Fonctionnalités principales

- Page d'accueil avec fil général.
- Liste des publications.
- Détail d'une publication.
- Création d'une publication.
- Ajout de commentaires.
- États vides et gestion basique des erreurs.
- Données de démonstration pour les utilisateurs et publications.
- Première documentation des API entre Angular et le backend.

## Tâches backend Spring Boot

1. Créer le Community Service avec ses endpoints REST principaux.
2. Définir les premiers objets métier : publication, commentaire et auteur de démonstration.
3. Ajouter validation des données et réponses d'erreur cohérentes.
4. Préparer la persistance minimale ou un stockage adapté au prototype.
5. Créer le point d'entrée commun utilisé par Angular.
6. Documenter les contrats d'API utilisés par le frontend.
7. Ajouter des tests unitaires et quelques tests d'intégration du Community Service.
8. Préparer l'exécution locale des services, par exemple avec une configuration de développement commune.
9. Établir les conventions communes : format JSON, identifiants, dates, pagination éventuelle et erreurs.

## Tâches d'intégration

- Angular appelle le point d'entrée backend.
- Le Gateway ou point d'entrée route les appels vers le Community Service.
- Les contrats API sont partagés avec l'équipe frontend avant l'implémentation complète des écrans.
- Un premier scénario de bout en bout est testé : récupération du fil, création d'une publication et ajout d'un commentaire.
- Les erreurs réseau et les services indisponibles sont affichés proprement côté Angular.

## Milestones Angular

1. Créer la structure initiale de l'application Angular.
2. Mettre en place la navigation de base.
3. Développer la page du fil général.
4. Développer le composant de détail d'une publication.
5. Développer le formulaire de création d'une publication.
6. Développer l'affichage et la saisie des commentaires.
7. Ajouter les états de chargement, les erreurs et les états vides.
8. Préparer les services Angular d'accès aux API afin d'éviter de placer les appels HTTP directement dans les composants.

## Tests et validation

- Tester les endpoints du Community Service.
- Tester la validation d'une publication et d'un commentaire.
- Tester l'appel Angular vers le backend.
- Tester le scénario de bout en bout publication-commentaire.
- Vérifier que le frontend ne dépend pas directement d'une base de données.
- Vérifier que le fil reste utilisable si un appel secondaire échoue.
- Faire une revue de la démonstration avec les parties prenantes.

## Incrément livrable

À la fin du Sprint 1, l'équipe doit disposer de :

- Un Community Service Spring Boot fonctionnel.
- Un point d'entrée utilisable par Angular.
- Une application Angular capable d'afficher le fil, créer une publication et ajouter un commentaire.
- Un premier environnement d'exécution intégré.
- Des contrats API et conventions communes documentés.
- Un premier scénario de test de bout en bout.

## Démonstration du Sprint 1

```text
Ouvrir l'application Angular
        ↓
Consulter le fil général
        ↓
Créer une publication
        ↓
Afficher la publication
        ↓
Ajouter un commentaire
        ↓
Actualiser le fil
```

La démonstration doit également montrer que la publication ne nécessite ni BusinessPage ni Location.

---

# 4. Sprint 2 — Lieux, associations et sécurité de base

## Objectif du sprint

Ajouter le Location & Matching Service et faire évoluer Angular afin de montrer qu'une publication peut être reliée progressivement à un lieu réel. Introduire également l'authentification et les premières autorisations, une fois le workflow métier de base déjà visible.

## Microservices développés ou étendus

### Location & Matching Service — première version

Responsabilités :

- Créer et consulter des `Location` canoniques.
- Rechercher des lieux candidats.
- Enregistrer les suggestions de lieux.
- Enregistrer les preuves et leur provenance.
- Gérer les associations entre publications et lieux.
- Gérer les statuts proposée, confirmée, contestée et rejetée.
- Permettre la confirmation ou la clarification par l'auteur.
- Fournir un mécanisme manuel ou basé sur des règles.

### Community Service — extension

Responsabilités supplémentaires :

- Exposer les publications au Location Service selon un contrat défini.
- Accepter ou publier les événements nécessaires, par exemple `PostCreated`.
- Afficher le statut d'association lorsqu'il est disponible.
- Maintenir l'indépendance du fil général.

### Identity Service — introduction progressive

Responsabilités minimales :

- Créer ou gérer les comptes.
- Authentifier les utilisateurs.
- Fournir l'identité aux autres services.
- Introduire les rôles de base : membre et administrateur.

Un fournisseur externe d'identité peut être évalué ici si cela réduit le travail d'infrastructure et reste acceptable pour le projet. Les autorisations métier importantes doivent toutefois rester contrôlées par le service qui possède la ressource.

## Fonctionnalités principales

- Annuaire simple des lieux.
- Recherche de lieux candidats.
- Suggestion d'un lieu dans une discussion.
- Confirmation, rejet ou clarification par l'auteur.
- Association proposée ou confirmée entre une publication et un lieu.
- Publication laissée non résolue lorsque les preuves sont insuffisantes.
- Correction ou contestation d'une association.
- Inscription et connexion de base.
- Première protection des actions réservées aux membres.
- Première protection des actions administratives.

## Tâches backend Spring Boot

1. Créer le Location & Matching Service.
2. Définir les contrats entre Community Service et Location Service.
3. Ajouter le modèle de lieu, de preuve et d'association.
4. Implémenter la recherche de lieux candidats.
5. Implémenter le cycle de vie d'une association.
6. Ajouter le mécanisme de suggestion sans permettre à un commentaire de modifier directement une association.
7. Ajouter la confirmation, le rejet, la contestation et la correction.
8. Ajouter une première correspondance déterministe ou une revue manuelle.
9. Introduire l'Identity Service ou intégrer un fournisseur d'identité externe.
10. Propager l'identité de l'utilisateur vers les services concernés.
11. Ajouter les premières règles d'autorisation : création réservée aux membres, confirmation réservée à l'auteur, décisions sensibles réservées aux rôles autorisés.
12. Ajouter des tests de contrats et des tests d'intégration entre services.

## Tâches d'intégration

- Le Community Service expose une publication au Location Service via REST ou événement.
- Le Location Service peut retourner les candidats et le statut d'association au frontend via le Gateway.
- Angular peut afficher une association en attente sans modifier directement la publication.
- Le workflow fonctionne même si le matching automatique est indisponible.
- L'identité utilisateur est transmise aux services sans que chaque service réimplémente toute l'authentification.
- Les contrats sont testés indépendamment des implémentations internes.

## Milestones Angular

1. Ajouter les écrans de recherche et de consultation des lieux.
2. Ajouter l'affichage des suggestions et indices associés à une publication.
3. Ajouter les actions de confirmation, rejet et clarification pour l'auteur.
4. Ajouter l'affichage du statut d'association et des éléments de preuve.
5. Ajouter les écrans de correction ou de contestation.
6. Ajouter l'inscription et la connexion.
7. Ajouter les contrôles frontend correspondant aux rôles, tout en conservant les vérifications backend.
8. Ajouter les états de traitement : association en attente, non résolue, confirmée ou contestée.
9. Préserver le fil général comme point d'entrée principal, même lorsqu'une association existe.

## Tests et validation

- Tester la recherche et la récupération d'un lieu.
- Vérifier qu'un commentaire suggérant un lieu ne crée pas directement une association.
- Tester le cycle de vie complet d'une association.
- Vérifier qu'une publication non résolue reste visible dans le fil.
- Tester la correction sans supprimer la publication originale.
- Tester l'indisponibilité du matching automatique.
- Tester les contrats Community-Location.
- Tester l'inscription, la connexion et les permissions de base.
- Vérifier que les contrôles frontend ne remplacent pas les contrôles backend.
- Réaliser une démonstration utilisateur et recueillir les retours sur la compréhension des statuts.

## Incrément livrable

À la fin du Sprint 2, l'équipe doit disposer de :

- Un Location & Matching Service fonctionnel.
- Une association publication-lieu traçable.
- Un workflow de suggestion, confirmation, contestation et correction.
- Une solution de repli manuelle ou fondée sur des règles.
- Un Identity Service ou une intégration d'identité fonctionnelle.
- Des premières règles d'authentification et d'autorisation.
- Une interface Angular enrichie avec les lieux, les associations et les comptes.
- Des tests d'intégration entre les principaux services.

## Démonstration du Sprint 2

```text
Se connecter
        ↓
Publier une recommandation
        ↓
Suggérer un lieu dans la discussion
        ↓
Afficher le lieu candidat et les preuves
        ↓
Confirmer ou rejeter l'association
        ↓
Voir le statut de l'association
        ↓
Corriger ou contester si nécessaire
```

La démonstration doit montrer qu'une publication peut rester non résolue et que l'absence de matching ne bloque pas le fil général.

---

# 5. Sprint 3 — Pages professionnelles et application intégrée

## Objectif du sprint

Ajouter le Business Service et compléter le workflow principal de TounsiGuide : une publication communautaire est associée à un lieu, une entreprise vérifiée crée ou revendique une page liée à ce lieu, puis les publications éligibles apparaissent sur le mur professionnel.

## Microservices développés ou étendus

### Business Service — première version

Responsabilités :

- Demandes de création ou de revendication d'une page.
- Preuves et vérification professionnelle.
- Décision de l'administrateur.
- Membres et rôles de page.
- Informations officielles de l'entreprise.
- Liaison avec un `Location` existant.
- Mur professionnel.
- Masquage spécifique au mur.
- Signalement par un représentant professionnel.

### Identity Service — extension

Responsabilités supplémentaires :

- Gestion plus complète des rôles et droits.
- Validation des rôles administrateur et représentant professionnel.
- Propagation fiable de l'identité aux appels interservices.
- Révocation ou suspension lorsque le périmètre le nécessite.

### Community et Location Services — intégration finale

Responsabilités supplémentaires :

- Fournir au Business Service les publications et associations nécessaires.
- Respecter les statuts de publication et d'association.
- Préserver l'historique des publications.
- Publier ou consommer les événements utiles à l'intégration du mur.

## Fonctionnalités principales

- Demande de page professionnelle.
- Vérification et approbation par un administrateur.
- Liaison page-lieu sans créer de doublon inutile.
- Gestion des membres autorisés de la page.
- Gestion des informations officielles.
- Affichage des publications éligibles sur le mur.
- Affichage des publications historiques.
- Masquage d'une publication du mur uniquement.
- Signalement d'un contenu par l'entreprise.
- Respect des règles de publication, de confidentialité et d'association.
- Authentification et autorisation appliquées sur le parcours complet.

## Tâches backend Spring Boot

1. Créer le Business Service.
2. Définir les contrats avec Identity, Location et Community Services.
3. Implémenter la demande et la revue de vérification.
4. Implémenter les rôles et membres de page.
5. Implémenter la liaison BusinessPage-Location.
6. Implémenter la récupération des publications éligibles pour le mur.
7. Implémenter le masquage propre au mur sans modifier la publication source.
8. Ajouter les contrôles d'autorisation sur les actions professionnelles et administratives.
9. Ajouter les règles de sécurité sur les publications restreintes, supprimées, non résolues ou contestées.
10. Ajouter la gestion des erreurs et des indisponibilités interservices.
11. Ajouter les tests de contrats, de sécurité et de bout en bout.
12. Préparer une configuration d'exécution commune pour la démonstration finale.

## Tâches d'intégration

- Angular passe par le point d'entrée commun pour accéder aux services.
- Business Service consulte le Location Service pour le lieu lié.
- Business Service récupère les publications et associations nécessaires sans modifier les données propriétaires des autres services.
- Identity Service fournit l'identité et les rôles nécessaires à chaque contrôle.
- Les événements ou appels REST sont utilisés uniquement là où ils apportent une valeur claire.
- Les erreurs d'un service ne doivent pas entraîner silencieusement la suppression ou la modification de données dans un autre service.
- Le workflow complet est testé dans un environnement intégré.

## Milestones Angular

1. Ajouter la recherche et la consultation des pages professionnelles.
2. Ajouter le formulaire de demande ou de revendication d'une page.
3. Ajouter l'interface de revue administrateur.
4. Ajouter la gestion des informations officielles.
5. Ajouter la gestion des membres et rôles de page selon le périmètre retenu.
6. Ajouter le mur professionnel.
7. Afficher les publications historiques et nouvelles éligibles.
8. Ajouter l'action de masquage propre au mur.
9. Afficher clairement la différence entre le fil général et le mur professionnel.
10. Ajouter les messages d'erreur, états de chargement et états de service indisponible.
11. Finaliser la navigation et le parcours de démonstration de bout en bout.

## Tests et validation

- Tester qu'un utilisateur non vérifié ne peut pas gérer une page.
- Tester l'approbation et le rejet d'une demande professionnelle.
- Tester la liaison avec un `Location` existant.
- Tester l'affichage des publications historiques.
- Vérifier que le mur ne montre pas les publications supprimées, restreintes ou non éligibles.
- Vérifier que le masquage du mur ne supprime pas la publication du fil général.
- Vérifier qu'un représentant ne peut pas modifier ou supprimer la publication originale.
- Tester les permissions au niveau backend et non seulement dans Angular.
- Tester les erreurs et indisponibilités interservices.
- Exécuter les tests de régression des Sprints 1 et 2.
- Réaliser une validation complète avec les parties prenantes.

## Incrément livrable

À la fin du Sprint 3, l'équipe doit disposer de :

- Un Business Service fonctionnel.
- Un workflow de vérification professionnelle.
- Une liaison BusinessPage-Location.
- Un mur professionnel basé sur les associations existantes.
- Un masquage spécifique au mur.
- Une authentification et une autorisation couvrant le workflow principal.
- Une application Angular présentant le parcours complet.
- Un environnement intégré et une suite de tests de régression.
- Une liste des limites connues et des évolutions futures.

## Démonstration du Sprint 3

```text
Se connecter comme membre
        ↓
Publier une recommandation
        ↓
Associer la publication à un Location
        ↓
Demander une BusinessPage
        ↓
Se connecter comme administrateur
        ↓
Vérifier la demande
        ↓
Lier la page au Location existant
        ↓
Afficher le mur professionnel
        ↓
Masquer la publication sur le mur
        ↓
Vérifier qu'elle reste dans le fil général
```

Cette démonstration doit prouver la distinction essentielle entre :

```text
Publication originale
Location canonique
BusinessPage officielle
Visibilité sur le mur
```

---

# 6. Intégration entre les sprints

## Passage du Sprint 1 au Sprint 2

Le Sprint 1 fournit les publications et commentaires dont le Location Service aura besoin. Avant de commencer le Sprint 2, le scénario suivant doit être stable :

```text
Angular → Gateway → Community Service → publication visible
```

Le Sprint 2 peut ensuite ajouter la lecture de cette publication par le Location Service sans modifier la responsabilité du Community Service.

### Dépendance principale

Le Location Service dépend de l'identifiant de publication et des informations nécessaires à l'analyse, mais il ne devient pas propriétaire du contenu de la publication.

## Passage du Sprint 2 au Sprint 3

Le Sprint 2 fournit les `Location` et les associations nécessaires au Business Service. Avant de commencer le Sprint 3, l'équipe doit pouvoir démontrer :

```text
Publication → suggestion → preuve → association confirmée ou non résolue
```

Le Business Service pourra alors utiliser les associations existantes pour construire le mur professionnel.

### Dépendance principale

Le Business Service dépend du `Location` canonique et des associations, mais il ne crée pas une copie indépendante des publications communautaires.

## Après le Sprint 3

Le projet dispose d'un candidat MVP intégré. Les évolutions possibles comprennent :

- Ajouter un matching IA derrière une interface de fournisseur.
- Améliorer la recherche et la découverte géographique.
- Renforcer l'audit et la modération.
- Ajouter des notifications asynchrones.
- Étendre l'application mobile si nécessaire.
- Améliorer la résilience, la supervision et les performances.
- Revoir les frontières des services à partir de mesures réelles plutôt que d'hypothèses.

---

# 7. Introduction progressive de l'IA pour le matching

L'IA peut être ajoutée au Location & Matching Service sans modifier le workflow métier principal, à condition de la traiter comme un fournisseur de suggestions.

```text
Location & Matching Service
          |
          +── Matching par règles
          +── Revue manuelle
          +── Fournisseur IA optionnel
```

Le fournisseur IA peut recevoir le texte de la publication, les commentaires pertinents et les lieux candidats. Il doit retourner une suggestion, un niveau de confiance et des éléments de preuve.

Le Location Service reste responsable de :

- L'état final de l'association.
- La conservation des preuves.
- La demande de confirmation à l'auteur.
- La contestation et la correction.
- Le fonctionnement lorsque l'IA est indisponible.

L'IA peut donc être introduite après le Sprint 2 ou pendant le Sprint 3 comme amélioration contrôlée. Elle ne doit pas être une condition pour publier, consulter le fil ou utiliser le workflow principal.

---

# 8. Règles simples de collaboration d'équipe

Pour éviter que les microservices deviennent des silos :

- Chaque service possède un responsable principal, mais au moins deux membres doivent comprendre son fonctionnement.
- Les développeurs travaillent sur des parcours verticaux qui traversent plusieurs services.
- Les contrats API sont discutés avant l'implémentation complète.
- Chaque sprint contient une tâche d'intégration réelle, pas seulement des travaux isolés.
- Angular est développé pendant le même sprint que les endpoints concernés.
- Les tests d'intégration sont partagés par l'équipe.
- Les décisions importantes sont écrites dans un journal de décisions court.
- Les services restent peu nombreux et orientés métier.
- Aucun service ne modifie directement la base de données d'un autre service.

---

# 9. Résultat attendu

À la fin des trois sprints, l'équipe doit pouvoir présenter une application Angular alimentée par plusieurs microservices Spring Boot :

```text
Un membre publie
        ↓
La publication est discutée
        ↓
Un Location est proposé ou confirmé
        ↓
Une entreprise demande une page
        ↓
Un administrateur vérifie la demande
        ↓
La page est liée au Location
        ↓
Les publications éligibles apparaissent sur le mur
        ↓
Le mur peut être modifié sans supprimer le fil général
```

Le projet aura alors démontré :

- Une décomposition métier en microservices.
- Une évolution Angular parallèle au backend.
- Des communications interservices.
- Une intégration progressive.
- Une introduction différée mais réelle de l'authentification et de l'autorisation.
- Un workflow de matching compatible avec une future intégration IA.
- Une progression visible et démontrable à la fin de chaque sprint.

La priorité reste de livrer un parcours complet et compréhensible, plutôt que de multiplier les services ou les outils d'infrastructure sans valeur démontrable.
