# TounsiGuide — Feuille de route Scrum de développement en trois sprints

**Statut du document :** Base de planification  
**Source de référence :** `TounsiGuide_Master_Project_Prompt.docx`  
**Principe de planification :** Les exigences et les risques validés orientent les décisions de conception ultérieures. Cette feuille de route ne fige pas prématurément la pile technologique, l'architecture détaillée, le schéma de base de données, le fournisseur d'IA ou l'approche d'implémentation mobile.

---

## 1. Objectif et hypothèses de planification

Ce rapport définit une feuille de route Scrum pratique en trois sprints pour développer et démontrer le concept produit TounsiGuide. Chaque sprint produit un incrément utilisable et démontrable, et pas uniquement une analyse ou un travail technique isolé.

La feuille de route suit le workflow central du master prompt :

> Un membre de la communauté publie une publication indépendamment d'une page professionnelle ; la plateforme peut ensuite associer la discussion à un `Location` canonique ; une `BusinessPage` vérifiée peut alors afficher les publications historiques et nouvelles éligibles sur son mur professionnel, sans contrôler le fil général.

La séquence proposée est volontairement incrémentale :

1. **Sprint 1 — Fondations de la publication communautaire :** mettre en place le fil général, les comptes, les publications, les commentaires et la gouvernance de base.
2. **Sprint 2 — Identité des lieux et association contrôlée :** introduire l'annuaire des `Location`, les preuves, les suggestions, le cycle de vie des associations et le processus de correction.
3. **Sprint 3 — Présence professionnelle vérifiée et workflow de bout en bout :** introduire la vérification des pages, la liaison avec les lieux, les murs professionnels, le masquage spécifique au mur et le parcours complet démontrable.

Les limites des sprints sont des limites de planification, et non des limites d'architecture définitives. L'équipe doit préserver les distinctions métier du master prompt tout en laissant les choix d'implémentation émerger des exigences validées, des contraintes universitaires, de la capacité de l'équipe et de l'analyse technique.

### Hypothèses de planification

- L'équipe travaille sur des sprints consécutifs d'une durée approximativement égale. La durée exacte doit être définie par l'équipe.
- L'incrément d'un sprint doit être intégré, exécutable et adapté à une démonstration auprès des parties prenantes.
- Chaque sprint comprend des activités de refinement, d'implémentation, de test, de revue et de rétrospective.
- Les décisions ouvertes du master prompt restent explicitement visibles et ne sont résolues que lorsqu'elles sont nécessaires à l'incrément suivant.
- L'IA n'est pas une condition préalable au workflow principal. Une correspondance fondée sur des règles ou une revue manuelle doit rester possible.
- La livraison mobile est évaluée progressivement, plutôt que considérée comme acquise en parallèle du premier incrément web.

---

## 2. Progression du produit et modèle de maturité

| Moment | Maturité du produit | Ce que les parties prenantes peuvent vérifier |
|---|---|---|
| Avant le Sprint 1 | Vision et modèle conceptuel | Le problème, les acteurs, les règles principales et les décisions ouvertes sont compris. |
| Revue du Sprint 1 | Prototype de publication communautaire | Un membre peut s'inscrire, publier, consulter le fil, commenter et gérer son propre contenu. |
| Revue du Sprint 2 | Prototype de connaissance locale recherchable | Une publication peut rester non résolue, recevoir des indices sur un lieu et suivre un cycle de vie d'association traçable. |
| Revue du Sprint 3 | Incrément MVP TounsiGuide de bout en bout | Une page professionnelle vérifiée peut être liée à un `Location` et afficher les publications communautaires éligibles, tandis que le masquage du mur reste distinct de la suppression du fil. |
| Après le Sprint 3 | Candidat MVP / base d'intégration | L'équipe dispose d'un démonstrateur cohérent et d'un backlog priorisé pour la consolidation, l'extension mobile, une recherche plus riche et les capacités différées. |

La progression la plus importante ne correspond pas au nombre d'écrans. Elle correspond à la validation progressive des règles d'intégrité de la plateforme : indépendance de la publication, résolution contrôlée de l'identité, autorité professionnelle vérifiée et séparation entre la visibilité sur le mur et le statut global du contenu.

---

# 3. Sprint 1 — Fondations de la publication communautaire

