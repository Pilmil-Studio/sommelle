# Analyse comparative — Sommelle face aux applications TCC-I de référence

> Dernière mise à jour : décembre 2026. Ce document présente une comparaison factuelle des fonctionnalités, du modèle de confidentialité et des limites de validation clinique entre Sommelle et quatre applications TCC-I connues. Sommelle est un outil d'auto-accompagnement et d'éducation libre, pas un dispositif médical, et n'a pas fait l'objet d'une étude clinique.

## Tableau comparatif

| Critère | Sommelle | CBT-i Coach | Sleepio | Stellar Sleep | Sleep Reset |
|---|---|---|---|---|---|
| Modèle économique | Gratuit, libre (MPL-2.0), sans publicité | Gratuit (secteur public VA/Stanford) | Accès généralement remboursé, employeur ou mutuelle selon pays | Abonnement payant | Abonnement payant |
| Compte obligatoire | Non (aucun compte) | Non | Oui | Oui | Oui |
| Fonctionnement hors ligne | 100 % hors ligne, zéro permission réseau | Principalement local | En ligne | En ligne | En ligne |
| Agenda du sommeil | Consensus Sleep Diary Core, sans clavier, frise nocturne | Oui | Oui | Oui | Oui |
| Restriction & ajustement de fenêtre | Hebdomadaire (+15 / maintien / -15 min, plancher 6 h), 7 nuits justificatives, validation manuelle obligatoire | Oui (guide patient/soignant) | Oui (automatisé) | Oui | Oui |
| Facteurs locaux explicables | Oui, à partir de 14 nuits (`k/n`, lissage contre le biais de récence), 100 % local | Limité | Analyse propriétaire | Analyse propriétaire | Suivi par coach |
| Restructuration cognitive guidée | Oui (outil structuré local en 4 étapes + 5 modules audio hors ligne) | Oui | Oui (« Mind ») | Oui | Oui |
| Écran / aide nocturne sans heure | Oui (noir chaud, 4 outils hors ligne : contrôle du stimulus, respiration, relaxation musculaire, brouillage cognitif, carillon doux sans décompte) | Outils de relaxation / minuteur | Audio / techniques guidées | Contenus guidés | Contenus guidés |
| Export pour professionnel | PDF multi-semaines (jusqu'à 56 nuits, facteurs `k/n`, mention auto-observation non diagnostique) + CSV avec avertissement non chiffré | Export e-mail / rapport | Rapports clinicien | Résumés | Suivi coach |
| Sauvegarde & portabilité | Zéro cloud Google (`allowBackup="false"`), transfert direct Android 12+ optionnel, coffre chiffré `.pilmil` (AES-256-GCM) | Locale / export système | Cloud propriétaire | Cloud propriétaire | Cloud propriétaire |
| Gamification (badges, séries, points) | Strictement exclue (test automatisé anti-gamification) | Minimale | Points / parcours guidé | Parcours incitatif | Suivi de progression |
| Langues | 6 langues (`fr`, `en`, `es`, `de`, `pl`, `uk`) | Principalement anglais | Principalement anglais | Principalement anglais | Principalement anglais |
| Plateformes | Android (disponible) ; socle Compose Multiplatform `:shared` + CI macOS iOS (validation appareil physique requise) | Android et iOS | Web, iOS, Android | iOS, Android | iOS, Android |
| Validation clinique | Aucune étude clinique de l'application elle-même ; règles inspirées de recommandations publiées | Études de faisabilité et usage clinique accompagné (VA) | Essais cliniques publiés et autorisations réglementaires selon pays | Essais/évaluations publiés par l'éditeur | Évaluations internes / littérature TCC-I |

## Ce qui est à parité fonctionnelle (hors ligne)

Sommelle couvre désormais les principales composantes non pharmacologiques de la TCC-I hors ligne : questionnaire d'entrée avec précautions et orientations prudentes, agenda du sommeil sans clavier, semaine d'observation suivie de six semaines de programme (sept semaines au total), assistant explicable d'ajustement de fenêtre avec les sept dernières nuits et validation manuelle obligatoire, détection locale de facteurs corrélés (`k/n`, à partir de 14 nuits), outil structuré de restructuration cognitive guidée, boîte à outils nocturne sans heure affichée (contrôle du stimulus, respiration rythmée, relaxation musculaire progressive, brouillage cognitif) et export PDF multi-semaines non diagnostique.

## Différences assumées

Sommelle exclut toute gamification (aucun badge, aucune série punitive, aucun score sur 100, aucun déblocage ludifié) afin de limiter le risque d'orthosomnie et de culpabilisation. L'application refuse également tout compte, toute télémétrie et toute permission réseau, et privilégie le chiffrement local explicite (`.pilmil`, phrase secrète séparée) ainsi qu'un canal de retour volontaire sans donnée de sommeil préremplie.

## Écarts majeurs qui restent ouverts

Sommelle ne revendique aucune équivalence médicale ni réglementaire avec les programmes évalués cliniquement ou remboursés comme Sleepio : la relecture par des médecins du sommeil et des professionnels formés à la TCC-I, puis une évaluation clinique consentie et indépendante, restent nécessaires. Le portage iOS compile en CI macOS mais exige des essais complets sur iPhone physique (persistance native des fiches de pensée, partage PDF/CSV natif, VoiceOver, Dynamic Type 200 %) avant toute diffusion publique sur l'App Store. La relecture des traductions par des locuteurs natifs (`es`, `de`, `pl`, `uk`, `en`, `fr`) et les vérifications sur téléphones Android réels restent également à réaliser.
