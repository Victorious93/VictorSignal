# Remaining implementation and integration

## Release gate

Build with CI, resolve compile/lint issues, install on API 26/28/29/33/35/36 and at least two modem vendors; verify physical dual-SIM, VPN, screen-off monitoring, notification denial, Doze and service stop. Add instrumentation tests, stable release signing, privacy metadata and F-Droid packaging. No F-Droid listing until a verified APK and signing identity exist.

## Network management

- Add real signal/quality time series, charting, availability and probe success ratios (do not label HTTPS failures packet loss), measured upload/download tests with explicit consent and data budgets, jitter measurement and configurable endpoints.
- Add Wi-Fi channel occupancy, neighboring cell identities/bands where supported, optional local coverage maps with consent and deletion, cell handoff alerts, call-state awareness, and supported 5G SA/NSA reporting.
- Add explicit per-app network request/release, then separately test system-wide controls on privileged devices. Never silently route around VPN lockdown. For each root or Shizuku operation verify capabilities, use a fixed command/API allowlist, require opt-in, define cooldown and rollback, preserve calls and emergency access. Show unsupported devices and permission states. Do not assume root can lock bands.
- Add safe network recovery escalation: recheck Android validation, bounded app-level reconnect, offer system panel, then optional privileged reset only with explicit policy. Suspend invasive changes during calls and respect airplane mode, data limits and user-selected SIM.
- Add widgets, adaptive modes, boot handling compliant with Android foreground service limits, export JSON, and encrypted optional backups.

## Fleet contracts (proposed, not implemented)

Inspect current repository manifests, API contracts and signing identities before any integration. Do not use undocumented intents or guessed package names.

- DroidCommand-AI: typed read-only status and diagnostics, separate approved recovery operation, request IDs, local audit records, capability negotiation. No unrestricted shell endpoint.
- Victorious Mesh: exchange VPN state and diagnostics; keep VPN ownership with Mesh; respect lockdown and DNS policy.
- VictorTether: hotspot and upstream health metrics through explicit authenticated API; distinguish phone and tethered-client metrics.
- VictorLinux: paired, authenticated, opt-in fleet telemetry; per-device control policy and offline queues; avoid transmitting SSIDs or cell IDs by default.
- VictorSuite: structured diagnostics CLI through authenticated broker; no arbitrary root bridge.
- ShizukuV: negotiate actual permissions and API versions; capability probes with safe failure handling.
- Victorious Browser/Academy: expose user-invoked troubleshooting and tutorials only.
- Victorious F-Droid: publish only after signing and CI/physical device verification; update catalog and index, verify installation and upgrade from prior versions.


## Shield and band management

Follow [the staged plan](SHIELD.md) for Monitor, Shield, Control and Lab within one APK. The first change exposes local alert readiness. Explicitly verify modem support and recovery on hardware before enabling individual LTE or NR band changes. VictorLaunch remains optional.