## Objectif du sprint

Livrer un premier périmètre de publication communautaire utilisable dans lequel les membres inscrits peuvent participer à un fil général sans devoir connaître au préalable un `Location` ou une `BusinessPage`.

## Périmètre du sprint

Le Sprint 1 se concentre sur l'environnement de publication initial. Il ne doit pas tenter de résoudre la correspondance avec les lieux, la vérification des entreprises, l'intégration de l'IA, les évaluations, les cartes ou la personnalisation avancée. L'objectif est de valider les interactions sociales de base et les limites de permission liées au contenu appartenant aux utilisateurs.

## User stories principales et exigences fonctionnelles

| ID | User story / exigence | Orientation d'acceptation |
|---|---|---|
| S1-US1 | En tant que visiteur, je veux consulter le contenu public afin de découvrir les discussions locales avant de m'inscrire. | Le contenu public est lisible conformément aux règles de visibilité convenues. |
| S1-US2 | En tant que visiteur, je veux m'inscrire et me connecter afin de participer. | La création du compte et l'authentification fonctionnent avec validation et gestion sûre des erreurs. |
| S1-US3 | En tant que membre, je veux publier sans sélectionner de page professionnelle ou de `Location` afin de partager immédiatement une connaissance locale utile. | Une publication peut être créée sans association. |
| S1-US4 | En tant que membre, je veux consulter le fil général afin de découvrir le contenu communautaire. | Les résultats sont ordonnés, paginés ou limités, et affichent correctement le statut de publication. |
| S1-US5 | En tant que membre, je veux commenter une publication afin de participer à la discussion. | Le commentaire est rattaché à la bonne publication et respecte les règles de compte et de modération. |
| S1-US6 | En tant qu'auteur d'une publication, je veux modifier ou supprimer ma propre publication conformément à la politique. | La propriété est contrôlée par le backend ou un service d'autorité équivalent, et pas uniquement par les contrôles de l'interface. |
| S1-US7 | En tant qu'utilisateur, je veux signaler un contenu problématique afin qu'il puisse entrer dans un processus de revue. | Le signalement est enregistré sans supprimer automatiquement la cible. |

Ces stories couvrent les exigences FR-01, FR-02, FR-03, FR-04 et la partie initiale de FR-13 du master prompt. Les exigences d'association et de mur professionnel restent volontairement hors du périmètre d'implémentation de ce sprint.

## Activités de développement

1. Confirmer les parcours utilisateurs minimaux, les hypothèses de visibilité, les états de compte et les règles de propriété nécessaires au démonstrateur.
2. Transformer les concepts `User`, `Post`, `Comment`, `Report/ModerationCase` et les statuts de publication en backlog prêt à implémenter, sans figer prématurément l'ensemble du modèle de base de données.
3. Mettre en place le premier incrément applicatif intégré : accès au compte, fil, création de publication, détail d'une publication, commentaires et gestion du contenu appartenant à l'utilisateur.
4. Implémenter la validation et l'autorisation côté serveur pour les opérations sur les publications et les commentaires.
5. Ajouter la récupération de base du fil avec une stratégie claire d'ordonnancement et de limitation des résultats.
6. Enregistrer suffisamment les changements d'état importants pour le débogage et la traçabilité future.
7. Maintenir la distinction entre une publication non associée et une publication ayant un `Location` connu ; aucune page professionnelle fictive ne doit être créée uniquement pour permettre la publication.
8. Mettre en place un parcours d'intégration automatisé afin que le travail terminé soit continuellement combiné, plutôt que démontré uniquement depuis des branches isolées.
9. Affiner le backlog de résolution de l'identité des lieux à partir des observations du premier incrément fonctionnel.

## Activités de test et de validation

