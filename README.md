# openGym — offline Android APK fork

This fork targets **only the standalone offline Android app**, with a locally imported exercise catalogue,
workout logging, plans and backup files.

**No backend/server deployment and no online Coach.** The offline Android flavor removes
`android.permission.INTERNET` and `ACCESS_NETWORK_STATE`. It uses
`ch.duartesantos.opengym.offline`, which can be installed beside the normal app.

## Build

Open the repository root in Android Studio. The Android module is in `app/` and
the Capacitor web source is in `frontend/`. See [ANDROID.md](ANDROID.md) for the source layout.

Prerequisites: Node.js 26, JDK 21, Android SDK 36 and platform build tools.

```bash
cd frontend
npm ci
npm run build:offline
cd ..
./gradlew :app:assembleOfflineDebug
bash scripts/android/check-offline.sh app/build/outputs/apk/offline/debug/app-offline-debug.apk
```

The generated debug APK is under `app/build/outputs/apk/offline/debug/`.
GitHub Actions (`.github/workflows/offline-apk.yml`) builds and uploads the APK.

### Importing the catalogue

The `catalogue/` source directory is kept outside `main`. Obtain a copy with its licensed
media from the [catalogue source branch](https://github.com/Areo-RGB/openGym/tree/external-catalogue-offline/catalogue).
The APK ships without the exercise catalogue or its media. To create a local archive, run

```bash
node scripts/catalogue/export-local.mjs /path/to/openGym-catalogue.zip /path/to/catalogue
```

Copy the ZIP to the device, open **Exercises**, and select **Import catalogue from file**.
The app installs the catalogue into its private storage and reloads. Importing another
archive replaces the installed catalogue after the new one has been written successfully.
Existing workout history is retained. The archive must be stored without ZIP compression,
as produced by the export command. ZIP64 is unsupported, so the archive must stay below 4 GiB.
Allow space for both the old and new catalogue during an update.

The offline manifest declares Android's all-files access permission. On Android 11 and
later, the user must enable **All files access** in Android Settings to grant it. The system
file picker can import a selected ZIP without this permission. Google Play restricts use of
all-files access. Mobile builds use the external catalogue. The web build retains its generated catalogue data.

The catalogue media is licensed for openGym only. Keep the media notice with the archive
and use the media according to the source directory’s `media/NOTICE.md`.

Run the local catalogue checks with `cd frontend && npm run test:catalogue-local`.

## Scope

This branch trims iOS, Garmin/Wear, server deployment, web publishing and documentation.
It disables AI Coach, remote integrations and online routes. Some local workout and
backup functionality reuses legacy state/sync helpers; those must be retained until they
can be removed without breaking on-device data.

License: AGPL-3.0-or-later. See `LICENSE`, `NOTICE.md` and the catalogue source’s
`media/NOTICE.md` for terms and media restrictions.
