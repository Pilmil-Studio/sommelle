# Portage iOS de Sommelle — Plan et avancement

## État initial posé

- Coque XcodeGen dans `iosApp/` (`project.yml`, `SommelleApp.swift`, `Info.plist`, `PrivacyInfo.xcprivacy`).
- Module Kotlin Multiplatform `:shared` (`shared/build.gradle.kts`) avec cibles `androidTarget`, `iosArm64`, `iosSimulatorArm64`, `iosX64` et Compose Multiplatform `1.7.3`.
- Implémentation iOS de `SommellePlatform` (`AVSpeechSynthesizer` pour la synthèse vocale des exercices de nuit, `UNUserNotificationCenter` pour les rappels quotidiens) et point d'entrée `MainViewController`.
- Socle métier migré en Kotlin Multiplatform (`jvm` + `iosArm64`, `iosSimulatorArm64`, `iosX64`) sur `kotlinx-datetime` et `kotlin.time.Duration` : `core:model`, `core:protocol` et `core:presentation` (`commonMain` / `commonTest`, couche de compatibilité `DateCompat` et `PlatformLocale` `expect`/`actual`).
- Stockage local `core:data` migré en Kotlin Multiplatform (`androidTarget` + `ios*`) avec Room KMP `2.7.2`, `androidx.sqlite:sqlite-bundled` `2.5.1` (`BundledSQLiteDriver` sur iOS, `SQLiteConnection` pour `MIGRATION_1_2`) et `kotlinx.datetime.Clock` dans `SommelleRepository`.
- Export PDF abstrait via `SleepReportPdfExporter` et `SleepReportLabels` dans `:shared/commonMain`, implémenté sur iOS avec `UIGraphicsPDFRenderer` (`IosSleepReportPdfExporter`) et relié à `PdfReport` côté Android (`AndroidSleepReportPdfExporter`).

## Étapes suivantes de migration

1. **Socle métier (`core:model`, `core:protocol`, `core:presentation`)** *(fait)* :
   - `java.time` remplacé par `kotlinx.datetime` et `kotlin.time.Duration` ; modules passés en `kotlin-multiplatform` (`jvm` + `ios*`) avec appelants Android mis à jour.
2. **Stockage local (`core:data`)** *(fait)* :
   - Room monté vers `2.7.2` (Kotlin `2.1.10`, KSP `2.1.10-1.0.31`) avec `androidx.sqlite:sqlite-bundled:2.5.1` ; entités, DAO, base et `SommelleRepository` déplacés dans `commonMain`, constructeurs plateforme dans `androidMain` / `iosMain`.
3. **Export PDF (`feature:export`)** *(fait)* :
   - Interface `SleepReportPdfExporter` et `SleepReportLabels` dans `:shared/commonMain`, rendu iOS A4 multi-pages via `UIGraphicsPDFRenderer` (`IosSleepReportPdfExporter`), adaptateur Android (`AndroidSleepReportPdfExporter`) dans `feature:export`.
4. **Écrans Compose (`feature:*` -> `:shared/commonMain`)** *(fait — validation appareil physique requise)* :
   - Écrans Compose Multiplatform sans dépendance `android.*` créés dans `shared/src/commonMain/kotlin/fr/sommelle/shared/ui/` (accueil avec cadran `Canvas`, questionnaire, agenda, heure de lever, bilan avec proposition manuelle et facteurs `k/n`, exercices + restructuration cognitive, boîte à outils nuit sans heure, export PDF multi-semaines non diagnostique avec avertissement CSV, réglages avec retour volontaire) et reliés à `MainViewController`.
   - `SleepReportLabels` étendu aux 6 langues avec bandeau d'auto-observation non diagnostique et facteurs observés dans `IosSleepReportPdfExporter`.
5. **CI macOS** *(configurée)* :
   - Job macOS (`XcodeGen` + `xcodebuild`) actif sur `push` et `pull_request` dans `.github/workflows/ios.yml` (`concurrency` + `timeout-minutes: 45`).
6. **Reste à vérifier hors CI** :
   - Persistance disque native iOS des fiches de restructuration cognitive (`NSUserDefaults` / table Room dédiée), partage réel du PDF/CSV via `UIActivityViewController`, VoiceOver, Dynamic Type 200 % et parcours complet sur iPhone physique avant toute annonce publique.
