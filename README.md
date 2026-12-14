# VictorSignal

**Victorious Framework · Network intelligence for Android**

Version 0.4.0 is a source-first development candidate. It observes and diagnoses connections, and can retry opt-in HTTPS checks. It does not amplify radio signals or forcibly reset the cellular modem.

## Implemented in source

- Optional manual root/Shizuku Wi-Fi scan and root-only subsystem restart where the OS advertises the command. See [privileged recovery](docs/PRIVILEGED-RECOVERY.md) for guardrails and device-test limits.
- Dark six-screen UI: Home, Cellular, Wi-Fi, Tools, History, Settings.
- Default network transport, Android validation, captive-portal and metered status, DNS, routes, MTU, estimated link capacity and device-wide traffic rates.
- Optional local per-subscription signal history, separate LTE/NR RSRP graphs, and weak/unstable signal alerts. See [cellular history](docs/CELLULAR-HISTORY.md).
- Opt-in 2G exposure/downgrade alerts, passive cell inventory audit, Android protection settings and read-only root diagnostic capability checks. See [cellular security](docs/CELLULAR-SECURITY.md). These are indicators, not verified IMSI-catcher detection.
- Active SIM inventory and available LTE/NR signal metrics on supported devices (signal readings require API 28+, detailed LTE/NR readings API 29+).
- On-demand Wi-Fi scanning with cached-results age and scan throttling feedback.
- User-started foreground monitoring with a visible notification, stop action, network-change alerts and opt-in HTTPS HEAD keep-alive; all probes follow the active network (including VPN). No competing VPN.
- Three interval profiles; bounded retries and recovery alerts. This version retries requests, not modem reconnection.
- On-demand HTTPS performance tests: five-response timing series, bounded GET downloads and POST uploads to user-selected endpoints. See [performance tests](docs/PERFORMANCE.md).
- Manual HTTPS response timing, DNS lookup and TCP port 443 reachability. HTTPS response time is not ICMP ping; link capacity is not a speed test.
- Passive comparison of Android-visible network candidates; no switching or VPN bypass.
- Recent history chart and sample validation ratio, HTTPS success ratio, median and P95 response timings (not uptime or packet loss).
- SQLite history (10,000 latest records), CSV export and deletion; Quick Settings launcher.
- Android CI workflow and dependency-free recovery policy tests.

## Build

Install JDK 17, Android SDK platform 35/build-tools 35.0.0 and Gradle 8.9. Set `ANDROID_HOME` to the SDK directory (or create `local.properties` with `sdk.dir=/absolute/path`). Open this folder in Android Studio or run:

```sh
bash tests/run.sh
gradle --no-daemon :app:assembleDebug :app:lintDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.
The project intentionally does not include an unverified Gradle wrapper binary. Use installed Gradle 8.9 or generate the wrapper with `gradle wrapper --gradle-version 8.9`.

GitHub Actions runs these commands and uploads a debug APK on success. Debug builds are signed with the project-owned debug key in `app/debug.keystore` so updates install in place; no release key is included. For a stable release, configure a dedicated release keystore and verify signatures before distribution.

## Usage

1. Start passive monitoring from Home. Grant notification permission for visible alerts.
2. In Settings, optionally enable HTTPS keep-alive and retry alerts. Default endpoint is Google's connectivity check; set a trusted HTTPS endpoint that accepts HEAD requests. External endpoints can see request metadata and IP; active checks are off by default.
3. Open Cellular and grant phone permission; available fields depend on Android, modem, carrier and SIM. Open Wi-Fi and grant precise location permission and enable device location services to scan. No GPS location is saved.
4. Tools provides manual diagnostics. History shows recent samples and supports local CSV export or deletion. Stop monitoring from the app or notification.

## Verification and limits

The CI includes 11 recovery policy assertions, six quality statistics assertions eight manual-recovery guard assertions 15 performance assertions and 24 signal policy assertions. Consult GitHub Actions for actual test/build status. Android compilation, lint, install, foreground service behavior and real modem readings have not been verified in the source-generation environment. No APK is bundled. See `docs/ROADMAP.md` for remaining work and `docs/DEVICE-TESTS.md` for acceptance tests.

## Attribution

Victorious. Independent implementation using Android public APIs; no SignalSense or Connection Stabilizer Booster source copied. No third-party app branding/assets. Choose and add a repository license before public distribution.
