# LyanoPatchInstaller V2

Installs a patched **Android Play Store Revival** client from
[Lyano Market](https://market.lyano.ovh/), with two methods:

- **Root** — backs up the stock Play Store, replaces it in `/system`, removes the old `.odex`
  files, wipes its data and reboots.
- **No root** — installs the same build as an ordinary app under the renamed package
  `com.lyano.playstore.patch`, so the existing Play Store stays installed. Both stores coexist.

A **Restore original Play Store** button puts the backed-up stock APK back as the system app.

Two builds are published in each release:

| APK | Minimum Android | Notes |
|-----|-----------------|-------|
| `LyanoPatchInstaller-V2.apk` | 5.0 (API 21) | Material UI with platform theme, elevation and ripples |
| `LyanoPatchInstaller-V2-android2.apk` | 2.2 (API 8) | Same features; classic theme and no ripple/elevation fallbacks below Android 5.0 |

Both use the same package name (`com.qoder.playstoreswap`), so install one or the other. Each Play
Store build's own minimum Android version and era is shown in the app, and all three bundled builds
work with either method.

The UI uses the platform Material theme (cards, elevation, ripples, coloured app bar) with a
rendered launcher icon; app icons live in `res/mipmap-*` and `res/mipmap-anydpi-v26`. On Android
below 5.0 the same layout runs with a dark theme fallback and guarded API calls
(`MaterialCompat` / `Api21`).

## Root method

Pick a build, choose **Root install**, then tap **Replace Play Store & Reboot**. The app runs a
root shell script that:

1. Remounts `/system` read-write (with fallbacks for Samsung's block-device mount)
2. Backs up the current Play Store APK to `/sdcard/LyanoPatchInstaller/backup/Phonesky.apk`
   (records the original path in `backup.info`; an existing backup is never overwritten; searches
   `/system/priv-app/Phonesky*/`, `/system/app/Phonesky.apk`, `/system/app/Vending.apk` and
   `/data/app/com.android.vending-*.apk`)
3. Uninstalls the current Play Store and wipes its data (`/data/app/com.android.vending-*`,
   `/data/data/com.android.vending`, dalvik-cache entries)
4. Deletes the stock APK (`/system/priv-app/Phonesky*` on Android 4.4+, `/system/app/Phonesky.apk`
   or `Vending.apk` on older versions, including `.odex` files) and copies the selected APK into
   place (`root:root 644`)
5. Fixes the SELinux context with `restorecon` (fallback `chcon u:object_r:system_file:s0`)
6. Syncs and reboots

The full script output is shown in the app, so a failure (e.g. `/system` stays read-only or
runs out of space) is visible before anything is rebooted.

## Restore

After at least one root install, tap **Restore original Play Store** (enabled once
`/sdcard/LyanoPatchInstaller/backup/Phonesky.apk` exists) and confirm. A root script:

1. Remounts `/system` read-write
2. Verifies the backup exists
3. Uninstalls the patched Play Store and wipes its data
4. Copies the backup back to its original path from `backup.info` (or
   `/system/priv-app/Phonesky/Phonesky.apk` / `/system/app/Phonesky.apk` as a fallback),
   `root:root 644`
5. Fixes the SELinux context, syncs and reboots

The backup stays on `/sdcard` until you delete it yourself, so you can switch back and forth.

## No-root method

Choose **No root — install as second store**. The app writes the renamed clone of the selected
build to `Download/LyanoPlayStore-<version>-clone.apk` and opens the system package installer.
Tap **Install**, wait, and a second Play Store appears next to the original one.

The clones are prebuilt in `assets/clone-<version>.apk`. Compared to the original APKs they:

- use the package name `com.lyano.playstore.patch` instead of `com.android.vending`
- declare renamed permissions (e.g. `com.lyano.playstore.patch.BILLING`) so there is no
  `INSTALL_FAILED_DUPLICATE_PERMISSION` clash with the real store
- expose renamed content-provider authorities (`com.lyano.playstore.patch.finsky.*`)
- are re-signed with a debug key (the original signature cannot be reused)
- all share `versionCode 999000000`, so one build can replace another

Limitations of the no-root install:

- The clone is a normal app, so it lacks the privileged `INSTALL_PACKAGES` permission. Browsing,
  searching and library features work, but downloading/updating apps will likely fail.
- Google services may reject or restrict a re-signed, renamed client.
- Both launchers show the Play Store icon; the clone is labelled **Play Store**.

## Bundled Play Store builds

The APKs in `assets/` are Google Play Store clients patched by the
[Android Play Store Revival (Lyano Market)](https://market.lyano.ovh/) project (formerly
Android Market Reborn). They are not the stock Google-signed clients. All credit for the patched
store goes to Lyano; this repository only automates installing one of them.

| Version  | Size    | Min Android | Era            | Notes                    |
|----------|---------|-------------|----------------|--------------------------|
| 5.12.10  | ~14.9MB | 2.3 (API 9) | late 2015      | Newest, default          |
| 4.4.22   | ~6MB    | 2.2 (API 8) | 2013           | Older client             |
| 3.4.7    | ~3.7MB  | 2.2 (API 8) | 2011–2012      | Oldest / lightest client |

The table shows the minimum Android version of each bundled Play Store build, which the app also
displays next to every build. The helper itself needs Android 5.0+ for the standard build, or
Android 2.2+ for the `-android2` build.

## Requirements

- Standard build: Android 5.0+ (API 21); tested against Android 5.1.1 (Galaxy S6 edge / Galaxy A3)
- Android 2 build: Android 2.2+ (API 8); not runtime-tested on a physical Android 2.x device
- Root with a working `su` **only** for the root method and restore
- Writable `/sdcard` for the backup and (no-root) clone APK
- Enough free space on `/system` for the selected APK (root method)
- Recommended: a TWRP backup of `/system` before using the root method

## Usage

1. Install `LyanoPatchInstaller-V2.apk` on Android 5.0+, or
   `LyanoPatchInstaller-V2-android2.apk` on Android 2.2+ (enable "Unknown sources" or use
   `adb install -r <apk>`)
2. Open **LyanoPatchInstaller V2**
3. Choose **Root install** or **No-root install**
4. Select the patched build (each line shows its minimum Android version and era)
5. Tap the button
   - Root: grant the root prompt, wait for the log to finish, the device reboots (first boot takes
     a while while the new APK is optimized). The stock Play Store is backed up automatically
     before it is replaced.
   - No root: confirm **Install** in the system installer; no reboot needed
6. To go back, tap **Restore original Play Store** and confirm

The helper app is debug-signed and standalone; it can be uninstalled afterwards. The backup lives
in `/sdcard/LyanoPatchInstaller/backup/` and survives uninstalling the helper.

## Build

Built without Gradle, using the Android SDK build tools directly:

```bash
# edit SDK paths at the top of build.sh if needed
bash make-clones.sh     # builds + signs assets/clone-<version>.apk for all three builds
./build.sh              # packages the helper app -> LyanoPatchInstaller-V2.apk (Android 5.0+)
MIN_SDK=8 OUT=LyanoPatchInstaller-V2-android2.apk ./build.sh   # Android 2.2+ build
```

`build.sh` runs `aapt2 compile res/` → `aapt2 link` (generates `R.java`) → `javac` → `d8` → zips
`classes.dex` → `zipalign` → `apksigner`.
`MIN_SDK` (default 21) can override the minimum Android version and `OUT` the output filename.
`make-clones.sh` uses `tools/axml_patch.py`, which binary-patches `AndroidManifest.xml` inside the
APK (package name, versionCode, permissions, provider authorities, component names) without
rebuilding resources, then re-signs with the local debug keystore.
`python tools/make_icon.py` regenerates the launcher icons (pure Python, no image libraries).

## Notes / disclaimer

- The root method modifies `/system` and wipes Play Store data (accounts themselves live in GMS
  and are unaffected, but the store starts fresh).
- The automatic backup is made on the first root install and kept; **Restore original Play Store**
  puts it back. If you never ran a root install there is no backup to restore.
- Unofficial and not affiliated with Google or Lyano. Use at your own risk; you are responsible
  for backing up your device.
- A newer Play Store may later self-update into `/data/app`; that is normal and does not remove
  the system install.
