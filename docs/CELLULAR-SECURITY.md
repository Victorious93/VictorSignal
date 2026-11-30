# Cellular security / IMSI-catcher awareness

Open Cellular → Cellular security. Optional alerts are independent of signal history; they use cached per-SIM data radio type from the foreground monitor (API 28+, phone-state permission). Two observed 2G samples at least 15 seconds apart trigger an exposure advisory, with a distinct label for an observed LTE/NR-to-2G transition. One notification per continuous episode, with a ten-minute per-subscription cooldown within the running service. Missing readings, service restart, and gaps reduce visibility. These indicators are neither proof of an attack nor proof of safety.

The on-demand cell inventory requires precise location permission and may require enabled device location. It displays device-reported aggregate counts and cached reading age; does not retain or export tower identities, GPS, IMSI, IMEI, subscriber numbers, or raw signaling. It may not expose all neighboring cells. There is no external upload.

Prevention: disable 2G per SIM using Android settings if supported (consider coverage loss); on compatible Android 16 devices enable mobile network security notifications. System notifications can report unencrypted connections or identifier disclosures; this app does not claim access to those privileged events. Keep firmware and security updates current. End-to-end encrypted communications protect content but do not hide cellular identifiers. No automatic radio shutdown, carrier change or modification of emergency service settings.

Rooted mode: explicit root prompt checks UID and existence/readability of /dev/diag only; no device opening, logging or writes. A positive check is not a verified capture backend. Investigate compatible modem-specific diagnostic tooling and a restricted, local-only event adapter in a future PR; root alone and ADB-backed Shizuku do not guarantee modem access. SnoopSnitch (GPL-3.0, supported rooted Qualcomm devices) and ICdetector (rootless anomaly auditing) are references only; no copied source, bundled dependency or verified integration. Evaluate EFF Rayhunter as an optional independent sensor with a documented event interface and consent. No automatic protective actions based on heuristics.

References:
- https://source.android.com/docs/security/features/cellular-security/mobile-network-security
- https://source.android.com/docs/security/features/cellular-security/disable-2g
- https://developer.android.com/reference/android/telephony/TelephonyManager
- https://github.com/srlabs/snoopsnitch
- https://github.com/Alexisgordr/ICdetector
- https://github.com/EFForg/rayhunter

Acceptance tests pending: permission denial and revocation, SIM removal/swap, 2G availability/downgrade, no SIM, LTE/NR-only normal operation, false positives during travel, monitor opt-out/stop, root denied, absent/readable diagnostic node, no diagnostic device opens or writes, no data uploads, and notification controls. Use synthetic observations or authorized lab testing, not interference with public networks.
