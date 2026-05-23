# 📍 Projet GeoTracker - Localisation en Temps Réel

## 📝 Description du Projet
Ce projet est une application Android de suivi de localisation en temps réel intégrée à un backend PHP/MySQL. L'application récupère les coordonnées GPS de l'appareil à intervalles réguliers, les envoie à un serveur distant via une API REST (Volley), et permet de visualiser l'historique des positions sur une carte Google Maps.

## 🚀 Fonctionnalités
- **Suivi GPS en arrière-plan** : Utilisation du `LocationManager` pour capter les changements de position.
- **Communication Serveur** : Envoi des données (latitude, longitude, date, ID unique) vers une base de données MySQL via PHP.
- **Visualisation Cartographique** : Affichage de marqueurs sur une carte interactive Google Maps.
- **Gestion des Permissions** : Demande dynamique des autorisations de localisation sur Android.
- **Interface Moderne** : Design épuré avec gestion personnalisée des couleurs et des ressources.

## 🏗️ Architecture Technique

### Mobile (Android / Java)
- **Volley** : Bibliothèque pour les requêtes réseau HTTP POST/GET.
- **Google Maps SDK** : Pour l'affichage de la carte et des marqueurs.
- **Location API** : Service système pour interagir avec le capteur GPS.

### Backend (PHP / MySQL)
- **Modèle DAO (Data Access Object)** : Pour une séparation propre entre la logique métier et l'accès aux données.
- **PDO (PHP Data Objects)** : Connexion sécurisée à la base de données avec requêtes préparées.
- **JSON API** : Échange de données structurées entre le mobile et le serveur.

## 🛠️ Installation et Configuration

### 1. Base de données
Exécutez le script SQL suivant pour créer la table nécessaire :
```sql
CREATE TABLE `position` (
  `id` int(11) NOT NULL PRIMARY KEY AUTO_INCREMENT,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `date` datetime NOT NULL,
  `imei` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 2. Backend PHP
- Copiez les fichiers du dossier `location_api` sur votre serveur local (ex: XAMPP/WAMP).
- Configurez les accès à la base de données dans `db/DbBridge.php`.

### 3. Application Android
- Modifiez l'URL de l'API dans `MainActivity.java` et `MapsActivity.java` avec l'adresse IP de votre machine.
- Ajoutez votre clé API Google Maps dans `res/values/strings.xml`.

## 📦 Commandes Git pour le déploiement
```bash
git init
git add .
git commit -m "Initial commit: Système de localisation complet"
git branch -M main
git remote add origin https://github.com/saif123952/-Localisation-temps-r-el-via-GPS-et-Google-Maps.git
git push -u origin main
```

---
*Projet réalisé dans le cadre du module de Développement Mobile.*