# Feuille de route : Sommelle

> Dernière mise à jour : décembre 2026. Cette feuille de route distingue les travaux de confiance/sécurité des évolutions produit. Elle ne constitue pas une validation médicale du protocole. Architecture : [documentation/architecture.md](documentation/architecture.md).

## Principes de produit

- Garder le parcours grand public gratuit, sans publicité, sans compte et sans collecte de données de sommeil.
- Ne pas présenter Sommelle comme un dispositif médical ni promettre un résultat clinique. L’efficacité propre de l’application n’a pas été évaluée dans une étude clinique.
- Faire passer la sécurité, la clarté et la facilité de saisie avant l’ajout de fonctionnalités.
- Toute mesure d’expérience ou de recherche doit être volontaire, expliquée et conçue sans télémétrie cachée ni transfert automatique de l’agenda.

## 1. Priorité : sécurité clinique et cohérence

- [ ] Faire relire le protocole et les contenus psycho-éducatifs par un médecin du sommeil et, si possible, un professionnel formé à la TCC-I.
- [ ] Recueillir et documenter les avis sur les règles de restriction du temps au lit : seuils d’ajustement, bornes minimale et maximale, calcul de l’efficacité hebdomadaire, arrondi de la fenêtre initiale et adaptation selon l’âge.
- [ ] Relire le questionnaire d’entrée, les parcours sans restriction, les précautions, les règles d’orientation et les messages de somnolence/urgence.
- [ ] Vérifier que les précautions couvrent les profils et situations identifiés dans le dossier scientifique, et que les utilisateurs comprennent quand demander un avis médical.
- [ ] Maintenir la séparation entre contenu inspiré de recommandations et efficacité démontrée de Sommelle ; ne pas transformer les bilans internes en scores ou résultats cliniques validés.
- [ ] Harmoniser les durées et les promesses dans le README, la description GitHub, le site, les fiches stores et l’application : distinguer clairement les six semaines de programme de la semaine d’observation (sept semaines au total).
- [ ] Mettre à jour le dossier scientifique, les sources et l’historique des paramètres après chaque changement de protocole.

## 2. Priorité : publication et parcours d’installation

- [ ] Terminer les exigences du test Google Play et passer en production lorsque les critères de publication sont satisfaits.
- [ ] Soumettre Sommelle à F-Droid et documenter les canaux officiels de téléchargement, la signature et la vérification des versions.
- [ ] Réduire les frictions de la page d’installation : étapes Play et APK compréhensibles, avertissements Android expliqués, liens et QR vérifiés.
- [ ] Maintenir les notes de version, captures et fiches de magasin alignées sur la version réellement publiée.

## 3. Priorité : confidentialité, sauvegarde et sécurité des données

- [ ] Décider et documenter une politique unique pour la sauvegarde et le transfert Android. Réconcilier la configuration actuelle, les règles d’exclusion cloud et les propositions de sauvegarde facultative.
- [ ] Avant toute modification de sauvegarde : tester les versions Android prises en charge, le transfert direct, la restauration, le chiffrement annoncé et les cas sans verrouillage d’écran. Ne pas activer une option cloud tant que son comportement et ses limites ne sont pas vérifiés.
- [ ] Aligner manifeste, réglages, README, architecture, politique de confidentialité et site sur la politique effectivement livrée.
- [ ] Évaluer le chiffrement au repos de la base Room locale (dont SQLCipher), avec analyse des compromis de récupération, migration et perte de clé avant de décider.
- [ ] Rendre explicite, au moment du partage, que l’export CSV n’est pas chiffré ; expliquer ce que contient le fichier `.pilmil` et comment protéger sa phrase secrète.
- [ ] Vérifier à chaque version les permissions, dépendances et composants tiers afin de préserver l’absence de réseau, de traceurs et de SDK publicitaires.

## 4. Priorité : expérience, accessibilité et langues

