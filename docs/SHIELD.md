# VictorSignal Shield and radio controls

## Fleet Guide entry

Open Cellular → Shield. Enable 2G checks if desired, grant phone access and start monitoring on Home. Return to Shield and review Network alerts. A blocked channel can suppress advisories even when monitoring runs. Use Review alert notifications to open Android's relevant settings. Precise location is only for the optional cell audit. The dashboard does not require root, collect new identifiers or change radio settings.

Android controls 2G protection and modem warnings. Review each SIM and the security settings on compatible devices. A coverage change can trigger an advisory. No alert does not establish safety.

Use Audit cells and reported bands for a local snapshot. Baseband version may be missing. SIM radio readings are separate from the combined registered cell band list. Missing bands do not establish lack of support. No band settings are read back or changed.

Open Connection Guard → Check chipset and Shizuku for an on-demand snapshot. Android 12+ can provide the SoC vendor and model. Older or incomplete builds may show a hardware hint. A root-backed Shizuku service does not establish direct root access. Neither chipset nor privilege identifies a verified modem control interface.

Choose Check per-SIM radio policies to inspect each visible active SIM. Phone state permission is required. Most installs will show a data radio and a restricted policy message. A Shizuku grant alone does not grant the app carrier privileges. On eligible Android 13+ builds, listed or absent refers only to the LTE or NR flag in that row. A zero mask stays unknown. The results are transient and cannot be used to restore modem settings.

## Acceptance checks before release

- Compare Android 10 and 11+ with location denied and granted. Verify missing timestamps stay unknown, neighbors are excluded from the band list and dual-SIM bands are never assigned to a specific subscription.
- Run the compatibility check without phone or location access. Repeat with Shizuku stopped, denied, running as shell and running as root. Confirm no permission prompt, radio operation or direct root invocation. Repeat after switching service modes.
- Check no SIM, denied permission, dual SIM with different privileges and SIM removal during a read. Verify a failed row does not hide the other SIM. On Android 12 and earlier verify the version guidance. Confirm no location, root or write prompt.
- On Android 8, confirm the Android 9 minimum for 2G checks. On a Wi-Fi tablet, verify telephony is unavailable.
- Toggle checks off and on, deny phone permission, then grant it. Start and stop monitoring and refresh. Verify stopped and missing permissions are visible.
- Before first start, review app notifications. On Android 13+ deny notifications. Grant again, block only Network alerts, then reopen it. Verify the displayed state on each return. Test missing OEM settings activities.
- On Android 16 with and without vendor support, verify system protections remain unverified. Test no SIM, dual SIM, roaming, stale samples and screen-off monitoring.

## Connection Guard priorities (planned)

Connection Guard adds preventive controls to Shield. Keep passive alerts, diagnostics and privacy tools available without privileged access. The user should see why a change is proposed, which SIM it affects, what the modem accepted and how to undo it.

| Profile | Intended behavior |
| --- | --- |
| Standard | Observe network changes with normal mobility and no modem writes. |
| Enhanced | Guide users through native 2G protection and supported system warnings. Highlight unfamiliar observations. |
| Restricted | Let the user select permitted generations and individual LTE or NR bands where verified. Show exclusions and warn about lost coverage before applying. |
| Stationary | Offer tested channel or cell restrictions for a fixed location, with expiry and a way back to automatic selection. |
| Travel | Retain security advisories while allowing normal handovers. Preview removal of stationary restrictions and verify restoration. |

P0 delivery order

- [ ] Detect capabilities per SIM and firmware. Distinguish what Android reports from what the modem can enforce. Show unknown or unsupported controls explicitly.
- [ ] Verify restoration on a spare phone before enabling writes. Test service loss, app termination, reboot, missing privileges and SIM changes. Document independent recovery when automatic rollback fails.
- [ ] Implement band selection and generation restrictions. Separate the requested selection, modem readback and current serving cell. Flag mismatches and stale data. Never infer enforcement from a matching serving band alone.
- [ ] Add profiles and an optional change log with timestamps, duration, transitions, evidence and recovery outcomes. Keep security restrictions separate from performance presets. A benchmark must never silently relax restrictions.

A band restriction can exclude a frequency from ordinary service. It cannot prevent interference, authenticate a transmitter on an allowed frequency or guarantee uninterrupted service. A familiar cell is historical context only. Never promise app approval before registration. Show loss of ordinary service as a possible outcome.

## Planned work in one APK

1. **Monitor and Shield** — retain existing per-SIM downgrade rules. Add last reading age, missing data, 3G transitions and reasoned advisories for combined registration, carrier, tracking area, signal, reselection and neighbor changes where available. Test ordinary roaming and outages as negative cases. Distinguish system events from app inferences. Never label a tower malicious from a heuristic.
2. **Privacy** — optional encrypted local history, familiar cell inventory and coverage maps with expiry, delete and redacted export. Keep raw subscriber identifiers out. Evaluate SIM/eSIM changes, suspicious SMS metadata only where permitted, roaming, DNS, VPN loss, Wi-Fi impersonation, firmware status and a privacy audit.
3. **Control** — inventory modem, firmware, SIM scope and actual read/write capabilities. Distinguish observed, supported, selected and verified bands. Prioritize Qualcomm and MediaTek, then evaluate other vendors. Root, VictorRoot and ShizukuV grants do not establish compatibility.
4. **Recovery before writes** — require tested original-state capture, offline restore instructions, timed rollback, loss-of-service handling and readback per device build. Reject empty selections, incompatible NSA anchors and unsupported combinations. Block changes during calls or unknown call state. Preserve emergency access. Require local confirmation, never reapply at boot or act on an anomaly automatically.
5. **Band manager** — individual LTE and NR toggles, multiple selections, automatic mode, LTE/NR preferences, SA/NSA and saved profiles. Separately evaluate legacy bands, cell locks, operator selection, aggregation, VoLTE, Wi-Fi calling and radio restart. No universal support claim.
6. **Lab** — consent and data budgets for speed, latency, jitter and stability comparisons. Offer gaming, speed, battery, rural, indoor, hotspot, travel and custom profiles. Explain bands through Academy. Evaluate read-only Qualcomm diagnostics and Rayhunter via VictorBridge only after compatibility and licensing review.
7. **Optional fleet** — authenticated opt-in summaries to VictorLaunch, paired observation comparison through VictorLinux and local explanations via Droidcommand-AI and VictorRoute. No raw cell IDs, locations or subscriber identifiers in summaries. No remote radio writes. Keep all core functions standalone.

Victorious <Victorious93@users.noreply.github.com>