- Valider l'inscription, les échecs d'authentification et la gestion du statut du compte.
- Vérifier qu'un utilisateur non authentifié ne peut pas effectuer d'actions réservées aux membres.
- Vérifier qu'un membre ne peut pas modifier ou supprimer la publication ou le commentaire d'un autre membre.
- Vérifier qu'une publication peut être créée et affichée sans `Location` ni `BusinessPage`.
- Tester la création, la récupération et le rattachement des commentaires à la bonne publication.
- Tester le comportement des statuts de publication pour les contenus normaux, restreints et supprimés, selon le périmètre convenu.
- Tester la création d'un signalement et confirmer qu'un signalement ne garantit pas à lui seul la suppression.
- Tester l'ordonnancement du fil, la pagination ou les limites, les états vides et la gestion des entrées invalides.
- Réaliser une démonstration de convivialité du parcours publication-commentaire auprès des parties prenantes.
- Documenter les questions non résolues relatives à la confidentialité, à la modération, à la conservation des données et à la suppression des comptes pour le Sprint 2 ou les décisions ultérieures.

## Incréments livrables

1. Un périmètre de fil communautaire exécutable.
2. Un parcours d'inscription et de connexion, sous réserve du périmètre final de l'authentification.
3. La création, la consultation, la modification et la suppression par son propriétaire d'une publication.
4. Le commentaire des publications.
5. La soumission basique de signalements.
6. Des tests automatisés couvrant les règles de permission et de propriété les plus importantes.
7. Un backlog affiné et un journal de décisions pour la résolution de l'identité des lieux.

## Contenu de la démonstration de revue du sprint

La revue doit présenter un scénario cohérent :

1. Un visiteur consulte le fil public.
2. Le visiteur s'inscrit ou se connecte.
3. Le membre publie une recommandation concernant un café, un service, une plage ou un autre sujet local, sans sélectionner de page professionnelle.
4. Un autre membre consulte la publication et commente avec un indice possible.
5. L'auteur modifie ou clarifie sa propre publication.
6. Un utilisateur signale un élément problématique, ce qui démontre qu'un signalement crée un signal de revue plutôt que de supprimer silencieusement le contenu.
7. L'équipe démontre qu'un autre utilisateur ne peut pas modifier la publication originale.

La revue doit préciser explicitement que l'indice concernant un lieu présent dans le commentaire est, à ce stade, uniquement du contenu de discussion ; il n'associe pas directement la publication à un `Location`.

## Critères de sortie du sprint

Le Sprint 1 est terminé lorsque l'incrément intégré peut être démontré depuis l'accès au compte jusqu'à la publication et à la discussion, que les tests critiques de propriété passent et que les parties prenantes confirment que le fil général constitue une base valide pour le futur workflow d'association aux lieux.

---

# 4. Sprint 2 — Identité des lieux et association contrôlée

## Objectif du sprint

Permettre à la plateforme de représenter des `Location` canoniques et de gérer les suggestions et associations entre publications et lieux avec des preuves, une provenance, une incertitude et des chemins de correction, tout en conservant les publications non résolues dans le fil général.

## Périmètre du sprint

Le Sprint 2 traite le problème différenciant de résolution d'identité. Il doit commencer par une recherche déterministe, une correspondance normalisée, une confirmation explicite de l'utilisateur lorsque cela est approprié et/ou une revue manuelle. L'IA peut être étudiée derrière une interface, mais elle ne doit pas devenir une dépendance de livraison ni une autorité incontestable.

## User stories principales et exigences fonctionnelles

| ID | User story / exigence | Orientation d'acceptation |
|---|---|---|
| S2-US1 | En tant que membre, je veux rechercher les `Location` connus afin de comprendre quel lieu réel peut être concerné par une discussion. | La recherche retourne des lieux candidats avec suffisamment d'informations d'identification. |
| S2-US2 | En tant que membre, je veux suggérer un lieu dans un commentaire afin de fournir une preuve utile sans modifier la publication d'un autre utilisateur. | La suggestion est enregistrée comme preuve ou objet de suggestion, et non comme association directe. |
| S2-US3 | En tant qu'auteur original, je veux confirmer, rejeter ou clarifier un `Location` suggéré. | L'action de l'auteur est authentifiée, traçable et n'efface pas les preuves antérieures. |
| S2-US4 | En tant que plateforme, je veux laisser une publication non résolue lorsque les preuves sont insuffisantes. | Aucune association forcée ni aucun `Location` inventé n'est créé. |
| S2-US5 | En tant que réviseur autorisé, je veux proposer, confirmer, contester ou rejeter une association avec une justification. | Le statut, l'acteur ou la source de décision, la date et les preuves sont conservés. |
| S2-US6 | En tant qu'administrateur ou opérateur autorisé, je veux maintenir les `Location` canoniques et identifier les doublons potentiels. | La gestion des doublons permet une revue et ne fusionne pas silencieusement les enregistrements sur la seule base d'une similarité faible. |
| S2-US7 | En tant qu'utilisateur, je veux demander la correction d'une association incorrecte. | La correction entre dans un processus de revue distinct de la suppression de la publication. |
| S2-US8 | En tant que plateforme, je veux que la correspondance reste disponible lorsqu'un service d'IA est indisponible. | Un mécanisme fondé sur des règles, la recherche ou une revue manuelle reste utilisable. |

