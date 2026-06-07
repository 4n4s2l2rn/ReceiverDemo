# 📡 ReceiverDemo — LAB 17 : Maîtriser les BroadcastReceiver Android

> **Module** : Développement Mobile Android  
> **Lab** : 17 — BroadcastReceiver (Statique, Dynamique, Custom)  
> **Niveau** : Intermédiaire  
> **SDK Min** : API 24 (Android 7.0)  
> **SDK Target** : API 35 (Android 15)  
> **Langage** : Java  

---

## 🎯 Objectifs pédagogiques

Ce lab démontre l'utilisation complète des `BroadcastReceiver` en Android à travers trois cas concrets :

| Type | Receiver | Action | Portée |
|------|----------|--------|--------|
| **Dynamique** | `AirplaneModeReceiver` | `ACTION_AIRPLANE_MODE_CHANGED` | Actif tant que l'Activity vit |
| **Statique** | `BootReceiver` | `ACTION_BOOT_COMPLETED` | Actif même si l'app est fermée |
| **Custom** | `CustomEventReceiver` | `com.example.receiverdemo.CUSTOM_EVENT` | Intra-application |

---

## 🏗️ Architecture du projet

```
ReceiverDemo/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/receiverdemo/
│   │   │   ├── MainActivity.java           # Activité principale + gestion dynamique
│   │   │   ├── AirplaneModeReceiver.java   # Receiver DYNAMIQUE (mode avion)
│   │   │   ├── BootReceiver.java           # Receiver STATIQUE (démarrage)
│   │   │   └── CustomEventReceiver.java    # Receiver CUSTOM (intra-app)
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml    # UI avec journal d'événements
│   │   │   └── values/
│   │   │       ├── colors.xml
│   │   │       ├── strings.xml
│   │   │       └── themes.xml
│   │   └── AndroidManifest.xml             # Déclarations + permissions
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 🚀 Installation & Lancement

### Prérequis
- Android Studio Hedgehog (2023.1.1) ou plus récent
- JDK 17+
- Émulateur ou téléphone Android API 24+

### Étapes

```bash
# 1. Cloner le dépôt
git clone https://github.com/votre-username/ReceiverDemo.git
cd ReceiverDemo

# 2. Ouvrir dans Android Studio
# File → Open → sélectionner le dossier ReceiverDemo

# 3. Synchroniser Gradle
# Clic sur "Sync Now" dans la bannière jaune, ou :
# File → Sync Project with Gradle Files

# 4. Lancer l'app
# Run → Run 'app' (Shift+F10) ou cliquer le bouton ▶
```

---

## 🧪 Guide de test

### Test 1 — Receiver Dynamique (Mode Avion)

```
1. Lancer l'app
2. Cliquer "🟢 Activer Receiver Avion"
   → Status passe à ACTIF, le journal affiche REGISTER
3. Descendre le panneau de notifications Android
4. Activer le Mode Avion
   → Toast : "✈️ Mode Avion ACTIVÉ — Plus de connexion !"
5. Désactiver le Mode Avion
   → Toast : "📶 Mode Avion DÉSACTIVÉ — Connexions rétablies"
6. Cliquer "🔴 Désactiver Receiver Avion"
   → Plus aucun Toast lors des changements de mode avion
```

### Test 2 — Custom Broadcast

```
1. Cliquer "📤 Envoyer Custom Broadcast"
   → Toast : "📨 Custom reçu : Bonjour depuis MainActivity !"
   → Journal : "→ Custom Broadcast envoyé [HH:mm:ss]"
```

### Test 3 — Local Broadcast (Bonus)

```
1. Cliquer "🔒 Envoyer Local Broadcast"
   → Toast : "LocalBroadcast envoyé !"
   Note : le CustomEventReceiver statique ne reçoit PAS les LocalBroadcasts
   → Pour recevoir, enregistrer un receiver dynamique avec LocalBroadcastManager
```

### Test 4 — Boot Receiver (BOOT_COMPLETED)

**Sur émulateur via ADB :**
```bash
# Depuis le terminal avec l'émulateur actif
adb reboot

# Après redémarrage, attendre ~10 secondes
# Toast : "🚀 Téléphone démarré — Receiver statique activé !"
```

**Simulation via ADB broadcast (sans redémarrer) :**
```bash
# ATTENTION : ne fonctionne qu'en debug avec certaines versions Android
adb shell am broadcast -a android.intent.action.BOOT_COMPLETED \
  -p com.example.receiverdemo
