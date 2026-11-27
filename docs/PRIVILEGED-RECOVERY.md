# Manual privileged Wi-Fi recovery (0.2.0 candidate)

Open Home → Privileged Wi-Fi recovery. Connect a compatible running Shizuku/Sui instance or explicitly check root capabilities (may display a superuser prompt).

The app checks the UID and actual `cmd wifi help` before attempting a fixed command. ADB-backed Shizuku can request a Wi-Fi scan where advertised; Wi-Fi subsystem restart requires UID 0 and `trigger-recovery` support. The restart requires confirmation, an idle or known absent phone-call state, Wi-Fi enabled, no visible active VPN, no tethering/critical connection as confirmed by the user, and a five-minute cooldown. It never changes the default route or toggles airplane mode. No background or automatic privileged commands run. A successful shell exit means only a request was accepted, not that Wi-Fi recovered. Check Android validation after the operation.

Root approval prompts, binder timeouts, OEM command availability, ShizukuV compatibility, concurrent call transitions, emergency states, hidden VPNs and hotspot detection require physical testing. The app cannot guarantee that an active call or hotspot is detected on all devices; do not restart Wi-Fi during calls, emergency use or tethering. A failed attempt also consumes the cooldown.

Tests: unrooted, root denied/granted, shell/root-backed Shizuku, stopped service, permission revoked, app backgrounding, unsupported commands, two SIMs and active call, VPN, disabled Wi-Fi, cooldown, accepted command but failed network validation. No device validation performed yet.

References: Android 14 WifiShellCommand and official Shizuku API 13.1.5 documentation. This uses official Shizuku SDK, not a verified ShizukuV-specific API.