Ces stories couvrent FR-04, FR-06, FR-07, FR-08 et les parties pertinentes de FR-15. La politique exacte de seuil pour l'association automatique reste une décision produit explicite et ne doit être définie qu'après l'obtention de suffisamment de retours sur le workflow implémenté.

## Activités de développement

1. Examiner les retours du Sprint 1 et sélectionner le plus petit workflow de lieu et d'association capable de démontrer le concept produit.
2. Définir les états opérationnels minimaux de `Location`, `PostLocationAssociation`, des preuves, des suggestions et des cas de correction ou de revue.
3. Ajouter les capacités de découverte et de maintenance des lieux appropriées aux rôles convenus.
4. Représenter séparément les sources de preuve : texte de la publication, commentaires, clarification ou confirmation de l'auteur, alias, indices d'adresse ou de zone et décisions humaines lorsque cela est pertinent.
5. Implémenter un cycle de vie contrôlé de l'association, par exemple proposée, confirmée, contestée et rejetée.
6. Garantir que la publication originale reste consultable indépendamment dans le fil général, quel que soit l'état de son association.
7. Ajouter d'abord un mécanisme de correspondance déterministe ou de recherche de candidats. Si l'IA est étudiée, l'isoler derrière une interface remplaçable et enregistrer son résultat comme une preuve, et non comme une vérité.
8. Ajouter une revue des candidats en doublon ou des protections contre les conflits évidents entre enregistrements de lieux.
9. Ajouter un traitement traçable des corrections sans supprimer la discussion originale ni perdre silencieusement l'historique de l'association.
10. Affiner les exigences relatives aux pages professionnelles à partir des contraintes découvertes sur les associations et les lieux.

## Activités de test et de validation

- Tester la création et la récupération d'un `Location` avec les informations d'identité et les données pratiques requises.
- Vérifier qu'une publication peut avoir zéro, une ou, si cela reste dans le périmètre, plusieurs associations sans être dupliquée dans le fil général.
- Vérifier qu'une suggestion aléatoire dans un commentaire ne modifie pas directement l'association de la publication.
- Tester les parcours de confirmation, de rejet et de clarification par l'auteur.
- Tester les états d'association proposée, confirmée, contestée et rejetée.
- Tester la conservation des preuves et la provenance de la décision.
- Vérifier qu'une preuve insuffisante laisse la publication non résolue.
- Tester la correction et la gestion des contestations sans supprimer la publication source.
- Tester le comportement des candidats en doublon et vérifier qu'une similarité faible ne déclenche pas une fusion irréversible.
- Tester le mécanisme de repli lorsque l'assistance à la correspondance est désactivée ou indisponible.
- Valider l'explicabilité : un réviseur peut identifier pourquoi une association a été proposée ou confirmée.
- Organiser une revue avec les parties prenantes pour vérifier que le vocabulaire des preuves et des statuts est compréhensible.

## Incréments livrables

1. Un annuaire de base des `Location`, consultable par recherche ou navigation.
2. Un workflow contrôlé de suggestion de lieu à partir des commentaires ou d'une clarification.
3. Un cycle de vie d'association publication-lieu avec preuves et provenance.
4. Un parcours de confirmation ou de rejet par l'auteur, ou de revue manuelle, selon la politique MVP convenue.
5. Un comportement pour les publications non résolues qui préserve l'expérience du fil général.
6. Un workflow de correction et de contestation.
7. Un mécanisme de repli fondé sur des règles ou une revue manuelle, indépendant de la disponibilité de l'IA.
8. Des tests automatisés portant sur l'intégrité des associations, les preuves, les permissions et le mécanisme de repli.

