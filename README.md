# Digital Library Mobile

Android mobile version of the Digital Library website built with **Kotlin**, **Jetpack Compose**, and **SQLite (Room)**.

## Included features
- Browse resources with search and filters
- Save bookmarks locally
- Open resource details and external links
- Local reports form
- Admin panel for CRUD, reports, and simple analytics
- Dark purple UI inspired by the website screenshots

## Open in Android Studio
1. Unzip the project.
2. Open the `digital-library-mobile` folder in Android Studio.
3. Let Gradle sync.
4. Run on emulator or phone.

## Notes
- Data is stored locally in `digital_library.db` using Room.
- The project seeds demo resources automatically on first launch.
- Some cover images are loaded from online URLs, so internet access is needed for remote images.
- Gradle wrapper properties and scripts are included. If Android Studio asks to regenerate missing wrapper files, allow it.
