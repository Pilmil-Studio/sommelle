# Sommelle

[Français](README.md) · **English**

[![CI](https://github.com/Pilmil-Studio/sommelle/actions/workflows/ci.yml/badge.svg)](https://github.com/Pilmil-Studio/sommelle/actions/workflows/ci.yml)

Log your nights in a few taps each morning: Sommelle adjusts your bedtime and rise time every week based on how you actually sleep, over seven weeks (one observation week, then six weeks of program). The app (Android, KMP/iOS port in progress) is inspired by CBT-I (cognitive behavioral therapy for insomnia), the first-line treatment recommended by European and American guidelines. Free, available in 6 languages (`fr`, `en`, `es`, `de`, `pl`, `uk`), no account and no ads. No data leaves the phone.

Sommelle is a self-help and education tool. It is not a medical device and does not replace medical advice.

**[Sommelle website](https://sommelle.pilmil.org/en/)** · **Google Play** (soon) · **[Download APK](https://github.com/Pilmil-Studio/sommelle/releases/latest)** · [For health professionals](https://sommelle.pilmil.org/en/professionals.html) · [Scientific dossier](https://sommelle.pilmil.org/en/protocol.html) · [Privacy](https://sommelle.pilmil.org/en/privacy.html)

**Before the Google Play release:** [join the internal test](https://play.google.com/apps/internaltest/4701568611212235635) (only for people already on the tester list: [ask for access by e-mail](mailto:contact@pilmil.org?subject=Tester%20Sommelle)).

## What the app does

Over seven weeks (one observation week, then six weeks of program):

- **An entry questionnaire and clear seven-week roadmap (one observation week, then six weeks of program)** rule out sleep restriction when it is not advised (possible apnea, bipolar disorder, epilepsy, parasomnias, depression, fall risk or an evening sleeping pill, an unstable condition, pregnancy, safety-critical job), explain the three stages of the program upfront, and point to a doctor when needed.
- **A sleep diary** is filled in each morning in a few taps, without a keyboard, with reassuring guidance during the first week of sleep restriction.
- **A sleep window** (bedtime and rise time) is calculated after an observation week, then adjusted each week based on your nights, with evening landmarks (a quiet wind-down before bed, a cut-off time for caffeine).
- **A night screen**, almost black and clock-free, reminds you what to do when sleep does not come and offers an optional **20-minute gentle chime** (stimulus control rule without a visible countdown).
- **Five cognitive exercises and evening habit commitments** become available over the program: ideas about sleep, putting the day to rest (with an interactive evening notepad on the phone), paradoxical intention, decatastrophizing, relaxation, each playable **with your eyes closed** via a calm offline voice guide and gentle acoustic chime, alongside 5 checkable bedroom and evening habits.
- **A before/after review and relapse-prevention guide** compare the observation week with the latest nights and explain what to do if an occasional bad night comes back later.
- **A summary for the doctor**, to show on screen or share as a PDF and a spreadsheet, plus **CSV backup import** and an **encrypted `.pilmil` vault** (AES-256-GCM via `pilmil-core`) in settings.
- Optional **reminders** in the morning and evening, a **customizable night theme** (`NightThemeMode`: adjustable automatic hours, always light, always dark, or follow system), and a **discreet home screen widget** showing the evening sleep window.

## Preview

<table>
  <tr>
    <td align="center"><img src="docs/captures/en/accueil.png" width="220" alt="Home: sleep window, bedtime 12:30 am and rise time 6:45 am, Log my night button"><br>Home</td>
    <td align="center"><img src="docs/captures/en/agenda_heure.png" width="220" alt="Guided diary: bedtime in large type with two buttons, minus 15 and plus 15 minutes"><br>Guided diary</td>
    <td align="center"><img src="docs/captures/en/agenda_estimation.png" width="220" alt="Guided diary: large chips to estimate how long it took to fall asleep"><br>Estimates</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/captures/en/agenda_resume.png" width="220" alt="Diary summary: the whole night on one card, each line editable"><br>Diary summary</td>
    <td align="center"><img src="docs/captures/en/bilan.png" width="220" alt="Weekly review: summary sentence, new window and chart of time in bed and time asleep"><br>Weekly review</td>
    <td align="center"><img src="docs/captures/en/nuit.png" width="220" alt="Almost black night screen in warm tones, three instructions and a button"><br>I can't sleep</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/captures/en/resume_medecin.png" width="220" alt="Summary for the doctor: program, pathway, current window, with buttons to share as PDF and spreadsheet"><br>Summary for the doctor</td>
    <td align="center"><img src="docs/captures/en/exercices.png" width="220" alt="List of cognitive exercises with their status, done or to do"><br>Exercises</td>
    <td align="center"><img src="docs/captures/en/bilan_programme.png" width="220" alt="Program results: comparison between the observation week and the last seven nights"><br>Before/after review</td>
  </tr>
</table>

Screenshots are generated from the screen code on every change.

## Design commitments

- **No morning score out of 100**: a hard night is information used to adjust your weekly schedule, not a failure to grade.
- **No clock or countdown at night**: watching a clock while trying to sleep increases worry and makes falling asleep seem longer (Tang et al., 2007). The night screen hides the status bar clock and offers a gentle 20-minute chime with no numbers on screen.
- **No Internet permission or subscription**: the full seven-week journey (one observation week, then six weeks of program) works offline and for free.

## From the same studio (Pilmil Studio)

- **[Lunaison](https://github.com/Pilmil-Studio/lunaison)**: free, open-source offline menstrual cycle tracker with referenced medical guides and serverless partner sharing.
- **[Respire](https://github.com/Pilmil-Studio/respire)**: a short breathing pause before the apps you open on autopilot, especially helpful in the evening before bed.
- **[Sauve](https://github.com/Pilmil-Studio/sauve)**: anti-panic first aid guide, free, open source and offline, with hands-free voice and haptic guidance.
- **[Sillon](https://github.com/Pilmil-Studio/sillon)**: living vegetable garden planner and agronomic calendar based on the last frost date, free, open source and offline.
- **[Fredonne](https://github.com/Pilmil-Studio/fredonne)**: single-voice melody entry, offline acoustic playback and transposition, free, open source and offline.

## Why Sommelle is free

Cognitive behavioral therapy for insomnia (CBT-I) is the recommended first-line treatment, but it remains hard to access: few trained practitioners, long waits, and a cost often paid by the patient. Sommelle aims to help as many people as possible, because everyone deserves help to sleep better. The app is free, open source and collects no data. It does not replace a doctor, but it lets you get started.

## Principles

- **Based on guidelines.** Consensus Sleep Diary, sleep restriction and stimulus control following European (2023) and American (2021) guidelines. The rules, thresholds and sources are described in the [scientific dossier](https://sommelle.pilmil.org/en/protocol.html), with their limitations.
- **100% local.** No account, no server, no Internet permission, no trackers. Since the code is public, anyone can check.
- **For everyone.** Designed for someone who is half awake, including older people or those less comfortable with technology: big buttons, no jargon, no hidden gestures, Atkinson Hyperlegible font, warm night theme. The choices are explained in the [interface principles](documentation/design.md) (in French).
- **No guilt.** No daily score, no streak to keep up, no red.
- **Only what is needed in the app, the explanations on the website.** The app sticks to what is needed to follow the program. The reason for each step, and what comes from a study versus a design choice, is on the [Why Sommelle works the way it does](https://sommelle.pilmil.org/en/why.html) page.

## Languages

The app follows the phone's language and supports **6 languages** (`fr`, `en`, `es`, `de`, `pl`, `uk`). Interface texts are Android resources (`values/` and `values-{fr,es,de,pl,uk}/`); times, durations and labels built from data come from `TextFormat` in `:core:presentation` (`FrenchFormat`, `EnglishFormat`, `SpanishFormat`, `GermanFormat`, `PolishFormat`, `UkrainianFormat`).

## Building & architecture

The core domain (`:core:model`, `:core:protocol`, `:core:presentation`), local storage (`:core:data`, Room KMP `2.7.2` + `sqlite-bundled`) and multiplatform PDF exporter (`:shared`, `IosSleepReportPdfExporter` via `UIGraphicsPDFRenderer`) are built with Kotlin Multiplatform (`androidTarget`, `jvm`, `iosArm64`, `iosSimulatorArm64`, `iosX64`), alongside an iOS shell (`iosApp/` — see [documentation/portage-ios.md](documentation/portage-ios.md)) and the `pilmil-core` submodule. The full `:feature:*` UI remains on Android (`targetSdk 36`).

Open the project in Android Studio, or from the command line:

```bash
./gradlew test                 # tests for the engine and screen logic
./gradlew :app:assembleDebug   # development build
```

The development APK for each change can also be downloaded from the Actions tab.

## Contact

Questions, feedback, comments from health professionals: [contact@pilmil.org](mailto:contact@pilmil.org).

## If you are in distress

If you are going through a hard time, call your local emergency number or a crisis line in your country, such as 988 in the United States. In France, 3114 (the national suicide prevention line) is free, 24/7.

## License

Sommelle is distributed under the [Mozilla Public License 2.0](LICENSE) (MPL-2.0): you can use, study, modify and redistribute it; files you modify must stay under the same license, with their source code.

## A note on development

Sommelle's code was developed with the help of an AI assistant (Claude, by Anthropic): the app itself embeds no artificial intelligence, all content and calculations are inspired by CBT-I (HAS, Réseau Morphée, ESRS, CBT-i Coach), the program engine and screen logic are deterministic and covered by automated tests, and I personally maintain the project and answer issues and messages myself.
