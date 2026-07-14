# 🚀 Setup GitHub et Build APK

## 📋 Prérequis

Le projet est commité localement mais les gros fichiers (MP3 + JSON) ne sont **pas inclus** dans le repo Git (trop volumineux pour GitHub standard).

### Fichiers exclus:
- `app/src/main/res/raw/*.mp3` (1190 fichiers, 1.5 GB)
- `app/src/main/assets/bible_fr.json` (4.2 MB)

---

## 🔧 Option 1: Push Code Seulement + Build Local

### Étape 1: Créer le Repo GitHub

```bash
# Créer le repo sur https://github.com/new
# Nom: BibleAudio
# Public ou Private
# NE PAS initialiser avec README (on a déjà le code)
```

### Étape 2: Push le Code

```bash
cd ~/BibleAudio

# Ajouter le remote
git remote add origin https://github.com/brobialex2001/BibleAudio.git

# Push (avec token si nécessaire)
git push -u origin master
```

**⚠️ IMPORTANT**: GitHub Actions **NE POURRA PAS** compiler car les MP3 et JSON manquent!

### Étape 3: Build Local avec Android SDK

Voir **Option 3** ci-dessous pour installer Android SDK sur Termux.

---

## 🔧 Option 2: Upload Fichiers Manuellement

### Après avoir pushé le code:

1. **Créer les dossiers sur GitHub**:
   - Via web: Ajouter manuellement les dossiers manquants

2. **Upload bible_fr.json**:
   ```bash
   # Via GitHub Web UI: Upload Files
   # Chemin: app/src/main/assets/bible_fr.json
   ```

3. **Upload MP3**:
   - ❌ **IMPOSSIBLE** via GitHub web (trop de fichiers)
   - ✅ Utiliser Git LFS (nécessite upgrade payant)
   - ✅ Ou héberger les MP3 ailleurs (Google Drive, Dropbox)

---

## 🔧 Option 3: Build Local avec Android SDK (Recommandé)

### Installation Android SDK sur Termux

```bash
# Installer les packages nécessaires
pkg update
pkg install -y wget unzip openjdk-17

# Créer dossier SDK
mkdir -p ~/android-sdk
cd ~/android-sdk

# Télécharger SDK Command Line Tools
wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip

# Extraire
unzip commandlinetools-linux-9477386_latest.zip
mkdir -p cmdline-tools/latest
mv cmdline-tools/* cmdline-tools/latest/ 2>/dev/null || true

# Configurer ANDROID_HOME
export ANDROID_HOME=~/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools

# Ajouter au .bashrc
echo 'export ANDROID_HOME=~/android-sdk' >> ~/.bashrc
echo 'export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin' >> ~/.bashrc
echo 'export PATH=$PATH:$ANDROID_HOME/platform-tools' >> ~/.bashrc

# Accepter licenses
yes | sdkmanager --licenses

# Installer plateformes nécessaires
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"

# Vérifier
sdkmanager --list_installed
```

### Créer local.properties

```bash
cd ~/BibleAudio
echo "sdk.dir=$HOME/android-sdk" > local.properties
```

### Compiler l'APK

```bash
cd ~/BibleAudio
./gradlew assembleDebug
```

**Temps estimé**: 10-15 minutes (première fois)

**APK de sortie**:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🔧 Option 4: Android Studio (Plus Simple)

### Sur un PC avec Android Studio:

1. **Cloner le repo**:
   ```bash
   git clone https://github.com/brobialex2001/BibleAudio.git
   cd BibleAudio
   ```

2. **Ajouter les fichiers manquants**:
   - Copier `bible_fr.json` → `app/src/main/assets/`
   - Copier tous les `*.mp3` → `app/src/main/res/raw/`

3. **Ouvrir dans Android Studio**:
   - File → Open → Sélectionner dossier BibleAudio
   - Attendre sync Gradle

4. **Compiler**:
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - APK disponible après 5-10 min

---

## 📊 Résumé des Options

| Option | Avantages | Inconvénients |
|--------|-----------|---------------|
| **1. Code Only** | Rapide à push | Besoin SDK local |
| **2. Upload Manuel** | Tout sur GitHub | Impossible pour 1190 MP3 |
| **3. SDK Termux** | 100% sur mobile | Installation longue (~3 GB) |
| **4. Android Studio** | Le plus simple | Nécessite un PC |

---

## 🎯 Recommandation

**Pour vous (Termux)**:
→ **Option 3**: Installer Android SDK sur Termux

**Pourquoi?**
- ✅ Tout reste sur votre appareil
- ✅ Pas besoin de PC
- ✅ Build autonome
- ✅ Les MP3 sont déjà extraits

**Durée totale**: ~1 heure (installation SDK + compilation)

---

## 🚦 Prochaines Étapes

### Si vous choisissez Option 3:

1. ✅ Code déjà commité
2. ⏳ Push vers GitHub (optionnel)
3. ⏳ Installer Android SDK (~30-40 min)
4. ⏳ Compiler APK (~10-15 min)
5. ✅ Installer et tester l'app

**Voulez-vous que je démarre l'installation du SDK?**

---

**Créé par**: Claude Sonnet 4.5  
**Date**: 2026-07-14
