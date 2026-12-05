# 🌾 AgriSmart — Agriculture intelligente

**AgriSmart** est une application mobile d'agriculture de précision conçue pour les exploitants agricoles du Bénin : suivi des cultures en temps réel, recommandations d'irrigation par IA, diagnostic photo des maladies des plantes et prix du marché — le tout **fonctionnant hors-ligne** sur un téléphone Android.

> 📦 **Prototype fonctionnel (APK)** : `AgriSmart.apk` (v1.0, ~93 Ko) — aucune dépendance serveur, tout embarqué dans l'app. Compiler via `scripts/build_apk.sh` ou récupérer l'artefact GitHub Actions (workflow **Build AgriSmart APK**).

## 🖼️ Aperçu du prototype

| Accueil (capteurs + météo réelle) | Irrigation IA | Diagnostic photo | Marché |
|---|---|---|---|
| ![Accueil](docs/img/screen-home.png) | ![Irrigation](docs/img/screen-irrigation.png) | ![Diagnostic](docs/img/screen-diagnostic.png) | ![Marché](docs/img/screen-market.png) |

---

## ✨ Fonctionnalités du prototype

| Module | Description |
|---|---|
| 🏠 **Tableau de bord** | Capteurs IoT temps réel (température, humidité air/sol, pH, luminosité) avec graphiques 24 h, météo locale |
| 🌾 **Parcelles** | Gestion des parcelles (culture, superficie, santé du sol), ajout/modification depuis l'app |
| 💧 **Irrigation IA** | Moteur de recommandation déterministe : déficit hydrique × superficie × coefficient cultural, ajusté par la pluie prévue et la température. Volume d'eau en m³, score de confiance, raisons expliquées |
| 🔬 **Diagnostic photo** | Photographier une feuille → **analyse des pixels sur l'appareil** (répartition des symptômes par teintes/saturation) → maladie probable (mildiou, rouille, chlorose, oïdium, anthracnose, stress hydrique…) + traitement recommandé |
| 📈 **Marché** | Prix des denrées (FCFA/kg) avec tendance 7 jours et conseils de vente |
| 🔔 **Alertes** | Moteur d'alertes automatiques : sécheresse du sol, pH hors plage, pics de chaleur, diagnostics — avec vibration native |

**Autonomie** : l'app fonctionne intégralement hors-ligne (capteurs simulés façon IoT, données persistées en local). Quand Internet est disponible, la météo est récupérée en temps réel via [Open-Meteo](https://open-meteo.com) pour le département choisi (12 départements du Bénin).

---

## 📱 Installation

1. Télécharger `AgriSmart.apk` (v1.0, ~90 Ko) sur un téléphone Android 7.0+ (API 24).
2. Autoriser « Installer des applications inconnues » pour votre navigateur/gestionnaire de fichiers.
3. Installer et ouvrir — l'app démarre avec un jeu de données démo (4 parcelles).

> ⚠️ L'APK est signé avec une clé de débogage (usage hackathon). Une clé de production sera utilisée pour la publication.

---

## 🏗️ Architecture du prototype

```text
app-android/
├── AndroidManifest.xml          # API 24+, INTERNET + VIBRATE
├── java/com/agrismart/app/
│   └── MainActivity.java        # WebView + pont JS (vibration, toast) + sélection photo
├── assets/app/index.html        # 🌟 Toute l'application (HTML/CSS/JS, zéro dépendance)
└── res/                          # icônes launcher (5 densités), strings, theme
```

**Pourquoi ce choix technique ?** Le prototype priorise la démonstration fonctionnelle complète sur le plus grand nombre d'appareils possibles : l'application est un fichier HTML autonome rendu dans une WebView native. Le pont JavaScript/Java active la vibration native et la prise de photo (appareil photo système). La même interface web peut être déployée telle quelle comme PWA ou intégrée à React Native/Flutter lors de la montée en version.

### Build de l'APK (sans Gradle)

```bash
# Outils requis : JDK 17+, Android build-tools 34, platform android-34
scripts/build_apk.sh   # javac → d8 → aapt2 → zipalign → apksigner
```

Le workflow GitHub Actions (`.github/workflows/build-apk.yml`) compile et signe l'APK à chaque push sur `main`.

---

## 🚀 Feuille de route (version finale)

| Étape | Statut prototype | Cible production |
|---|---|---|
| Capteurs | Simulés (random-walk réaliste) | MQTT → broker Mosquitto → API (voir [ARCHITECTURE.md](docs/ARCHITECTURE.md)) |
| Diagnostic | Vision embarquée (analyse couleur symptôme) | Modèle CNN (TensorFlow Lite) entraîné sur PlantVillage |
| Météo | Open-Meteo (réel) | + prévisions saisonnières ANAMBE |
| Marché | Simulé (tendance régionale) | Sync API AGRISSTAT / marchés terminaux |
| Backend | Aucun (100 % embarqué) | Node.js/Express + PostgreSQL (architecture dans docs/) |
| Multi-utilisateur | Local | JWT, RBAC exploitant/coopérative |

---

## 🧪 Testé

- Compilé avec `aapt2`/`d8`/`apksigner` (build-tools 34), APK signé et vérifié (`apksigner verify`)
- UI : navigation 5 onglets, moteurs irrigation/diagnostic, persistance localStorage, mode hors-ligne
- Diagnostic photo testé sur images synthétiques (feuille saine, chlorose, mildiou)

## 🤝 Équipe & licence

Projet de hackathon — dépôt [KajarnakLOKOSSOU2008/AGRI_SMART](https://github.com/KajarnakLOKOSSOU2008/AGRI_SMART). Licence MIT (voir [LICENSE](LICENSE)).
