# Android source layout

The Android app is a Capacitor host for the React frontend in ../src. Gradle is the
source of truth for Android Studio and command-line builds.

- app/src/main/kotlin contains Kotlin code. The activity stays in the application
  package for the manifest. Platform integration lives under platform/ and
  feature-specific logic under feature/.
- app/src/main/java contains the remaining Java Capacitor plugins and services.
  Java and Kotlin compile together. Migrate these classes incrementally, keeping
  their Java-facing APIs and Capacitor plugin names stable.
- app/src/test/kotlin and app/src/test/java contain JVM unit tests.
- app/src/offline and app/src/fdroid contain flavor-specific manifests and sources.
- app/src/main/res contains Android resources.

From this directory, run:

    ./gradlew :app:testOfflineDebugUnitTest
    ./gradlew :app:assembleOfflineDebug

The web assets must be prepared with npm run build:offline in ../ first. Use JDK 21
and the Android SDK versions declared in variables.gradle. The generated
app/capacitor.build.gradle is managed by Capacitor.