## Contenu de la démonstration de revue du sprint

La revue doit montrer l'ensemble du parcours de résolution d'identité :

1. Un membre publie une publication sans sélectionner de `Location`.
2. Un autre membre commente avec le nom possible d'un lieu.
3. La plateforme enregistre le commentaire comme indice, et non comme rattachement direct.
4. L'auteur confirme ou rejette l'indice, ou un réviseur examine les preuves.
5. Une association candidate est présentée avec son statut, sa confiance ou sa justification et sa source de preuve.
6. Un réviseur confirme l'association ou la laisse non résolue lorsque les preuves sont insuffisantes.
7. L'équipe conteste ou corrige une association incorrecte et démontre que la publication originale reste dans le fil général.
8. La correspondance est répétée sans assistance de l'IA afin de montrer que le workflow principal reste opérationnel.

## Critères de sortie du sprint

Le Sprint 2 est terminé lorsque les parties prenantes peuvent voir une publication passer d'une discussion non résolue à une association traçable avec un `Location`, ou rester non résolue, sans modification directe non autorisée, perte de preuves ou confusion entre le statut d'association et le statut de publication.

---

# 5. Sprint 3 — Présence professionnelle vérifiée et incrément MVP de bout en bout

## Objectif du sprint

Achever le workflow différenciant de bout en bout en permettant à des représentants professionnels autorisés de demander et de gérer une `BusinessPage` vérifiée liée à un `Location` canonique, tout en affichant les publications communautaires éligibles sur un mur professionnel séparé avec des contrôles de visibilité propres au mur.

## Périmètre du sprint

Le Sprint 3 s'appuie sur les fondations communautaires et d'association stabilisées. Il introduit l'autorité professionnelle et le comportement du mur professionnel, mais ne cherche pas à livrer toutes les fonctionnalités professionnelles futures. Les analyses avancées, la réputation avancée, les notifications en temps réel, les fils personnalisés, la navigation cartographique complète et la modération automatisée à grande échelle restent candidates à un développement ultérieur, sauf exigence explicite.

## User stories principales et exigences fonctionnelles

| ID | User story / exigence | Orientation d'acceptation |
|---|---|---|
| S3-US1 | En tant que représentant, je veux demander la création ou la revendication d'une `BusinessPage` afin d'établir une présence officielle. | La demande contient le demandeur, la page ou le `Location` ciblé, les preuves, le statut et l'historique de revue. |
| S3-US2 | En tant qu'administrateur, je veux vérifier ou rejeter une demande professionnelle afin que les droits de gestion ne soient accordés qu'après revue. | L'approbation contrôle les droits de gestion de la page et est auditable. |
| S3-US3 | En tant qu'administrateur, je veux lier une page approuvée à un `Location` existant lorsque cela est possible. | Le workflow évite de créer des `Location` en double simplement parce qu'une page est nouvelle. |
| S3-US4 | En tant que membre approuvé d'une page, je veux gérer les informations professionnelles autorisées. | Les champs de la page sont protégés par le rôle du membre et le statut de la page. |
| S3-US5 | En tant que visiteur ou membre, je veux consulter un mur professionnel contenant les publications associées éligibles. | Le mur interroge les publications selon l'association, le statut de publication, la confidentialité et les exceptions de visibilité propres au mur. |
| S3-US6 | En tant que représentant professionnel, je veux masquer une publication éligible sur mon mur sans la supprimer du fil général. | Une exception de visibilité propre au mur est enregistrée et ne modifie pas le statut de publication source. |
| S3-US7 | En tant que représentant professionnel, je veux signaler un contenu problématique pour revue par la plateforme. | Le signalement ne garantit pas la suppression et n'accorde pas de pouvoir de modération unilatéral. |
| S3-US8 | En tant que partie prenante, je veux voir apparaître les publications historiques lorsqu'une page est créée ultérieurement. | Le mur utilise les associations existantes plutôt que du contenu copié ou republié. |

Ces stories couvrent FR-09 à FR-13 et complètent le concept central de bout en bout.

## Activités de développement

