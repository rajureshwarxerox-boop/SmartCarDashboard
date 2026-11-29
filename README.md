# Smart Car Dashboard — prototype source

This is an Android Studio Kotlin starter project (landscape dashboard UI, automatic media-session metadata/transport controls, and launch buttons for Mappls and Google Maps).

## Build
1. Open this folder in Android Studio (Ladybug or newer) with JDK 17/21.
2. Let Gradle sync and install the Android SDK Platform 35 if prompted.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the debug APK on the head unit for testing.

## Permissions and behavior
- On first launch, grant **Notification access** to enable active media-session detection. Android controls this permission.
- Media detection reads the active media session's title/artist/package and sends play/pause/next/previous through its transport controls. Apps must expose a compatible media session; behavior varies by player.
- Mappls and Google Maps are opened as separate navigation apps. Android does not let a normal third-party launcher embed another app's live screen inside its own widget. This prototype therefore does not claim to show an embedded live map.

## What is still needed for the requested full version
- To render a true live map *inside* the dashboard, integrate Mappls Maps SDK and Google Maps SDK (each requires the developer's own API key and compliance with the provider's terms). Then implement a map-provider setting. A third-party app cannot reliably detect every time the user manually switches to another navigation app unless it uses additional special access; this prototype deliberately avoids an accessibility-service workaround.
- GPS speed needs runtime location permission and a location update implementation; this first prototype shows a placeholder.
- Test on the actual Android head unit. The project targets Android 8.0+ (API 26) and compile/target SDK 35.

This is a source-code prototype, not a signed release APK. Google Play Protect results cannot be guaranteed; use a release signing key and test the final built APK with Play Protect before distribution.