```

---

## 📐 Concepts clés

### Receivers Dynamiques vs Statiques

| Critère | Dynamique | Statique |
|---------|-----------|----------|
| **Déclaration** | `registerReceiver()` dans le code | `<receiver>` dans le Manifest |
| **Durée de vie** | Liée au composant qui l'enregistre | Permanente (app installée) |
| **Batterie** | Économique (on/off précis) | Consommateur si mal géré |
| **Android 8+** | ✅ Compatible | ⚠️ Très restreint |
| **Cas d'usage** | UI, actions utilisateur | BOOT, alarmes critiques |

### Restrictions Android modernes

```
Android 8.0  (API 26) : Broadcasts implicites en statique = bloqués
                        Exceptions : BOOT_COMPLETED, SMS, appels...

Android 12.0 (API 31) : exported doit être explicite (true/false)
                        Obligatoire ou erreur de build

Android 13.0 (API 33) : registerReceiver() nécessite un flag :
                        RECEIVER_EXPORTED ou RECEIVER_NOT_EXPORTED

Android 14.0 (API 34) : BOOT_COMPLETED exige que l'app ait été
                        lancée au moins une fois par l'utilisateur
```

### Cycle de vie de onReceive()

```
BroadcastReceiver.onReceive()
        │
        ├─ S'exécute sur le MAIN THREAD
        ├─ Durée max recommandée : < 10s
        ├─ Après le return : process peut être tué par Android
        │
        └─ Pour du travail long → lancer un Service ou WorkManager
           (goAsync() si nécessaire pour dépasser ~5s)
```

---

## 🔒 Sécurité

### Règles appliquées dans ce projet

```xml
<!-- ✅ Toujours exported="false" pour les receivers qui ne doivent
     pas être accessibles aux autres apps -->
<receiver android:name=".BootReceiver" android:exported="false">

<!-- ✅ Flag RECEIVER_NOT_EXPORTED pour les receivers dynamiques (API 33+) -->
registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED);

<!-- ✅ setPackage() pour les broadcasts custom intra-app -->
intent.setPackage(getPackageName());
```

### Ce qu'il ne faut PAS faire

```java
// ❌ DANGEREUX : n'importe quelle app peut recevoir ce broadcast
sendBroadcast(new Intent("mon.action"));  // sans setPackage()

// ❌ DANGEREUX : n'importe quelle app peut envoyer à ce receiver
<receiver android:name=".MyReceiver" android:exported="true"/>

// ❌ MEMORY LEAK : oublier de désenregistrer
// → toujours unregisterReceiver() dans onDestroy()
```

---

## 📦 Dépendances

```gradle
// AndroidX AppCompat
implementation 'androidx.appcompat:appcompat:1.7.0'

// Material Design Components
implementation 'com.google.android.material:material:1.12.0'

// ConstraintLayout
implementation 'androidx.constraintlayout:constraintlayout:2.2.0'

// LocalBroadcastManager (bonus)
implementation 'androidx.localbroadcastmanager:localbroadcastmanager:1.1.0'
```

---

## 🧩 Pour aller plus loin

### Option 1 — Remplacer LocalBroadcastManager par LiveData

```java
// Dans un ViewModel partagé :
MutableLiveData<String> customEventLiveData = new MutableLiveData<>();

// Dans MainActivity :
viewModel.customEventLiveData.observe(this, message -> {
    // Réagir au message
});
```

### Option 2 — WorkManager pour BOOT_COMPLETED

```java
// Dans BootReceiver.onReceive() :
OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(MyWorker.class).build();
WorkManager.getInstance(context).enqueue(workRequest);
```

### Option 3 — Recevoir les SMS (permission supplémentaire)

```xml
<uses-permission android:name="android.permission.RECEIVE_SMS"/>
```

```java
IntentFilter filter = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");
filter.setPriority(1000); // Priorité pour intercepter avant les autres apps
```

---

## 📚 Références

- [Android Docs — BroadcastReceiver](https://developer.android.com/reference/android/content/BroadcastReceiver)
- [Android Docs — Broadcasts Overview](https://developer.android.com/guide/components/broadcasts)
- [Background Execution Limits (Android 8+)](https://developer.android.com/about/versions/oreo/background)
- [Security with Broadcasts](https://developer.android.com/privacy-and-security/security-tips#Broadcasts)

---

## 👤 Auteur

**Rain N.** — Étudiante en Génie Cybersécurité et Défense des Systèmes Télécoms et Electroniques (GCDSTE)  
ENSA Marrakech — 4ème année  

---

*Lab réalisé dans le cadre du cours de Développement Mobile Android — 2025/2026*
