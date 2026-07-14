# 📖 Bible Audio - Application Android

Application Android complète de lecture audio de la Bible avec texte synchronisé.

## ✨ Fonctionnalités

### 🎧 Audio Complet
- **1190 fichiers MP3** (1.5 GB d'audio)
- **66 livres bibliques** (Ancien + Nouveau Testament)
- Tous les chapitres disponibles hors-ligne

### 📚 Texte Intégral
- **Base de données complète** (4.2 MB JSON)
- Tous les versets en français
- Affichage synchronisé avec l'audio

### 🎵 Lecteur Audio
- Contrôles play/pause/suivant/précédent
- Barre de progression interactive
- Navigation entre chapitres
- Lecture continue

### 💾 Sauvegarde Automatique
- Mémorise le dernier livre/chapitre écouté
- Reprise automatique de la lecture

### 🎨 Interface Moderne
- Material Design 3
- Navigation par testament (Ancien/Nouveau)
- Organisation claire par livres et chapitres
- Mode portrait optimisé

## 📂 Structure

```
BibleAudio/
├── app/
│   ├── src/main/
│   │   ├── assets/
│   │   │   └── bible_fr.json          # 4.2 MB - Texte complet
│   │   ├── res/raw/
│   │   │   └── *.mp3                  # 1190 fichiers audio (722 MB)
│   │   └── java/com/bibleaudio/
│   │       ├── MainActivity.kt        # Liste des livres
│   │       ├── ChapterActivity.kt     # Sélection chapitre
│   │       ├── ReaderActivity.kt      # Lecteur audio + texte
│   │       ├── BibleManager.kt        # Gestion données Bible
│   │       ├── BibleData.kt           # Modèles de données
│   │       └── ProgressManager.kt     # Sauvegarde progression
│   └── build.gradle.kts
├── build.gradle.kts
└── README.md
```

## 🛠️ Compilation

### Prérequis
- Android Studio ou ligne de commande
- JDK 17
- Android SDK 34

### Build
```bash
cd BibleAudio
./gradlew assembleDebug
```

### APK de sortie
```
app/build/outputs/apk/debug/app-debug.apk
```

### Taille finale
- **APK**: ~750 MB (avec tous les MP3)
- **Installé**: ~1.5 GB

## 📱 Installation

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 🎯 Utilisation

1. **Lancer l'app** → Écran principal avec 2 onglets:
   - Ancien Testament (39 livres)
   - Nouveau Testament (27 livres)

2. **Sélectionner un livre** → Liste des chapitres en grille

3. **Choisir un chapitre** → Écran de lecture:
   - Texte complet en haut (scrollable)
   - Contrôles audio en bas
   - Barre de progression interactive

4. **Contrôles audio**:
   - ▶️ Play/⏸️ Pause
   - ⏮️ Chapitre précédent
   - ⏭️ Chapitre suivant
   - 🔊 Barre de progression avec seek

## 🗂️ Mapping Audio

| Livre | Dossier | Chapitres |
|-------|---------|-----------|
| Genèse | 1 | 50 |
| Exode | 2 | 40 |
| Lévitique | 3 | 27 |
| ... | ... | ... |
| Matthieu | 40 | 28 |
| Marc | 41 | 16 |
| Luc | 42 | 24 |
| Jean | 43 | 21 |
| ... | ... | ... |
| Apocalypse | 66 | 22 |

**Format fichier audio**: `{dossier}_{chapitre}.mp3`  
**Exemple**: `1_1.mp3` = Genèse chapitre 1

## 🔧 Technologies

- **Kotlin** - Langage principal
- **Android SDK 34** (min SDK 24)
- **Material Design 3** - UI components
- **Gson** - Parsing JSON
- **MediaPlayer** - Lecture audio
- **SharedPreferences** - Sauvegarde progression
- **RecyclerView** - Listes optimisées

## 📊 Statistiques

- **66 livres** de la Bible
- **1189 chapitres** au total
- **1190 fichiers MP3** (certains livres ont plusieurs fichiers par chapitre)
- **~31,000 versets** en français
- **Taille totale**: ~750 MB compressé, 1.5 GB installé

## 🎨 Design

- Thème: Material Design 3
- Couleur primaire: `#6200EE` (violet)
- Couleur accent: `#03DAC6` (cyan)
- Police: Roboto (système)
- Taille texte: 16sp (lecture confortable)
- Espacement lignes: 1.5x (lisibilité optimale)

## 🚀 Améliorations Futures

Idées d'évolution possible:
- [ ] Mode nuit/jour
- [ ] Signets et favoris
- [ ] Recherche dans le texte
- [ ] Vitesse de lecture ajustable
- [ ] Playlists de chapitres
- [ ] Annotations personnelles
- [ ] Partage de versets
- [ ] Statistiques d'écoute

## 📝 Notes

- Tous les fichiers audio sont en MP3
- Texte source: Bible en français (version APEE)
- Fonctionne 100% hors-ligne
- Aucune permission spéciale requise
- Pas de connexion internet nécessaire

## 👤 Auteur

Créé par **Claude Sonnet 4.5**  
Date: 2026-07-13

---

**🎉 Application Bible Audio complète et fonctionnelle!**
