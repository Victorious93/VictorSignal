# CLAUDE.md — VictorSignal

Notes for AI coding agents working in this repository. Read [ARCHITECTURE.md](ARCHITECTURE.md) for the code map,
[docs/ROADMAP.md](docs/ROADMAP.md) for remaining work and [docs/DEVICE-TESTS.md](docs/DEVICE-TESTS.md) for the
acceptance tests.

## What this app is

Network diagnostics for Android. Package id `com.victorious.victorsignal`, version `0.4.0`, Java (no Kotlin),
`minSdk 26`, `targetSdk 35`. It **observes** connections and runs opt-in HTTPS checks. It does not boost signal,
switch networks, run a VPN or reset the modem. It has not been tested on a real phone: CI is the only evidence.

## Hard rules

1. **Say what is measured, never more.** HTTPS response time is not ping, link capacity is not a speed test,
   failed HTTPS checks are not packet loss, and the cellular-security screen gives *indicators*, not verified
   IMSI-catcher detection. Keep user-facing text this precise.
2. **Root and Shizuku stay fenced.** Privileged work goes only through `WifiCommands`, which runs a fixed list of
   commands (`id -u`, `cmd wifi help`, `cmd wifi start-scan`, `cmd wifi trigger-recovery`, a read-only
   `/dev/diag` existence probe). Never add a command that takes caller text, and never add a general shell bridge.
   A new privileged command needs the owner's OK and a guard in `RecoveryGate`/`RecoveryPolicy` with tests.
3. **Wi-Fi restart stays gated.** `RecoveryGate` blocks it during calls or unknown call state, with Wi-Fi off, with a
   VPN up, without the user confirming no tethering, and inside a five-minute cooldown. Do not loosen these.
4. **Active network checks are off by default** and follow the active network, VPN included. Never route around a
   VPN.
5. **No location storage.** Wi-Fi scans need precise location permission; the app must not save GPS positions.
   History stores no SSIDs, cell IDs or positions; keep it that way unless the owner asks.
6. **Fleet integrations are proposals only** (see the Fleet contracts section of docs/ROADMAP.md). Do not add one
   without the owner asking, and never use guessed package names or undocumented intents.
7. No releases, tags, F-Droid listing or deploys without the owner's say-so.

## Build and test

```sh
bash tests/run.sh                               # plain-Java policy tests, needs only a JDK 17
gradle --no-daemon :app:assembleDebug :app:lintDebug   # Gradle 8.9 + Android SDK 35
```

There is **no Gradle wrapper** in the repo on purpose; use an installed Gradle 8.9. `tests/run.sh` compiles each
`*Policy`/`*Math`/`*Stats`/`RecoveryGate` class with its test in `tests/` and runs them with plain `java`. Put new
decision logic in such dependency-free classes so it can be tested the same way, and add the pair to `run.sh`.

## Known gaps (2026-12-12)

- **Debug signing is fixed as of 2026-12-13.** `app/debug.keystore` (password `android`) signs every debug
  build, so a new CI APK installs over the last one. APKs built before that change used a throwaway key, so moving
  from one of those needs one last uninstall. The key is for debug only; release signing is still unset.
- **No licence file.** The README says to pick one before public distribution.
- `tests/run.sh` covers the policy classes only. Android code (services, samplers, activities) has no tests.

---
*Victorious Framework*

## Standing documentation rule

Whenever you add a feature, add new code, or merge a PR that changes behavior in this repo, you MUST:

1. Update this repo's README to mirror the change, so a reader knows what the project does now.
2. Record the change for the Fleet Guide handbook (the offline fleet to-do manual maintained by the Fleet Guide bot), so the handbook stays current.

Shared fleet standard: [victorious-fleet CLAUDE.md](https://github.com/Victorious93/victorious-fleet/blob/main/CLAUDE.md) and [fleet-manifest ROADMAP.md](https://github.com/Victorious93/fleet-manifest/blob/main/ROADMAP.md).
