# Home Food Tracker (Android)

A one-screen monthly meal tracker. Each date has Breakfast, Lunch and Dinner. Tap a meal button to cycle through:
1. Not tracked
2. Home cooked
3. Outside food

Entries are saved locally on the phone using Android SharedPreferences and remain after closing/reopening the app. The monthly summary counts days with at least one home meal, days with at least one outside meal, meal totals, and days with no entries. A day can count in both home and outside day totals if different meals had different statuses.

## Build an APK
1. Open this folder in Android Studio (Hedgehog or newer).
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Android Studio will create the APK under `app/build/outputs/apk/debug/app-debug.apk`.

No account, internet permission, ads, or extra screens are included.