1. Confirmer les preuves minimales acceptables et les responsabilités des réviseurs pour la vérification professionnelle.
2. Ajouter les états de demande, revue, approbation, rejet et suspension d'une `BusinessPage` nécessaires au démonstrateur.
3. Ajouter les contrôles d'appartenance à la page et de rôle pour les représentants professionnels autorisés.
4. Lier une `BusinessPage` approuvée à un `Location` existant, avec des protections contre les doublons.
5. Implémenter les champs officiels de l'entreprise séparément du contenu des publications communautaires.
6. Implémenter le mur professionnel comme une vue dérivée des publications éligibles associées au `Location` lié.
7. Appliquer aux résultats du mur les règles de statut de publication, de confidentialité, de statut d'association et de visibilité propre au mur.
8. Implémenter le masquage propre au mur avec l'acteur, l'horodatage et, si nécessaire, une justification ou un statut.
9. Préserver la publication originale, son auteur, sa date de publication initiale et sa disponibilité dans le fil général lorsqu'un représentant la masque sur le mur.
10. Intégrer le parcours complet et supprimer les raccourcis temporaires qui pourraient masquer les limites de permission.
11. Préparer la démonstration finale du MVP, la liste des limites connues et le backlog post-Sprint 3.

## Activités de test et de validation

- Vérifier qu'un demandeur non vérifié ne peut pas gérer les informations officielles de la page.
- Tester les comportements d'approbation, de rejet, de suspension et de révocation de rôle selon le périmètre retenu.
- Vérifier que l'approbation d'une page ne signifie pas que les affirmations communautaires sont vraies ou approuvées.
- Tester la liaison page-lieu et les protections contre les `Location` en double.
- Tester l'éligibilité du mur pour les associations confirmées, non résolues ou contestées, ainsi que pour les publications restreintes ou supprimées.
- Tester l'affichage des publications historiques après la création d'une page.
- Vérifier que le masquage du mur ne retire pas une publication du fil général ou du profil de son auteur, sauf si une autre règle indépendante s'applique.
- Vérifier qu'un représentant ne peut pas modifier ou supprimer la publication originale d'un autre utilisateur.
- Tester la séparation entre le signalement professionnel et la modération par la plateforme.
- Tester l'autorisation à la frontière du service ou de l'API, et pas uniquement via les contrôles frontend.
- Exécuter les tests de régression des workflows des Sprints 1 et 2.
- Réaliser une validation de bout en bout avec les parties prenantes selon la définition de réussite du master prompt.

## Incréments livrables

1. Un workflow de demande de `BusinessPage` et de vérification par l'administrateur.
2. La liaison `BusinessPage`-`Location`.
3. La gestion des membres autorisés et des informations de la page.
4. Un mur professionnel affichant les publications communautaires actuelles et historiques éligibles.
5. Le comportement de masquage ou de réaffichage propre au mur, indépendant du statut de publication source.
6. Un parcours de signalement professionnel et un transfert basique vers la modération.
7. Un démonstrateur intégré de bout en bout, depuis la publication communautaire jusqu'au mur professionnel vérifié.
8. Un candidat MVP testé en régression, avec limites documentées et backlog de suivi.

## Contenu de la démonstration de revue du sprint

La revue doit montrer l'histoire complète du produit :

1. Un membre de la communauté publie une recommandation sans sélectionner de page professionnelle.
2. Un indice de discussion et une confirmation de l'auteur produisent une association traçable avec un `Location`.
3. Un représentant professionnel demande une page pour ce `Location` existant.
4. Un administrateur examine les preuves et approuve la demande.
5. La page approuvée est liée au `Location` existant au lieu de créer un doublon.
6. Le mur professionnel affiche la publication créée précédemment et son contexte original.
7. Le représentant masque la publication sur le mur.
8. L'équipe vérifie que la publication reste dans le fil général et que le représentant ne peut ni la modifier ni la supprimer.
9. Une association contestée ou une publication restreinte est montrée comme exclue ou traitée conformément à la politique convenue.
10. Le même workflow principal est montré comme restant fonctionnel sans correspondance dépendante de l'IA.

## Critères de sortie du sprint

Le Sprint 3 est terminé lorsque l'équipe peut démontrer le workflow complet publication-Location-BusinessPage-mur professionnel avec des permissions applicables, des décisions traçables, le comportement des publications historiques et une séparation claire entre la curation du mur et la modération du fil général.

---

