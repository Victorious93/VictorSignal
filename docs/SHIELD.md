# VictorSignal Shield and radio controls

## Fleet Guide entry

Open Cellular → Shield. Enable 2G checks if desired, grant phone access and start monitoring on Home. Return to Shield and review Network alerts. A blocked channel can suppress advisories even when monitoring runs. Use Review alert notifications to open Android's relevant settings. Precise location is only for the optional cell audit. The dashboard does not require root, collect new identifiers or change radio settings.

Android controls 2G protection and modem warnings. Review each SIM and the security settings on compatible devices. A coverage change can trigger an advisory. No alert does not establish safety.

## Acceptance checks before release

- On Android 8, confirm the Android 9 minimum for 2G checks. On a Wi-Fi tablet, verify telephony is unavailable.
- Toggle checks off and on, deny phone permission, then grant it. Start and stop monitoring and refresh. Verify stopped and missing permissions are visible.
- Before first start, review app notifications. On Android 13+ deny notifications. Grant again, block only Network alerts, then reopen it. Verify the displayed state on each return. Test missing OEM settings activities.
- On Android 16 with and without vendor support, verify system protections remain unverified. Test no SIM, dual SIM, roaming, stale samples and screen-off monitoring.

## Planned work in one APK

1. **Monitor and Shield** — retain existing per-SIM downgrade rules. Add last reading age, missing data, 3G transitions and reasoned advisories for combined registration, carrier, tracking area, signal, reselection and neighbor changes where available. Test ordinary roaming and outages as negative cases. Distinguish system events from app inferences. Never label a tower malicious from a heuristic.
2. **Privacy** — optional encrypted local history, familiar cell inventory and coverage maps with expiry, delete and redacted export. Keep raw subscriber identifiers out. Evaluate SIM/eSIM changes, suspicious SMS metadata only where permitted, roaming, DNS, VPN loss, Wi-Fi impersonation, firmware status and a privacy audit.
3. **Control** — inventory modem, firmware, SIM scope and actual read/write capabilities. Distinguish observed, supported, selected and verified bands. Prioritize Qualcomm and MediaTek, then evaluate other vendors. Root, VictorRoot and ShizukuV grants do not establish compatibility.
4. **Recovery before writes** — require tested original-state capture, offline restore instructions, timed rollback, loss-of-service handling and readback per device build. Reject empty selections, incompatible NSA anchors and unsupported combinations. Block changes during calls or unknown call state. Preserve emergency access. Require local confirmation, never reapply at boot or act on an anomaly automatically.
5. **Band manager** — individual LTE and NR toggles, multiple selections, automatic mode, LTE/NR preferences, SA/NSA and saved profiles. Separately evaluate legacy bands, cell locks, operator selection, aggregation, VoLTE, Wi-Fi calling and radio restart. No universal support claim.
6. **Lab** — consent and data budgets for speed, latency, jitter and stability comparisons. Offer gaming, speed, battery, rural, indoor, hotspot, travel and custom profiles. Explain bands through Academy. Evaluate read-only Qualcomm diagnostics and Rayhunter via VictorBridge only after compatibility and licensing review.
7. **Optional fleet** — authenticated opt-in summaries to VictorLaunch, paired observation comparison through VictorLinux and local explanations via Droidcommand-AI and VictorRoute. No raw cell IDs, locations or subscriber identifiers in summaries. No remote radio writes. Keep all core functions standalone.

Victorious <Victorious93@users.noreply.github.com>
