# AGENTS.md — Sommelle

Agenda du sommeil et fenêtre de sommeil ajustée chaque semaine sur six semaines, d'inspiration TCC-I. Android (socle KMP/iOS en cours), 6 langues (fr, en, es, de, pl, uk). Pas un dispositif médical. Lire aussi `CONTRIBUTING.md`.

## Structure

```
core/protocol       règles cliniques en Kotlin pur (ProtocolConfig) ; commonTest
core/model, core/presentation, core/data (Room, schémas dans core/data/schemas/), core/designsystem
feature/*           onboarding, home, diary, week, night, reminders, settings, export, cognitive ; tests src/test
screenshots/        Paparazzi (ScreensTest.kt, données de Samples.kt)
docs/               site ; protocole.html = dossier scientifique
fastlane/metadata   textes des stores (lus par les magasins)
```

## Vérification

```sh
./gradlew :feature:week:testDebugUnitTest      # ciblé (adapter le module)
./gradlew test                                   # comme la CI
./gradlew :app:lintDebug
```

Publication : étiquette `vX.Y.Z`, uniquement sur demande.

## Pièges

- Toute valeur de `ProtocolConfig` modifiée : incrémenter sa version et reporter le changement dans `docs/protocole.html`, avec la source clinique.
- Changement de schéma Room : version, migration testée, schéma exporté ; ne jamais éditer les JSON de `core/data/schemas/` à la main.
- Captures régénérées par `:screenshots:recordPaparazziDebug`, pas à la main.
- Nouvelle chaîne : la traduire dans les 6 langues ou la signaler dans le `TODO.md`.

## Règles du dépôt

- Hors ligne par principe : aucune permission réseau, aucun traceur, aucun compte, aucune bibliothèque qui en ajoute.
- Données de test fabriquées uniquement, jamais de données réelles d'utilisateur, ni dans les tests ni dans les captures.
- `pilmil-core/` est un sous-module (`git submodule update --init --recursive` avant tout Gradle). Ne pas le modifier depuis ce dépôt : changer `Pilmil-Studio/pilmil-core`, puis faire avancer le sous-module dans un commit dédié (`Sous-module pilmil-core : …`).
- Pas de build complet en local (la machine de dev chauffe) : lancer la tâche de test ciblée ci-dessus, sinon s'en remettre à la CI.
- Ce dépôt est développé avec l'aide d'agents, et c'est assumé ; l'auteur des commits reste le mainteneur : pas de ligne `Co-Authored-By` ni de signature d'outil dans les commits, le code ou les PR.
- Messages de commit en français : `Domaine : ce qui change`.
- Markdown : un paragraphe par ligne.

## Travail à plusieurs agents

- Une tâche = une branche = un worktree frère (`git worktree add ../<dépôt>-<tâche> -b <type>/<tâche>`). Jamais deux agents dans le même dossier ; personne n'écrit directement sur `main`.
- Si `../.orchestration/<dépôt>/TODO.md` existe (fichier hors git, partagé entre worktrees ; `<dépôt>` = nom du checkout principal), le lire avant de commencer, y réserver sa tâche et son périmètre de fichiers, et ne toucher qu'à ce périmètre.
- Une tâche se termine par la commande de vérification (résultat noté dans `TODO.md`) et un commit sur sa branche ; la fusion dans `main` se fait après relecture.