# 6. Intégration inter-sprints et plan de transition

## Sprint 0 / préparation avant le Sprint 1

Avant le début du développement, l'équipe doit établir uniquement la base minimale de planification :

- Confirmer les parties prenantes, la fréquence des revues, la durée des sprints et la définition de terminé.
- Transformer le master prompt en backlog produit priorisé.
- Identifier les contraintes universitaires, notamment les attentes mobiles, les langues supportées, les obligations de confidentialité et de données, ainsi que les contraintes d'hébergement ou de déploiement.
- Décider quelles questions produit ouvertes bloquent le Sprint 1. Ne pas résoudre à l'avance toutes les décisions futures.
- Définir l'environnement minimal de démonstration et la politique de données de test.

Cette préparation ne constitue pas un quatrième sprint produit. Il s'agit d'une courte activité d'alignement destinée à éviter les reprises inutiles.

## Transition du Sprint 1 vers le Sprint 2

Le Sprint 1 fournit la source stable de contenu communautaire que le Sprint 2 analysera et organisera. La dépendance principale est que les publications et commentaires doivent être valides indépendamment avant l'introduction de la logique d'association.

**Jalon :** Une publication peut exister sans `Location`.  
**Risque réduit :** La plateforme ne devient pas dépendante de l'identification d'un lieu au moment de la publication.  
**Retour attendu :** Les utilisateurs peuvent-ils publier et discuter naturellement ? Les règles de propriété et de signalement sont-elles compréhensibles ?

Les résultats du Sprint 1 doivent déterminer si le Sprint 2 nécessite des parcours de clarification plus solides, une meilleure recherche, des hypothèses de visibilité révisées ou une intervention plus explicite d'un modérateur.

## Transition du Sprint 2 vers le Sprint 3

Le Sprint 2 fournit les fondations du `Location` canonique et des associations sur lesquelles dépendent les `BusinessPage`. Le Sprint 3 ne doit pas créer un modèle de contenu indépendant centré sur les pages ni dupliquer les publications communautaires.

**Jalon :** Une publication peut être associée à un `Location` par un processus contrôlé et explicable.  
**Risque réduit :** Les murs professionnels ne deviennent pas une source de contenu non vérifié ou copié manuellement.  
**Retour attendu :** Les utilisateurs et les réviseurs comprennent-ils les preuves, la confiance, les statuts et le comportement de correction ?

L'équipe ne doit pas commencer le Sprint 3 avant de pouvoir démontrer qu'une association peut être contestée ou corrigée sans supprimer la publication source ni corrompre le fil général.

## Transition après le Sprint 3

Le Sprint 3 produit un candidat MVP, et non la preuve que tous les sujets produit sont terminés. Le backlog suivant doit être priorisé à partir des retours des parties prenantes et des risques techniques observés.

Les travaux probables après le Sprint 3 comprennent :

- Renforcer l'autorisation, la confidentialité, la conservation des données et la suppression des comptes.
- Améliorer la recherche, les index, la pagination et les performances.
- Étendre la livraison mobile si elle est nécessaire et validée par rapport aux contraintes universitaires.
- Renforcer l'historique d'audit et les outils de modération.
- Ajouter des informations plus riches sur les `Location` et la découverte géographique si cela est justifié.
- Introduire l'assistance de l'IA uniquement lorsqu'elle améliore la qualité de la correspondance sans créer un point unique de défaillance.
- Résoudre les décisions différées relatives aux évaluations, au multilinguisme, aux notifications et à la réputation.

---

# 7. Mode opératoire Scrum pour les trois sprints

## Gestion du backlog

Les stories doivent être affinées juste assez pour rendre l'incrément suivant réalisable. Chaque story doit contenir des critères d'acceptation, les implications en matière de permissions, les considérations d'intégrité des données et un résultat démontrable. Les éléments transversaux importants doivent être découpés verticalement autant que possible.

## Définition de terminé pour un incrément

Une fonctionnalité n'est pas considérée comme terminée simplement parce que du code existe. La définition minimale de terminé doit inclure :

