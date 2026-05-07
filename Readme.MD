# 🍽️ Recipe

A modern Android recipe app built with **Jetpack Compose** and the **Spoonacular API**. Search recipes, plan meals, and save favorites — all with seamless offline support.

---

## 📱 Screenshots


> Home Feed · Search · Recipe Detail · Meal Plan · Favorites · Settings


## 📱 Screenshots

| Home                          | Search | Detail                             |
|-------------------------------|--------|------------------------------------|
| ![Home](screenshots/home.png) | ![Search](screenshots/search.png) | ![Detail](screenshots/details.png) |

| Meal Plan | Favorites | Settings |
|-----------|-----------|----------|
| ![Meal Plan](screenshots/mealplan.png) | ![Favorites](screenshots/favorites.png) | ![Settings](screenshots/settings.png) |
---

## ✨ Features

- 🔍 **Smart Search** — debounced search that automatically routes to Spoonacular online or Room FTS5 offline
- 📖 **Recipe Detail** — full ingredients, instructions, dietary info, and cook time
- 📅 **Meal Planning** — AI-generated daily meal plans based on your calorie target and diet preference
- 🔖 **Favorites** — bookmark recipes and access them instantly offline
- ⚙️ **Settings** — diet preference, calorie target, dark mode, and notification toggles
- 📡 **Offline-First** — Room cache is always shown immediately; network refreshes happen silently in the background
- 🔄 **Background Sync** — WorkManager syncs fresh data every hour when connected

---

## 🏗️ Architecture

Clean Architecture with 3 distinct layers:

```
UI Layer        →   ViewModels + Compose Screens
Domain Layer    →   UseCases + Domain Models + Mappers
Data Layer      →   Repositories + Room + Retrofit + DataStore
```

**Key patterns:**
- **Offline-First** — Room is the single source of truth; network writes to Room, Room feeds the UI
- **Manual DI** — `AppContainer` + `AppViewModelProvider` using the `viewModelFactory {}` DSL
- **SavedStateHandle** — ViewModels read navigation arguments directly, surviving process death
- **Unified Search Flow** — `debounce → distinctUntilChanged → flatMapLatest → online/offline routing`

---

## 🛠️ Tech Stack

| Category | Library |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| State | ViewModel + StateFlow |
| Local DB | Room + FTS4 |
| Network | Retrofit + OkHttp |
| Serialization | kotlinx.serialization |
| Preferences | DataStore |
| Background Sync | WorkManager |
| Image Loading | Coil |
| API | Spoonacular REST API |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 17
- Spoonacular API key — free at [spoonacular.com/food-api](https://spoonacular.com/food-api/console)

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/Recipe.git
   cd Recipe
   ```

2. **Add your API key to `local.properties`**
   ```properties
   SPOONACULAR_API_KEY=your_api_key_here
   ```

3. **Sync Gradle and run**
   ```
   Build → Make Project → Run
   ```

---

## 📁 Project Structure

```
com.recipe/
├── data/
│   ├── local/          # Room entities, DAOs, AppDatabase
│   ├── remote/         # Retrofit API service, DTOs, NetworkClient
│   ├── datastore/      # User preferences (DataStore)
│   ├── repository/     # Offline-first repository implementations
│   └── worker/         # WorkManager background sync
├── domain/
│   ├── model/          # Pure Kotlin domain models
│   ├── mapper/         # Entity ↔ Domain converters
│   └── usecase/        # One class per business operation
├── di/
│   ├── AppContainer.kt         # Manual DI root
│   └── ViewModelFactory.kt     # AppViewModelProvider DSL
└── ui/
    ├── navigation/     # Screen routes + NavHost
    ├── home/           # Home feed
    ├── search/         # Debounced search
    ├── detail/         # Recipe detail
    ├── favorites/      # Saved recipes
    ├── mealplan/       # Daily meal planning
    ├── settings/       # User preferences
    └── components/     # Shared composables
```

---

## 📋 Requirements

- `minSdk` 24 (Android 7.0)
- `targetSdk` 36
- `compileSdk` 36

---

## 🔑 API Key Security

The API key is stored in `local.properties` which is excluded from version control via `.gitignore`. Never commit your key directly in source code.

---

## 📄 License

```
MIT License — feel free to use, modify, and distribute.
```