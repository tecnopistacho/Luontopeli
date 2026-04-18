# Luontopeli

## Suomeksi

Luontopeli on Android-sovellus, joka yhdistää luonnossa liikkumisen ja kasvien tunnistamisen. Sovellus seuraa kävelylenkkejä, tunnistaa kasveja kameralla ja tallentaa luontolöydöt kartalle.

### Ominaisuudet

- **Material Design 3** -teema vihreällä luontopaletilla (vaalea/tumma tila)
- **Askelmittari** laitteen STEP_DETECTOR-sensorilla, kuljetun matkan ja ajan seuranta
- **GPS-kartta** OpenStreetMap-kartoilla (osmdroid), kävelyn reitti piirtyy kartalle
- **Kamera** CameraX-kirjastolla, reaaliaikainen esikatselu ja kuvan tallennus
- **Kasvien tunnistus** Google ML Kit Image Labeling -mallilla laitteella (ei vaadi internetiä)
- **Firebase-integraatio**: anonyymi kirjautuminen (Auth) ja löytöjen pilvisynkronointi (Firestore)
- **Offline-tuki**: data tallennetaan ensin Room-tietokantaan, synkronoidaan pilveen kun yhteys on saatavilla
- **Löytölista** (DiscoverScreen): kaikki tallennetut luontolöydöt kuvilla ja varmuusprosentilla
- **Tilastot** (StatsScreen): kokonaisaskeleet, matka, löytöjen ja lenkkien määrä, kävelyhistoria
- **Splash screen** ja mukautetut adaptive icons (lehti-ikoni)

### Teknologiat

| Teknologia | Käyttötarkoitus |
|---|---|
| Kotlin | Ohjelmointikieli |
| Jetpack Compose | UI-kehys (Material Design 3) |
| Navigation Compose | Näkymien välinen navigointi |
| Room | Paikallinen SQLite-tietokanta |
| Hilt | Riippuvuusinjektio |
| CameraX | Kameran esikatselu ja kuvan otto |
| ML Kit Image Labeling | Kasvien tunnistus laitteella |
| osmdroid | OpenStreetMap-kartat |
| Firebase Auth | Anonyymi käyttäjätunnistus |
| Firebase Firestore | Löytöjen pilvisynkronointi |
| Coil | Kuvien lataus ja näyttäminen |
| Accompanist Permissions | Lupapyynnöt Composessa |

### Kansiorakenne

```
com.example.luontopeli/
├── data/
│   ├── local/
│   │   ├── dao/           NatureSpotDao, WalkSessionDao
│   │   ├── entity/        NatureSpot, WalkSession
│   │   └── AppDatabase.kt
│   ├── remote/firebase/   AuthManager, FirestoreManager, StorageManager
│   └── repository/        NatureSpotRepository, WalkRepository
├── sensor/                StepCounterManager
├── location/              LocationManager
├── camera/                CameraScreen
├── ml/                    PlantClassifier, ClassificationResult
├── ui/
│   ├── theme/             Color, Theme, Type
│   ├── navigation/        Screen, BottomBar, NavHost
│   ├── map/               MapScreen, WalkStatsCard
│   ├── discover/          DiscoverScreen
│   └── stats/             StatsScreen
├── viewmodel/             CameraViewModel, MapViewModel, WalkViewModel,
│                          DiscoverViewModel, StatsViewModel
├── LuontopeliApplication.kt
└── MainActivity.kt
```

### Arkkitehtuuri

- **MVVM** (Model-View-ViewModel)
- **Repository-suunnittelumalli**: ViewModelit eivät tiedä tuleeko data Roomista vai Firebasesta
- **Offline-ensin**: Room toimii ensisijaisena tietolähteenä, Firebase synkronoidaan taustalla
- **StateFlow**: reaktiivinen tilavirta ViewModeleista Compose-näkymiin


### Luvat

- `CAMERA` – kuvan ottaminen
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` – GPS-sijainti
- `ACTIVITY_RECOGNITION` – askelmittari (Android 10+)
- `INTERNET` – karttatiilien lataus ja Firebase-synkronointi
- `READ_MEDIA_IMAGES` – kuvien lukeminen (Android 13+)


### 🎥 Videoesittely

[![Katso video](https://img.youtube.com/vi/U5llwqS-HMc/0.jpg)](https://www.youtube.com/watch?v=U5llwqS-HMc)


---

## English

Luontopeli (Nature Game) is an Android app that combines outdoor walking with plant identification. The app tracks walking sessions, identifies plants using the camera, and saves nature discoveries on a map.

### Features

- **Material Design 3** theme with green nature palette (light/dark mode)
- **Step counter** using device STEP_DETECTOR sensor, distance and duration tracking
- **GPS map** with OpenStreetMap tiles (osmdroid), walking route drawn on map
- **Camera** with CameraX library, real-time preview and photo capture
- **Plant identification** using Google ML Kit Image Labeling on-device (no internet required)
- **Firebase integration**: anonymous authentication (Auth) and cloud sync of discoveries (Firestore)
- **Offline support**: data saved to Room database first, synced to cloud when connection is available
- **Discovery list** (DiscoverScreen): all saved nature spots with images and confidence percentage
- **Statistics** (StatsScreen): total steps, distance, discovery and walk count, walk history
- **Splash screen** and custom adaptive icons (leaf icon)

### Technologies

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | UI framework (Material Design 3) |
| Navigation Compose | Screen navigation |
| Room | Local SQLite database |
| Hilt | Dependency injection |
| CameraX | Camera preview and photo capture |
| ML Kit Image Labeling | On-device plant identification |
| osmdroid | OpenStreetMap maps |
| Firebase Auth | Anonymous user authentication |
| Firebase Firestore | Cloud sync of discoveries |
| Coil | Image loading and display |
| Accompanist Permissions | Runtime permissions in Compose |

### Project Structure

```
com.example.luontopeli/
├── data/
│   ├── local/
│   │   ├── dao/           NatureSpotDao, WalkSessionDao
│   │   ├── entity/        NatureSpot, WalkSession
│   │   └── AppDatabase.kt
│   ├── remote/firebase/   AuthManager, FirestoreManager, StorageManager
│   └── repository/        NatureSpotRepository, WalkRepository
├── sensor/                StepCounterManager
├── location/              LocationManager
├── camera/                CameraScreen
├── ml/                    PlantClassifier, ClassificationResult
├── ui/
│   ├── theme/             Color, Theme, Type
│   ├── navigation/        Screen, BottomBar, NavHost
│   ├── map/               MapScreen, WalkStatsCard
│   ├── discover/          DiscoverScreen
│   └── stats/             StatsScreen
├── viewmodel/             CameraViewModel, MapViewModel, WalkViewModel,
│                          DiscoverViewModel, StatsViewModel
├── LuontopeliApplication.kt
└── MainActivity.kt
```

### Architecture

- **MVVM** (Model-View-ViewModel)
- **Repository pattern**: ViewModels don't know if data comes from Room or Firebase
- **Offline-first**: Room serves as the primary data source, Firebase syncs in the background
- **StateFlow**: reactive state stream from ViewModels to Compose views


### Permissions

- `CAMERA` – photo capture
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` – GPS location
- `ACTIVITY_RECOGNITION` – step counter (Android 10+)
- `INTERNET` – map tile loading and Firebase sync
- `READ_MEDIA_IMAGES` – reading images (Android 13+)


### 🎥 Video Presentation

[![Katso video](https://img.youtube.com/vi/U5llwqS-HMc/0.jpg)](https://www.youtube.com/watch?v=U5llwqS-HMc)