- Le comportement est intégré dans le périmètre produit exécutable.
- Les critères d'acceptation sont respectés.
- Le comportement des autorisations et des états invalides est testé.
- Les tests de régression des comportements précédents concernés passent.
- La fonctionnalité ne présente aucun conflit connu avec les principes produit du master prompt.
- Les données ou étapes nécessaires à la démonstration auprès des parties prenantes sont préparées.
- Les limites connues et les décisions non résolues sont documentées.

## Orientations pour les revues et rétrospectives

Chaque Sprint Review doit recueillir des retours sur la convivialité et la justesse métier. Il faut demander aux parties prenantes non seulement si la fonctionnalité semble utile, mais également si la plateforme préserve les distinctions prévues entre publications, `Location`, pages, associations et visibilité sur le mur.

Chaque rétrospective doit identifier :

- Les reprises causées par des exigences peu claires.
- Les risques d'autorisation ou d'intégrité des données découverts tardivement.
- Les étapes manuelles qui devraient être simplifiées.
- Les lacunes de test susceptibles de menacer l'incrément suivant.
- Les décisions nécessitant la confirmation explicite du Product Owner.

---

# 8. Principaux risques et stratégie d'atténuation

| Risque | Impact | Atténuation dans cette feuille de route |
|---|---|---|
| Engagement prématuré sur l'architecture ou la technologie | Reprises et contraintes avant la compréhension des exigences | Maintenir les Sprints 1 et 2 centrés sur les workflows validés et les règles métier ; différer les choix détaillés jusqu'à l'obtention de preuves. |
| Traiter un commentaire comme une association directe | Identité de lieu non autorisée ou incorrecte | Modéliser les commentaires comme des preuves ou des suggestions ; seuls les workflows contrôlés modifient le statut d'association. |
| Confondre `Location` et `BusinessPage` | Enregistrements en double et modèle d'autorité incorrect | Construire le comportement canonique des lieux avant la vérification des pages et exiger la liaison page-lieu. |
| Permettre aux représentants professionnels de contrôler le fil général | Suppression de critiques et violations de politique | Implémenter séparément la visibilité propre au mur et le statut de la publication source, puis tester explicitement cette séparation. |
| Dépendance excessive à l'IA | Le produit principal échoue lorsque le service est indisponible ou incertain | Livrer un mécanisme de repli déterministe ou manuel et stocker la sortie de l'IA comme preuve, et non comme vérité. |
| Extension du périmètre aux cartes, évaluations, analyses ou au multilinguisme | Incapacité à terminer le workflow MVP différenciant | Traiter ces sujets comme différés, sauf si une exigence documentée les rend indispensables. |
| Application faible des autorisations | Défaillances de sécurité et d'intégrité | Tester les permissions au niveau du service backend faisant autorité et inclure des cas négatifs dans chaque sprint. |
| Construction de modules isolés sans intégration continue | Échec d'intégration découvert tardivement | Exiger un incrément exécutable et intégré ainsi qu'une validation de régression à chaque Sprint Review. |
| Règles de confidentialité et de conservation non résolues | Risque de conformité et de confiance | Faire de ces sujets des décisions explicites du backlog avant la consolidation orientée production. |

---

# 9. Résultat attendu de la feuille de route

À la fin des trois sprints, TounsiGuide doit disposer d'un incrément MVP démontrable qui prouve la valeur distinctive du produit, et non de simples écrans déconnectés :

- Les membres de la communauté peuvent publier des connaissances locales utiles sans page officielle.
- Les discussions peuvent ensuite être reliées à un `Location` canonique grâce à une gestion contrôlée et explicable des preuves.
- Les représentants professionnels vérifiés peuvent gérer une page officielle liée à ce `Location`.
- Les publications historiques et nouvelles éligibles peuvent apparaître sur le mur professionnel.
- La curation du mur ne donne pas aux entreprises le contrôle du fil général.
- Le workflow principal reste utilisable sans IA.
- Les parties prenantes ont observé des progrès concrets à la fin de chaque sprint et ont eu la possibilité de corriger la direction avant la construction de la couche suivante.

Cette feuille de route doit être considérée comme le plan de livraison initial. Tout changement affectant les permissions, la résolution d'identité, la confidentialité, la distinction entre `Location` et `BusinessPage`, ou la séparation entre la visibilité sur le mur et le statut de publication doit être enregistré comme une décision produit explicite et reflété dans le backlog et la documentation du projet.
