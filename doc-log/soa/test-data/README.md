# Jeu de test TounsiGuide (Sprint 3)

Efface **toutes** les données des 4 bases (`tounsiguide_identity`, `tounsiguide_community`, `tounsiguide_location`,
`tounsiguide_business`) et charge un jeu de test cohérent : comptes par rôle, 30 lieux, 71 publications,
87 commentaires, 63 associations avec scores et historiques, 5 pages officielles, signalements, 8 modules.
Les tables (le schéma) sont gardées : seules les lignes sont remplacées.

Validé le 2026-11-16 sur des **copies jetables** des 4 bases (jamais sur les vraies) : le script s'exécute sans erreur,
les 5 services démarrent dessus, et 47 vérifications par l'API passent (connexion de chaque compte, fil paginé, file de
révision, mur d'une page, publication masquée, signalements, modules…).

## Étapes (dans cet ordre)

1. **Arrêter les 5 services** dans IntelliJ (gateway, business, location, community, identity). `ng serve` peut rester.
2. **Sauvegarder** : double-cliquer `00_backup.bat`. Il crée `backup_AAAAMMJJ_HHMM\` avec un fichier par base.
3. **Effacer + charger** : dans un terminal ouvert dans ce dossier, lancer (fonctionne dans PowerShell **et** cmd) :

   ```
   & "C:\wamp64\bin\mysql\mysql8.4.7\bin\mysql.exe" -uroot --default-character-set=utf8mb4 -e "source 01_wipe_and_seed.sql"
   ```

   (Dans cmd, sans le `&` du début.) Ne pas utiliser `<` dans PowerShell : il n'y existe pas, et un `Get-Content | mysql`
   y abîmerait les accents.

4. **Redémarrer** dans cet ordre : identity → community → location → business → gateway (attendre « Started… »).
5. Dans le navigateur : **Ctrl+F5**, puis se connecter avec un compte ci-dessous. Les anciennes sessions ne marchent
   plus (normal : les comptes ont changé).

Revenir en arrière : `mysql -uroot < backup_…\tounsiguide_<base>.sql` pour chaque base.

Les photos et vidéos déjà sur le disque (`~/tounsiguide-media`) ne sont plus référencées : le jeu de test n'a pas
de média.

## Comptes

Mot de passe de **tous** les comptes : `Test1234!`

| E-mail | Nom | Rôle | À tester |
|---|---|---|---|
| admin@tounsiguide.test | Admin TounsiGuide | Admin | Administration : file de révision (2 contestés, propositions), « Pages pro » (2 demandes en attente), « Signalements », « Modules » (1 proposé), « Comptes » |
| moderatrice@tounsiguide.test | Salma Ayari | Admin | Deuxième admin (c'est elle qui a restreint les contenus) |
| mehdi@tounsiguide.test | Mehdi Ben Salah | Représentant | Propriétaire de **Café des Délices** : modifier les infos, mur, publication masquée, historique ; **éditeur** de « Restaurant Le Golfe » |
| ines@tounsiguide.test | Ines Trabelsi | Représentante | Propriétaire de **Dar El Jeld** et de **Restaurant Le Golfe** |
| fares@tounsiguide.test | Fares Mejri | Représentant | Propriétaire de **Hôtel Dar Dhiafa** (Djerba) |
| rim@tounsiguide.test | Rim Sassi | Représentante | Propriétaire de **Café M'rabet** |
| karim@tounsiguide.test | Karim Jaziri | Membre | Demande de page **en attente** (Café Saf Saf) |
| anis@tounsiguide.test | Anis Belhaj | Membre | Demande de page **en attente** (Restaurant El Ali) |
| nour@tounsiguide.test | Nour Gharbi | Membre | Demande de page **refusée** avec motif (Dar Chraïet) |
| sarra@tounsiguide.test | Sarra Ben Ali | Membre | Autrice active : confirmer / rejeter une suggestion, publication contestée |
| youssef@tounsiguide.test | Youssef Mansour | Membre | Suggère des lieux ; a proposé des modules (1 approuvé, 1 en attente) |
| amira@tounsiguide.test | Amira Hamdi | Membre | Conteste des lieux |
| hatem@tounsiguide.test | Hatem Bouzid | Membre | A fait des signalements |
| walid@tounsiguide.test | Walid Kefi | Membre | Auteur d'une publication **restreinte** (voit l'avertissement) et d'un commentaire restreint |
| lina@tounsiguide.test | Lina Chaabane | Membre | Compte neuf, aucune activité |

24 autres membres aux noms tunisiens (ex. aymen@, meriem@, skander@, rania@ … `@tounsiguide.test`, même mot de passe)
animent le fil. Rania est aussi éditrice du Café des Délices.

## Où voir chaque situation

Numéros = id des publications (`/posts/<id>`).

| Id | Publication | Situation |
|---|---|---|
| 101 | Thé aux pignons (Café des Délices) | Lieu de l'auteur, confirmé (100), plus ancien que la page : sur le mur du café |
| 102 / 103 | Brik… / Nouvelle carte de jus | Confirmées, sur le mur du café (103 plus récente que la page) |
| 104 | Publicité déguisée | **Masquée sur le mur** du café (motif « Publicité ») mais **dans le fil** ; signalée (Spam) |
| 105 | Musique trop forte | Masquée puis **réaffichée** : 2 lignes dans l'historique du mur |
| 106 | Couscous au poisson | **Contestée** par 2 membres, score **63** → file de révision |
| 107 | Bambalouni au Café des Nattes | Contestée par 1 membre : statut contesté, score 77 |
| 108 | Café calme près du Lac | Pas de lieu ; **suggestion en attente** (60) — se connecter en Sarra pour confirmer/rejeter |
| 109 | Lablabi du matin | Suggestion **confirmée par l'autrice** (87) ; longue discussion |
| 110 | Journée plage | Suggestion **rejetée** par l'auteur |
| 111 | Visite du musée | Suggestion + **question de l'auteur** (reste proposée) |
| 112 | Port El Kantaoui en novembre | **Mention** détectée dans le texte (50) |
| 113 | Ftour dans la Médina | **Deux suggestions concurrentes** (60 et 43) |
| 114 | Coucher de soleil sur le Chott | Contestée puis **validée par un admin** |
| 115 | Le colisée | Lieu **fixé (forcé)** par un admin |
| 116 | Soirée dans un riad | Lieu de l'auteur **retiré par un admin** |
| 117 / 118 | Idées de sorties… / Plat préféré | **Sans lieu** (« Lieu non résolu ») |
| 119 | Horaires du Bardo | Publication **modifiée** |
| 120 | Publication supprimée | **Supprimée** (visible seulement par les admins) |
| 121 | Accusations sans preuve | **Restreinte** après 3 signalements : absente du fil et des murs, Walid voit l'avertissement |
| 122 | Avis critique sur l'hôtel | Restreinte puis **rétablie** (historique de modération), sur le mur du Dar Dhiafa |
| 123 | Faux concours | **3 signalements ouverts** (en tête de « Signalements ») |
| 124 | Kafteji Sfax vs Tunis | Signalement **rejeté** : reste visible |
| 125 | Marché de Sousse | Un commentaire **restreint**, un autre **signalé** (en attente) |
| 126 / 127 | Dîner / Réserver à Dar El Jeld | Mur de la page Dar El Jeld |
| 128 | Séjour au Dar Dhiafa | Mur de la page Dar Dhiafa |
| 129 | Thé au Café M'rabet | Mur de la page Café M'rabet |
| 130 | Poisson grillé au Golfe | Mur de la page Le Golfe |
| 131 | Café Saf Saf | Lieu avec une demande de page **en attente** (pas encore de mur) |
| 132+ | Publications variées | Fil vivant sur 6 semaines, avec ou sans lieu et module |

**Pages officielles** (« Pages pro ») : Café des Délices, Dar El Jeld, Restaurant Le Golfe, Hôtel Dar Dhiafa,
Café M'rabet. Les lieux sans page (ex. Le Corail à Sfax) n'ont pas de lien « Voir la page officielle ».

**Modules** : approuvés = Cafés pour travailler, Street food, Plages, Patrimoine, Sorties en famille ;
proposé = Randonnée ; refusé (avec motif) = Bons plans shopping ; archivé = Ramadan 2026.

## Régénérer le script

`generate_seed.py` produit `01_wipe_and_seed.sql` (scores et historiques calculés avec les mêmes règles que le service
des lieux). `python generate_seed.py --prefix test_` génère le même script pour des bases `test_identity`,
`test_community`… (utile pour essayer sur des copies).
