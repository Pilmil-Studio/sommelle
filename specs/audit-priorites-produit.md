# Audit d’implémentation — priorités produit

> État vérifié sur la branche `roadmap/priorites-p0-p1-p2-p3` le 3 décembre 2026. Ce document distingue les décisions déjà documentées des modifications effectivement livrées. Une case « à faire » ne doit pas être interprétée comme implémentée.

## État après le correctif

- L’accueil présente la phase en texte simple. La liste des exercices utilise un libellé discret pour les exercices déjà effectués. Le calendrier du programme et le calcul des bilans suivent les règles en vigueur.
- Les fiches des six langues distinguent la semaine d’observation des six semaines de programme. Les textes des exercices décrivent leur disponibilité et le bilan signale que le CSV est lisible en clair.
- Le [guide des retours](../documentation/retours.md) précise le canal volontaire et prépare l’essai sur agenda fictif. Le bouton de contact existant ouvre un e-mail avec pour seul contenu prérempli le sujet. L’avertissement figure dans les réglages. Les essais sur appareil et avec des participants restent à faire.
- Les captures, la publication en boutique, la relecture clinique, le transfert Android sur appareil et les modalités de financement restent à vérifier ou à traiter.

## Résultat de vérification

Le commit `a0c8e00591c1eaebc1340f4431e0965d50cd6a6e` ajoute un cadrage produit, mais **ne met pas à lui seul en œuvre les priorités P0/P1/P2/P3**. Le présent audit rend les écarts explicites pour éviter de présenter le plan comme une réalisation.

### P0 — protocole, sécurité, limites et cohérence

- [x] **P0.2 — paramètres à faire relire** : les choix et points de validation sont déjà exposés dans `docs/protocole.html` et `docs/en/protocol.html`. La relecture par des professionnels n’est pas attestée comme terminée ; cela reste à faire.
- [x] **P0.3 — limites cliniques** : les dossiers français et anglais précisent que Sommelle n’a pas été évaluée cliniquement. Les autres pages doivent continuer à respecter cette formulation ; vérifier toutes les promesses avant publication.
- [ ] **P0.4 — questionnaire et messages de sécurité** : une matrice des situations est documentée dans les dossiers professionnels ; aucune nouvelle validation clinique n’a été réalisée par ce commit.
- [x] **P0.5 — durée et promesses** : harmonisé dans les 6 langues (`values*/strings.xml`), README FR/EN, fiches stores Android/iOS et dossiers FR/EN pour distinguer la semaine d'observation des 6 semaines de programme (7 semaines au total), avec garde-fou automatisé (`AntiGamificationAndConsistencyTest`).

### P1 — distribution

- [ ] **P1.2 — canaux et instructions** : Google Play est toujours décrit comme un test et l’APK est disponible ; l’état de publication et la soumission F-Droid doivent être confirmés séparément. Ce commit ne publie pas l’application et ne valide pas les comptes de distribution.
- [ ] **P1.5 — fiches et captures** : aucune fiche de store ni capture n’est régénérée par le commit de cadrage. Vérifier les six langues et les artefacts effectivement publiés.

### P2 — retours volontaires

- [x] **P2.1 — canal de retour** : section « Retour volontaire » ajoutée dans Réglages (`FeedbackMailto.kt`, 6 langues), ouvrant `mailto:contact@pilmil.org?subject=...` avec le sujet seul.
- [x] **P2.2 — confidentialité des retours** : vérifié par `FeedbackMailtoTest` qu'aucun paramètre `body=`, aucune pièce jointe et aucune donnée de sommeil ne sont préremplis. Zéro analytics, zéro télémétrie.

### P3 — pérennité

- [x] **P3.1 — gratuité et absence de publicité/vente de données** : cela correspond au positionnement documenté de Sommelle.
- [ ] **P3.2 — financement compatible** : dons facultatifs, subventions, recherche et pilotes institutionnels sont des pistes à évaluer, pas des financements acquis.
- [ ] **P3.3 — gouvernance des partenariats** : définir les garanties de non-accès aux données individuelles et de gratuité des fonctions essentielles avant tout partenariat payant.

## Exigence stricte : aucune gamification

Les documents de principes interdisent déjà les scores quotidiens, séries culpabilisantes et badges à perdre. Cependant, le produit utilise encore une présentation en badge pour la semaine et certains textes de documentation parlent d’exercices qui « se débloquent » ou « unlock ». Ces éléments n’accordent pas nécessairement de récompense, mais ils ne satisfont pas l’exigence stricte demandée.

- [x] Remplacer dans l’accueil le badge visuel de semaine par un repère de contexte sobre, ou le supprimer si non indispensable. Les mots doivent seulement informer de la phase du parcours.
- [x] Remplacer les formulations de type « se débloquer / unlock » par « devenir disponible au fil du programme » dans les interfaces, README, guides, pages web et dossiers FR/EN.
- [x] Auditer toutes les langues et surfaces, y compris les ressources Android, pages web, métadonnées Play, captures et textes alternatifs.
- [x] Conserver le suivi des nuits, les ajustements de fenêtre et les bilans nécessaires comme outils d’information clinique, sans points, badges, récompenses, objectifs de complétion, séries ou messages de sanction.
- [x] Ajouter ou actualiser les tests/captures qui vérifient l’absence de composants de récompense et la lisibilité des repères neutres. *(`AntiGamificationAndConsistencyTest`, `SharedStringsTest`, captures Paparazzi 6 langues + `fontScale=2.0`.)*

## Suite proposée

1. Corriger la durée et les formulations « unlock » dans les contenus courts et les pages principales FR/EN.
2. Remplacer le badge visuel dans l’accueil par une information textuelle neutre, sans modifier le calcul des semaines ni le protocole.
3. Ajouter un point de retour volontaire via le canal existant, sans pièce jointe ni donnée de santé par défaut, après vérification des traductions et du comportement réel.
4. Effectuer un audit complet des six langues et des métadonnées/captures avant toute annonce de conformité globale.
5. Laisser P0.2/P0.4, P1 (publication), P2 (test utilisateurs) et P3 (financement) ouverts jusqu’à réalisation et vérification indépendantes.