- [ ] Tester sur appareils Android réels les parcours principaux : questionnaire, première saisie, bilan hebdomadaire, écran de nuit, export et effacement des données.
- [ ] Vérifier TalkBack, contrastes, cibles tactiles, rotation, petites résolutions et texte système agrandi (jusqu’à 200 %), notamment pour les questions de sécurité.
- [ ] Vérifier les trois modes de thème (clair, sombre, automatique/personnalisable) et la lisibilité nocturne sur différents écrans.
- [ ] Faire relire par des personnes natives les six langues (`fr`, `en`, `es`, `de`, `pl`, `uk`), en priorité les messages de sécurité, d’orientation et les contenus psycho-éducatifs.
- [ ] Maintenir les captures Paparazzi et les fiches stores à jour dans les six langues.
- [ ] Continuer à réduire la friction de l’agenda sans ajouter de pression : tolérance aux oublis, estimations simples, absence de score quotidien et absence de séries à maintenir.

## 5. Retours utilisateurs et évaluation

- [ ] Faire connaître le [canal de retour volontaire](documentation/retours.md), distinct de l’agenda et sans transmission automatique de données de santé.
- [ ] Séparer les retours sur l’ergonomie, la compréhension du programme, la confidentialité et les effets ressentis ; informer clairement les participants de l’usage de leurs réponses.
- [ ] Organiser un test de faisabilité avec des utilisateurs et des professionnels : facilité de saisie, compréhension des horaires, points d’abandon, acceptabilité des consignes et retours de sécurité.
- [ ] Avec des partenaires de recherche, définir les étapes d’une évaluation de l’application ; publier les résultats et les limites sans prétendre à une efficacité avant d’avoir les preuves correspondantes.
- [ ] Ne pas ajouter d’analytics ou de télémétrie de sommeil pour mesurer l’adoption. Si un besoin de mesure apparaît, privilégier une étude consentie, minimale et indépendante des données cliniques stockées localement.

## 6. Qualité technique et maintenance

- [ ] Exécuter `test` et `:app:lintDebug` en CI ; compléter et stabiliser les contrôles `detekt` et, si utile, `ktlint`.
- [ ] Maintenir les tests du moteur de protocole, de l’évaluation de sécurité, des migrations de base et des exports ; ajouter des tests de non-régression aux règles cliniques relues.
- [ ] Surveiller les dépendances et traiter les mises à jour de sécurité sans prendre automatiquement les mises à niveau majeures sans validation de compilation et de tests.
- [ ] Maintenir la génération des captures et la reproductibilité des builds de publication.
- [ ] Vérifier les migrations de données et la restauration sur les versions prises en charge avant chaque publication.

## 7. Pérennité du projet et financement

- [ ] Préserver l’accès gratuit, sans publicité et sans vente de données comme principe produit.
- [ ] Évaluer des sources de financement compatibles : dons facultatifs, subventions, recherche et pilotes institutionnels.
- [ ] Étudier tout partenariat payant avec une gouvernance claire, sans accès du financeur aux données individuelles et sans fonctions essentielles réservées aux abonnés.
- [ ] Documenter les coûts récurrents (maintenance Android, traductions, relectures cliniques, publication et support) pour adapter le rythme de développement aux ressources disponibles.

## 8. Feuille de route iOS

- **État actuel** : `core:model`, `core:protocol`, `core:presentation` et `core:data` (Room KMP) sont en Kotlin Multiplatform, avec une coque `iosApp/`, le module `:shared` et l’export PDF iOS. Le portage des écrans et la validation sur appareil restent à faire.
- **Étapes** :
  1. Terminer et stabiliser le parcours Android prioritaire avant d’élargir le périmètre plateforme.
  2. Déplacer progressivement les écrans sans dépendance `android.*` vers `:shared/commonMain` et les relier à `MainViewController`.
  3. Vérifier le stockage local, les rappels, l’export PDF et l’accessibilité avec les conventions iOS.
  4. Ajouter la compilation simulateur en CI macOS (XcodeGen + `xcodebuild`).
  5. Tester le parcours complet sur appareils iOS avant d’annoncer une disponibilité publique.

## 9. Évolutions à ne pas prioriser sans preuve de besoin

- Aucune gamification dans le programme : badges, séries, récompenses, classements, points et scores de performance sont exclus. Les repères de semaine, les étapes d’un exercice et les données de l’agenda restent descriptifs.
- Garder l’écran de nuit sans affichage de l’heure.
- Pas de compte obligatoire, de synchronisation automatique ou de partage de données par défaut.
- Pas de promesse de diagnostic, de traitement ou de résultat garanti.
- Pas d’abonnement grand public ni de fonctions de santé essentielles payantes sans réévaluation explicite de la mission et de l’impact sur la confiance.
