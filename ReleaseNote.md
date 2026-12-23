# Release notes

## 1.0.0 (2026-12-23)

### Breaking changes

- minSdk is now 29 (Android 10) for all libraries.
- `ui`: resources are now in `fr.coppernic.lib.utils.ui.R` (was `fr.coppernic.lib.utils.R`, shared with `core`).
- `rx`: `BaseServiceManager<T>` and the emitter helpers `success` / `next` now require a non-null type
  (`T : Any`). RxJava never accepted null values.
- Libraries are published on the Coppernic Nexus (`com.github.Coppernic.AndroidUtils:<module>:<version>`),
  with sources and javadoc jars.
  JCenter / Bintray artifacts `fr.coppernic.lib.android-utils:*` are no longer published.
- Libraries are compiled with Kotlin 2.0: Kotlin apps need Kotlin 1.9 or later to compile against them.
- Dependencies that are part of the public API are now published with the `compile` scope: `install` exposes
  `core`, `core` and `rx` expose `slf4j-api`, `rx` exposes RxJava 2.

- Treessence is no longer a dependency. `core` adds `fr.coppernic.lib.utils.debug.DebugInfo` for the method name and
  thread information it provided. Apps that used Treessence through these libraries must add it themselves.
- Timber 5.0.1 (was 4.7.1).

### Fixes

- `PackageManagerHelper.installPackage` / `uninstallPackage` crashed in apps targeting Android 12+
  (`PendingIntent` without mutability flag). The status `PendingIntent` is now mutable and explicit, and the receiver
  is registered as not exported, as Android 14 requires. Checked on an Access-ER (Android 14).

### Behaviour changes

When Android returns `null` where a value was expected, these methods now return their usual fallback value instead
of throwing a `NullPointerException`:

- `AppHelper.getPackageUid` returns `0`
- `AppHelper.getAppVersionName` returns `""`
- `AppHelper.getAppSignatures` returns an empty list
- `PackageManagerHelper` reports an empty package name to `PackageObserver`
- Deprecated Android APIs replaced: `AppHelper.getAppSignatures` (`GET_SIGNING_CERTIFICATES`; returns the same
  certificates as `GET_SIGNATURES`, including the original certificate after a key rotation; checked on device),
  `AppHelper.getAppVersionCode` (`longVersionCode`, same value), `NetHelper.isConnected` (default network
  capabilities; a suspended network still counts as not connected), `ResultParcelable` (typed `readSerializable` on
  Android 14+; Android 13 keeps the deprecated call because of a platform bug). A parcel without a `RESULT` now throws
  `IllegalArgumentException` instead of `NullPointerException`.
- Code paths for Android versions below 10 are removed. On `install`, `PackageManagerHelper` no longer looks up the
  hidden `PackageManager.installPackage` / `deletePackage` methods in its constructor; the `flags` and
  `installerPackageName` parameters were already ignored since Android 7 and still are.

### Build

- Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin 2.0.21, JDK 17. Libraries keep Java 8 bytecode.
- compileSdk 36; sample apps target SDK 36.
- Dependency versions in `gradle/libs.versions.toml`, updated to current releases.
