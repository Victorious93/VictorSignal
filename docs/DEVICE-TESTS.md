# Device acceptance tests (not executed here)

- Clean install and upgrade; launch every screen; rotate, resize, background and return.
- Deny and grant phone, location and notification permissions individually; disable location; verify clear state and no crashes.
- Single and dual SIM; no SIM; airplane mode; LTE/NR; Wi-Fi and Ethernet if supported. Validate unavailable fields are not fabricated.
- Wi-Fi scan throttle and stale scan result age; hidden SSID and empty results.
- Passive mode: verify no external probes via test network observation. Enable active checks on controlled HTTPS endpoint; test 204, 503, redirect, certificate failure, timeout, no internet and captive portal. Ensure requests follow active VPN and never bypass it.
- Trigger network handoff, three probe failures and recovery; confirm alert cooldown, retries and successful-reset behavior.
- Run monitoring with screen off, Doze, background restrictions and denied notifications; verify stop action and no unexpected restart. Android may stop the service; document observed behavior.
- Inspect traffic units and device-wide attribution, CSV content, deletion, 10,000-row retention and lifecycle with large history.
- Check Quick Settings tile launches safely, target API edge-to-edge insets, accessibility, text size and contrast.
