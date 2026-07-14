# 🧪 Plan de Test - Bible Audio

## ✅ Tests à Effectuer

### 1. Installation
- [ ] APK s'installe sans erreur
- [ ] Icône apparaît dans le lanceur
- [ ] Nom "Bible Audio" visible
- [ ] Taille: ~750 MB

### 2. Premier Lancement
- [ ] App démarre sans crash
- [ ] Écran principal s'affiche
- [ ] 2 onglets visibles (Ancien/Nouveau Testament)
- [ ] Par défaut sur Ancien Testament

### 3. Navigation - Ancien Testament
- [ ] 39 livres affichés
- [ ] Noms corrects (Genèse, Exode, etc.)
- [ ] Nombre de chapitres affiché
- [ ] Tap sur Genèse → Ouvre liste chapitres
- [ ] 50 chapitres visibles pour Genèse
- [ ] Grille de 3 colonnes

### 4. Navigation - Nouveau Testament
- [ ] Swipe vers Nouveau Testament
- [ ] 27 livres affichés
- [ ] Matthieu en premier
- [ ] Apocalypse en dernier
- [ ] Tap sur Jean → 21 chapitres

### 5. Lecteur - Texte
- [ ] Tap sur chapitre → Ouvre lecteur
- [ ] Titre correct ("Genèse - Chapitre 1")
- [ ] Texte s'affiche
- [ ] Versets numérotés (1. 2. 3. ...)
- [ ] Texte scrollable
- [ ] Police lisible (16sp)
- [ ] Espacement confortable (1.5x)

### 6. Lecteur - Audio
- [ ] Bouton Play visible
- [ ] Tap Play → Audio démarre
- [ ] Icône change en Pause
- [ ] Son audible et clair
- [ ] Pas de craquements
- [ ] Volume ajustable via téléphone

### 7. Contrôles Audio
- [ ] Barre de progression avance
- [ ] Temps actuel s'update (0:01, 0:02...)
- [ ] Temps total correct
- [ ] Tap sur barre → Seek fonctionne
- [ ] Drag curseur → Change position
- [ ] Pause → Audio s'arrête
- [ ] Re-Play → Reprend où arrêté

### 8. Navigation Chapitres
- [ ] Bouton Suivant → Va au chapitre suivant
- [ ] Audio du nouveau chapitre charge
- [ ] Texte mis à jour
- [ ] Titre mis à jour
- [ ] Bouton Précédent → Retour chapitre précédent
- [ ] Désactivé si chapitre 1
- [ ] Désactivé si dernier chapitre

### 9. Bouton Retour
- [ ] Depuis lecteur → Retour liste chapitres
- [ ] Depuis chapitres → Retour liste livres
- [ ] Depuis liste livres → Quitte app
- [ ] Audio s'arrête si en cours

### 10. Sauvegarde Progression
- [ ] Écouter Genèse chapitre 5
- [ ] Quitter l'app (back ou home)
- [ ] Relancer l'app
- [ ] Retourner à Genèse
- [ ] État sauvegardé? (à implémenter sur écran principal)

### 11. Tests de Robustesse
- [ ] Rotation écran → Pas de crash (portrait forcé)
- [ ] App en arrière-plan → Audio s'arrête
- [ ] Revenir en avant-plan → État conservé
- [ ] Batterie faible → Continue de fonctionner
- [ ] Mémoire: <2 GB utilisés

### 12. Tests de Contenu
- [ ] Psaumes: 150 chapitres
- [ ] Jonas: 4 chapitres
- [ ] Apocalypse: 22 chapitres
- [ ] Philémon: 1 chapitre
- [ ] Dernier verset du dernier chapitre visible

### 13. Tests Audio Spécifiques
- [ ] Genèse 1: ~5 minutes
- [ ] Court chapitre (Jude 1): <2 minutes
- [ ] Long chapitre (Psaume 119): >15 minutes
- [ ] Fin de chapitre → Audio s'arrête
- [ ] Notification de fin? (non implémenté)

### 14. Interface Utilisateur
- [ ] Pas de texte coupé
- [ ] Pas de débordement
- [ ] Cartes bien alignées
- [ ] Couleurs cohérentes
- [ ] Toolbar visible partout
- [ ] Élévation (ombres) correctes

### 15. Performance
- [ ] Lancement <3 secondes
- [ ] Chargement livre <1 seconde
- [ ] Chargement chapitre <1 seconde
- [ ] Démarrage audio <500ms
- [ ] Scrolling fluide (60 FPS)
- [ ] Pas de lag lors du seek

---

## 🐛 Bugs Connus / À Corriger

### Priorité Haute
- [ ] Audio ne fonctionne pas en arrière-plan
- [ ] Pas de service MediaPlayer foreground
- [ ] Pas de notification audio

### Priorité Moyenne
- [ ] Pas de mode nuit
- [ ] Pas de recherche
- [ ] Pas de signets
- [ ] Pas d'indicateur "reprise ici" sur écran principal

### Priorité Basse
- [ ] Pas de statistiques d'écoute
- [ ] Pas de vitesse de lecture ajustable
- [ ] Pas de timer de sommeil
- [ ] Pas de partage de versets

---

## 📊 Résultats Attendus

### ✅ Succès = 
- 0 crash
- Audio fonctionne sur tous les chapitres testés
- Navigation fluide
- Texte lisible
- Progression sauvegardée

### ⚠️ Acceptable =
- 1-2 bugs mineurs d'UI
- Quelques chapitres audio manquants
- Performance correcte (pas parfaite)

### ❌ Échec =
- Crash au lancement
- Audio ne fonctionne pas
- Texte ne charge pas
- Navigation cassée

---

## 🔧 Tests Techniques

### Logs à Vérifier
```bash
# Voir les logs Android
adb logcat | grep "BibleAudio\|ReaderActivity\|MediaPlayer"
```

### Commandes Utiles
```bash
# Installer
adb install -r app-debug.apk

# Désinstaller
adb uninstall com.bibleaudio

# Voir l'app en cours
adb shell dumpsys activity | grep "bible"

# Taille installée
adb shell du -sh /data/app/com.bibleaudio*
```

---

## ✅ Checklist Finale

Avant de déclarer l'app prête:

1. [ ] Tous les tests ci-dessus passent
2. [ ] APK compile sans erreur
3. [ ] Taille raisonnable (<1 GB)
4. [ ] Documentation complète (README + GUIDE)
5. [ ] Code commenté et propre
6. [ ] Pas d'erreurs Gradle
7. [ ] Testé sur vraie device (si possible)

---

**Date de test**: _________  
**Testé par**: _________  
**Résultat**: [ ] ✅ Succès  [ ] ⚠️ Acceptable  [ ] ❌ Échec

**Notes**:
