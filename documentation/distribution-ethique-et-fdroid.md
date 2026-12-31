# Kit de distribution éthique (F-Droid, IzzyOnDroid, annuaires libres et soignants)

Ce document regroupe les fiches techniques prêtes à copier-coller pour référencer **Sommelle**, **Lunaison** et **Respire** (Pilmil Studio) dans les dépôts d'applications libres et auprès des réseaux de santé.

---

## 1. Métadonnées F-Droid (`metadata/fr.sommelle.yml`)

```yaml
Categories:
  - Science & Education
  - Sports & Health
License: MPL-2.0
AuthorName: Pilmil Studio
AuthorEmail: contact@pilmil.org
WebSite: https://sommelle.pilmil.org/
SourceCode: https://github.com/Pilmil-Studio/sommelle
IssueTracker: https://github.com/Pilmil-Studio/sommelle/issues
Changelog: https://github.com/Pilmil-Studio/sommelle/releases

AutoName: Sommelle

RepoType: git
Repo: https://github.com/Pilmil-Studio/sommelle.git

Builds:
  - versionName: 1.2.0
    versionCode: 10200
    commit: v1.2.0
    subdir: app
    gradle:
      - yes
    prebuild: sed -i -e 's/versionCode = .*/versionCode = 10200/' -e 's/versionName = .*/versionName = "1.2.0"/' build.gradle.kts

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 1.2.0
CurrentVersionCode: 10200
```

---

## 2. Pages dédiées aux professionnels de santé

- **Sommelle** : `https://sommelle.pilmil.org/professionnels.html` (et `/en/professionals.html`) avec fiche PDF à imprimer (`fiche-prescripteurs.pdf`).
- **Lunaison** : `https://lunaison.pilmil.org/professionnels.html` (et `/en/professionals.html`).
