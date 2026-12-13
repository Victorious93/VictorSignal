# Architecture — VictorSignal

Single `:app` module in Java, Android views, one AIDL interface. Dependencies: Shizuku API and provider 13.1.5.

```
app/src/main/java/com/victorious/victorsignal/
  MainActivity            Home: status, start/stop monitoring, links to the other screens
  MonitorService          user-started foreground service (specialUse): periodic samples, alerts, opt-in HTTPS keep-alive
  MonitorTile             Quick Settings tile that opens the app
  NetworkInspector        reads ConnectivityManager/LinkProperties: transport, validation, DNS, routes, MTU, capacity
  CellularSampler         TelephonyManager/SubscriptionManager: SIMs and LTE/NR signal readings
  Store                   SQLite history (latest 10,000 records), CSV export, delete
  HistoryGraph            simple chart view
  SignalHistoryActivity   per-subscription LTE/NR history and weak-signal alerts
  CellSecurityActivity    2G exposure, passive cell inventory audit, root diagnostic capability check
  PerformanceActivity     on-demand HTTPS timing, download and upload tests
  PerformanceRunner       runs those tests with byte and time limits
  RecoveryActivity        manual Wi-Fi scan / restart through root or Shizuku
  WifiCommands            the only place that starts a process; fixed command strings only
  WifiUserService         Shizuku UserService implementing IWifiOperations; checks the caller is this app's uid

Pure decision logic (no Android imports, tested by tests/run.sh):
  RecoveryPolicy, RecoveryGate, QualityStats, PerformanceMath, SignalPolicy, CellSecurityPolicy

app/src/main/aidl/com/victorious/victorsignal/IWifiOperations.aidl
tests/                    *Test.java + run.sh
docs/                     ROADMAP, DEVICE-TESTS, PERFORMANCE, CELLULAR-HISTORY, CELLULAR-SECURITY, PRIVILEGED-RECOVERY
```

## Privileged path

```
RecoveryActivity --(RecoveryGate allows)--> root:    WifiCommands.execute(su=true, ...)  via `su -c <fixed string>`
                                       \--> Shizuku: IWifiOperations -> WifiUserService -> WifiCommands (su=false)
```

`WifiCommands` first checks the uid (`id -u`): root (0) for restart, root or shell (2000) for scan. It then checks
that `cmd wifi help` advertises the command before running it, kills it after 20 seconds and keeps at most 64 KiB of
output. It reports "request accepted", never "recovered", because the outcome is not verified.

## Exported components

- `MainActivity` (launcher).
- `MonitorTile`, protected by `BIND_QUICK_SETTINGS_TILE`.
- `rikka.shizuku.ShizukuProvider`, protected by `INTERACT_ACROSS_USERS_FULL` (the standard Shizuku setup).

Everything else is `exported="false"`.

## Data

All data stays on the phone in SQLite (`Store`). The `events` table keeps time, transport, validation, probe,
timing and event text; the `signals` table keeps time, SIM slot, subscription, signal level and LTE/NR readings.
Neither table stores Wi-Fi SSIDs, cell identities or GPS positions: those are only shown on screen. History can be
exported as CSV through the share sheet or deleted from the History screen.

---
*Victorious Framework*
