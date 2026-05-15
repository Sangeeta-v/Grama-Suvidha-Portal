# Grama-Suvidha Portal

Grama-Suvidha Portal is a beginner-friendly, production-quality Android application designed for rural governance transparency. It allows village citizens to track government-funded Panchayat infrastructure projects, acting as a "Digital Notice Board".

## Features
- **Project Tracking:** View a list of ongoing, completed, and delayed projects.
- **Detailed View:** Check project budget, contractor details, panchayat, and expected completion date.
- **Before/After Comparison:** View slider comparing "before" and "after" photos of the infrastructure.
- **Offline Support:** App caches data using Room Database and works without an active internet connection.
- **Bilingual:** Support for English and Kannada, with seamless runtime toggling.
- **Citizen Engagement:** Rate projects (1-5 stars) and report issues.

## Tech Stack
- **Language:** Kotlin
- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room
- **UI:** ViewBinding, Material Components (DayNight Theme), RecyclerView, ViewPager2
- **Image Loading:** Coil
- **Concurrency:** Kotlin Coroutines & Flow
- **Navigation:** Jetpack Navigation Component

## Setup Instructions
1. Open **Android Studio**.
2. Select **File > Open** and navigate to the `GramaSuvidha` directory.
3. Allow Android Studio to sync the Gradle project.
4. Run the application on an emulator or physical device (API 26 or higher).

## Architecture Explanation
The application follows the recommended **MVVM** architecture:
- **Data Layer:** Uses Room Database for local persistence and `ProjectRepository` to coordinate data from the initial JSON asset and the Room DAO.
- **ViewModel Layer:** `ProjectViewModel` interacts with the repository and exposes data to the UI using Kotlin `StateFlow`.
- **UI Layer:** `HomeFragment` and `DetailFragment` observe the `StateFlow` and update the Views using `ViewBinding`.
- **Localization:** A custom `LocaleHelper` dynamically changes the configuration context to support English and Kannada without needing an app restart.

## APK Build Instructions
To build a debug or release APK:
1. Open the Terminal in Android Studio or command prompt in the project root.
2. Run the command `./gradlew assembleDebug` (Mac/Linux) or `.\gradlew.bat assembleDebug` (Windows).
3. The generated APK will be located in `app/build/outputs/apk/debug/app-debug.apk`.
