# Périmètre de la PR produit Sommelle

> Document de préparation pour la branche `roadmap/priorites-p0-p1-p2-p3`. Ce périmètre ne vaut ni validation clinique, ni publication effective sur les stores.

## Intention

Consolider la sécurité, la transparence et la confiance dans Sommelle, tout en supprimant explicitement les mécaniques de gamification. L’application reste gratuite, sans publicité, sans compte, hors ligne et sans collecte automatique des données de sommeil.

## Périmètre demandé

### P0 — Cohérence du protocole et des messages

- Faire relire le protocole, ses paramètres, les précautions et les parcours d’orientation par des professionnels du sommeil/TCC-I ; consigner les décisions et les points non validés.
- Vérifier les messages de sécurité et d’orientation, notamment ceux liés à la somnolence, à la conduite, aux situations déclarées et au recours à un professionnel.
- Garder distincts les résultats calculés à partir de l’agenda et toute mesure clinique validée. Ne pas présenter le bilan avant/après ou la question sur la gêne diurne comme une preuve d’efficacité.
- Harmoniser la durée : **une semaine d’observation, puis six semaines de programme (sept semaines au total)**. Éviter les formulations « programme de six semaines » quand elles désignent la durée totale.

### P1 — Accès et distribution

- Clarifier dans les pages d’installation les voies effectivement disponibles, leur statut, les étapes de test restantes et les précautions de l’installation APK.
- Aligner les métadonnées Google Play/F-Droid, captures et notes de version sur la version réellement distribuée.
- Traiter toute mise en production ou soumission à un store comme une étape opérationnelle distincte, nécessitant l’accès et les validations du propriétaire du compte.

### P2 — Retours et évaluation

- Proposer un canal de retour volontaire et discret, clairement séparé de l’agenda de sommeil.
- Expliquer le but du retour, les informations demandées, leur usage et la possibilité de ne pas participer.
- Ne pas ajouter de télémétrie, analytics, synchronisation ou transmission automatique de données de sommeil.
- Séparer les retours sur l’ergonomie, la compréhension du programme, la confidentialité et les effets ressentis.
- Préparer un protocole de test de faisabilité avec utilisateurs et professionnels ; toute évaluation clinique de l’efficacité devra être conçue avec des partenaires compétents.

### P3 — Pérennité et financement

- Maintenir l’accès gratuit aux fonctions essentielles, sans publicité, vente de données ni abonnement grand public dans cette PR.
- Documenter comme pistes de financement à évaluer : dons facultatifs, subventions, recherche et pilotes institutionnels.
- Exiger pour tout partenariat une gouvernance explicite : aucun accès du financeur aux données individuelles et aucune fonction essentielle réservée aux abonnés.
- Décrire les coûts récurrents (maintenance, sécurité, traduction, relecture professionnelle, publication et support) sans laisser entendre qu’un financement est déjà obtenu.

## Suppression de la gamification — exigence absolue

Sommelle ne doit pas comporter de séries à maintenir, badges, points, récompenses, classements, défis, objectifs de saisie, encouragements fondés sur la régularité, ni messages faisant ressentir qu’une nuit oubliée constitue un échec.

- Les informations de parcours nécessaires (observation, semaine du programme, maintien) peuvent rester, mais sous forme de repères neutres et textuels : elles n’accordent aucune récompense et ne sanctionnent aucune absence.
- Remplacer le badge visuel de semaine sur l’accueil par une indication de contexte sobre, ou le supprimer si elle n’est pas utile à la compréhension.
- Le suivi des nuits reste un outil de saisie et de consultation : ne pas afficher de série, de taux de complétion valorisé, de score quotidien ou de progression récompensée.
- Préserver les bilans explicatifs nécessaires au protocole ; ils ne sont pas des scores de performance.
- Mettre à jour l’application, les six ressources linguistiques, les guides, README, site, documentation professionnelle et captures qui mentionnent des badges ou une mécanique de récompense.

## Critères d’acceptation

- [ ] Toutes les formulations publiques distinguent correctement la semaine d’observation des six semaines de programme.
- [ ] Les limites cliniques, les paramètres de conception et les éléments en attente de relecture restent explicitement présentés.
- [ ] Les retours sont facultatifs ; aucune donnée de sommeil n’est envoyée automatiquement.
- [ ] Pas de publicité, d’abonnement grand public ni de vente de données ajoutés.
- [ ] Aucun badge, série, point, récompense, classement, défi ou objectif de saisie ne subsiste dans l’application ou les contenus.
- [ ] Les repères de semaine restants sont informatifs, accessibles et non culpabilisants.
- [ ] Les six langues, les tests concernés et les captures de documentation sont vérifiés.
- [ ] La politique de sauvegarde et de transfert est décrite de manière cohérente avec le comportement réel du manifeste et de l’application.

## Vérifications préalables à l’implémentation

- Inventorier les chaînes et écrans liés à la progression, aux semaines, à la complétion et aux sauvegardes. Une recherche de code peut ne pas faire remonter toutes les occurrences : compléter par une inspection des ressources, pages HTML, métadonnées store et captures.
- Confirmer les règles de sauvegarde actuelles sur versions Android prises en charge ; ne pas activer de sauvegarde cloud au titre de cette PR sans spécification et tests dédiés.
- Après modification de textes et d’écrans, exécuter les tests du dépôt et régénérer les captures via les workflows prévus ; faire relire les traductions sensibles par des personnes natives.
