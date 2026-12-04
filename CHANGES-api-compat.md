# API level compatibility (minSdk 24)

## What changed
- ClipDescription.getExtras exists only from API 26. ClipTextOffer, ClipImageOffer and OtpClipSource read it without a version check, so on Android 7.0 and 7.1 the call fails with NoSuchMethodError. They now call ClipTransfer.isSensitive, which checks SDK_INT >= O before reading the extras (on older versions nothing is marked sensitive, because the flag cannot be set there either).
- ClipTransfer.acceptable uses the same function; the three private SENSITIVE constants in ime were removed.

## Checked and already safe
- Every other use of an API above 24 that was found is guarded by SDK_INT or @RequiresApi: VibrationEffect, ImageDecoder, AnimatedImageDrawable, RenderEffect, BiometricPrompt, inline autofill, NotificationChannel, WindowInsets.Type, system gesture exclusion, switchInputMethod, ClipDescription.timestamp, the new haptic constants, registerReceiver flags.
- The Customize extras code (hold-to-compare, typing card, motion switch) uses only Compose and existing controller APIs.

## Not done
- No Android SDK here, so Android Lint (NewApi) was not run; the search was done by reading the code for known API-level additions. Run ./gradlew lint on the modules to confirm.
- Dependency minSdk values were not checked (no network).

## Android 7 to 17 review (sources: developer.android.com behavior changes for 15, 16 and 17, the 16 KB page size guide, ML Kit release notes)

### Fixed
- System bar icons on the three stand-alone screens (ClipEditActivity, MacroRenameActivity, TranslateTextActivity). Android 15 forces edge-to-edge for targetSdk 35 and up and Android 16 removed the opt-out, while older versions fit the content inside the bars, so these screens looked different across versions and light themes (Daylight, Paper) could get light icons on a light background. ApplyPaletteBars (ime/PaletteSystemBars.kt) now turns edge-to-edge on for every version, picks dark or light icons from the theme background (darkBarIconsOn, tested against all four built-in themes) and paints the window background. The screens already used systemBarsPadding, imePadding and adjustResize, which is the supported combination from API 24.

### Checked, no change needed
- Android 15 hides OTP codes from notification listeners that are not trusted. No code can change that; the existing hint (typing_otp_notifications_hint) already says so and the clipboard route works.
- Android 17 SMS OTP delay: the app declares no SMS permission.
- Android 16 predictive back: BackHandler is used, onBackPressed is not overridden, and enableOnBackInvokedCallback is already true.
- Android 16 orientation and resizability: no screenOrientation or resizeableActivity in any manifest.
- Android 17 reflection limits (static final fields, MessageQueue): no reflection in the code.
- Android 17 local network permission, ECH and certificate transparency: the only network use is the translate client over HTTPS; there is no cleartext traffic and no local network access.
- Android 14 receiver flags: the only registerReceiver calls pass RECEIVER_NOT_EXPORTED on 33 and up.
- Android 12 sensor rate cap: ShakeController uses SENSOR_DELAY_GAME, under the cap.
- Android 11 package visibility: no queries, no installed package listing.
- No native code in the project; only the ML Kit libraries carry .so files.

### Not done
- 16 KB page size (Google Play requirement from 1 February 2027 for updates): the ML Kit translate (17.0.3) and language-id (17.0.0) versions in libs.versions.toml are the latest listed in the ML Kit release notes, so there is nothing to bump. Whether their arm64 libraries are 16 KB aligned could not be checked here. Build the release APK and run zipalign -c -P 16 4 on it.
- Android 16 elegantTextHeight is ignored for targetSdk 36 and up, which changes line height of Arabic text in View-based text; the screens use Compose text and were not checked.
- Android 17 Bitmap memory cap (1.5 x screen width x height x 4 bytes for Bitmaps and Icons together): wallpaper stills are decoded to screen width and imports are capped at 1280 px, but the total in a running session was not measured.
- Nothing here was built or run on a device or emulator.
