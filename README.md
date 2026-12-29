<div align="center">

<img src="docs/assets/banner.png" alt="VictorSignal — Part of the Victorious Framework fleet" width="1280" />

# VictorSignal

**Network intelligence for Android: it watches and diagnoses your connection.**

Works on its own; fleet integration (droidcommand-AI) is optional

<p>
  <img src="https://img.shields.io/badge/Version-0.4.0%20source-00E5FF?style=flat-square&labelColor=0B0F1A" alt="Version: 0.4.0 source" />
  <img src="https://img.shields.io/badge/Platform-Android%208%2B-00E5FF?style=flat-square&labelColor=0B0F1A" alt="Platform: Android 8+" />
  <a href="https://victorious-framework.pages.dev"><img src="https://img.shields.io/badge/Fleet-Victorious_Framework-FF2BD6?style=flat-square&labelColor=0B0F1A" alt="Victorious Framework fleet" /></a>
</p>

</div>

## What it is

VictorSignal watches your phone's network connection and helps you work out what is wrong with it. It reads Wi-Fi and cellular state, runs checks you start, and keeps an optional local history. It does **not** boost radio signals and it does **not** force the cellular modem to reset.

## Status

- [Certain] Version 0.4.0 (`com.victorious.victorsignal`, minSdk 26, targetSdk 35) is a **source-first development candidate**. This is a private repo, there is no release, and no APK is published.
- [Certain] CI is set up to run the Java policy tests, the Android debug build and lint, and to upload a debug APK. Check the Actions tab for the current result; this README does not claim one.
- [Certain] Nothing has been tested on a real phone: installing, the foreground service, and real modem readings are all unverified. See [docs/DEVICE-TESTS.md](docs/DEVICE-TESTS.md) for the acceptance tests and [docs/ROADMAP.md](docs/ROADMAP.md) for what is left.

## VictorSignal Shield

Open Cellular → Shield to review 2G monitoring prerequisites, app and channel notification settings, and Android protection guidance. Refresh after changing service state. Use Audit cells and reported bands to see the available baseband version and cached registered LTE/NR cell bands across SIMs on Android 11+ with precise location access. Check chipset and Shizuku shows Android chipset hints and existing service access without requesting privileges. Check per-SIM radio policies shows the reported data network type and, on Android 13+ with carrier or privileged access, separate LTE and NR entries for modem support, user policy and carrier policy. Direct root diagnostics remain separate. Band control remains unverified. A running monitor does not verify a fresh reading or rule out an attack. See the [implementation plan and Fleet Guide entry](docs/SHIELD.md).

## Features (in the source)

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


## Docs

[Privileged recovery](docs/PRIVILEGED-RECOVERY.md) · [Cellular history](docs/CELLULAR-HISTORY.md) · [Cellular security](docs/CELLULAR-SECURITY.md) · [Performance tests](docs/PERFORMANCE.md) · [Device tests](docs/DEVICE-TESTS.md) · [Roadmap](docs/ROADMAP.md) · [Architecture](ARCHITECTURE.md)

## Tests and limits

The CI includes 11 recovery policy assertions, six quality statistics assertions eight manual-recovery guard assertions 15 performance assertions and 24 signal policy assertions. Consult GitHub Actions for actual test/build status. Android compilation, lint, install, foreground service behavior and real modem readings have not been verified in the source-generation environment. No APK is bundled. See `docs/ROADMAP.md` for remaining work and `docs/DEVICE-TESTS.md` for acceptance tests.


## License and credits

[Certain] No license file is in the repo yet. Choose and add one before any public release. VictorSignal is an independent implementation using public Android APIs. No SignalSense or Connection Stabilizer Booster source was copied, and no third-party branding or assets are used.

## Part of the Victorious fleet

Built by Victorious (Team Victorious). See the [fleet roster](https://github.com/Victorious93/victorious-fleet), live status in [fleet-manifest](https://github.com/Victorious93/fleet-manifest), and the [Victorious Framework site](https://victorious-framework.pages.dev).
