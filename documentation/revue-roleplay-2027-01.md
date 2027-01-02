# Revue en roleplay et allègement — Sommelle (janvier 2027)

Revue statique menée sur l’arbre `42c5059` (`origin/main`), hors des fichiers réservés par d’autres branches ouvertes (`NightFrieze.kt`, `EveningNotepad.kt`, `docs/guides/`).

## Personas joués

1. **Adulte fatigué à la première ouverture** : cherche à comprendre ce que va lui demander le programme (7 semaines = 1 semaine d’observation + 6 semaines d’ajustement) sans lire de jargon clinique ni créer de compte.
2. **Personne réveillée à 3 h du matin, puis au réveil à un pouce** : ouvre l’écran de nuit sans vouloir voir l’heure ni être éblouie, puis remplit son agenda du matin en quelques gestes sans clavier.
3. **Lecteur en `fontScale = 2f` et TalkBack** : parcourt l’accueil, l’agenda, le bilan hebdomadaire et les exercices cognitifs sans troncature ni annonce ambiguë.

## Constats sourcés et tableau d’élagage

| Zone / fichier | Constat | Risque / effet | Statut |
| --- | --- | --- | --- |
| Charte UI (`core/designsystem/.../Components.kt`) | Aucun `Card` ni `ElevatedCard` pour les listes/formulaires, élévations à `0.dp`, boutons à `RoundedCornerShape(4.dp)`, sections plates séparées par `HorizontalDivider(1.dp)` | Conforme à la charte Carnet de terrain × Objet-Outil | Vérifié statiquement (OK) |
| `feature/home/.../HomeScreen.kt:165-178` et `HomeViewModel.kt:94-95` | `pendingSleepinessCheck` et `hasPendingWindowProposal` dérivent de deux états mutuellement exclusifs de `rawStep` : **au plus 2 blocs** précèdent `ProgramCard` (un seul des deux états exclusifs + `DaytimeImpactCard`), tandis que `ReminderPromptCard` s’affiche après `DiarySection` | Empilement modéré mais à tester séparément sur petit écran ou `fontScale = 2f` | Proposé pour validation produit (prioriser le bandeau de sécurité devant l’impact et tester les deux scénarios séparément) |
| `feature/home/.../HomeScreen.kt:219-245` | `ProgramCard` présente clairement la fenêtre de sommeil (`WindowCard`) ou l’étape courante (`Baseline`, `NeedsWakeTime`) | Point d’ancrage principal lisible | Invariant à conserver |
| `feature/night/.../NightScreen.kt` | Écran sombre sans horloge lumineuse, consignes courtes, repère sonore à 20 min activable à la demande | Limite l’éblouissement et la pression du temps la nuit | Invariant à conserver |
| `feature/cognitive/.../CognitiveScreens.kt:131-379` | 5 exercices cognitifs + carnet du soir (`WorryNotepadCard`) + liste d’habitudes (`SleepHabitsCard`) | Densité élevée au fil des semaines | Proposé pour validation produit (replier par défaut les exercices déjà faits) |
| `feature/export/.../PdfReport.kt` et `values-fr/strings.xml:27` | Mention claire « outil d’accompagnement fondé sur la TCC-I, pas un dispositif médical » | Transparence indispensable pour le médecin et la personne | Invariant à conserver |
| `app/src/main/kotlin/fr/sommelle/feedback/ReviewPrompt.kt` (`42c5059`) | Règle pure hors ligne déjà présente sur `main` (5 jours distincts + jalon, Play Store uniquement) | Doit rester inactive en l’absence de SDK réseau et ne jamais apparaître sur `NightScreen` | Vérifié (conforme) |
| `feature/onboarding/.../strings.xml:90` et `feature/week/.../strings.xml:48` | Terme « restriction » utilisé dans l’avertissement de sécurité | Cohérent médicalement mais à accompagner d’une formule concrète (« temps passé au lit ») | Documenté dans `documentation/vocabulaire.md` |
| `core/protocol/.../ProtocolConfig` | Règles cliniques versionnées (seuils, élargissement +15 min/semaine, orientation médecin) | Toute modification exige mise à jour de version et source dans `docs/protocole.html` | Invariant intouchable |

## Points hors périmètre (PR ouvertes)

- `NightFrieze.kt` (`refonte/tahiti-frise-nuit`, PR #57).
- `EveningNotepad.kt` (`fix/purge-bloc-notes-effacement`, PR #61).
- `docs/guides/` (`docs/guides-bilingues`, PR #63).

## Ce qui reste à vérifier

- Contrôle visuel sur appareil réel / Paparazzi en mode nuit froid, `fontScale = 2f` à 320 dp et TalkBack (en testant séparément les deux scénarios exclusifs de `HomeViewModel.kt:94-95` : `pendingSleepinessCheck` et `hasPendingWindowProposal`).
- Relecture du protocole et des messages d’orientation par un médecin du sommeil.
