# Performance diagnostics

Tools → Performance tests. Choose an HTTPS endpoint. For latency, the configured HEAD endpoint is prefilled. Download and upload endpoints are blank to avoid undisclosed third-party traffic. Use a trusted HTTPS file endpoint for GET and a controlled POST endpoint which accepts and discards binary payloads. Never use an endpoint that creates records, modifies data, or charges per request unless intended.

Select 1, 5 or 10 MiB per transfer. Download limits bytes read by the application, not total wire traffic (buffering, TLS, headers and retransmission add overhead). Upload uses a fixed payload length with synthetic bytes, no files or identifiers. Server success acknowledgement is required before reporting upload speed. Single-transfer decimal Mbps includes setup/server overhead, and is not maximum link capacity. Latency is five sequential HEAD response measurements; failed attempts are excluded from timings but counted in the success ratio. Variation is mean absolute difference between adjacent successful response times, not IP packet jitter. No claim of packet loss.

The app uses Android's default routing without alternate-network requests or process binding. It checks for default network changes and transition to a metered network during testing; these checks are best-effort and cannot eliminate races. Cancel is user-accessible; leaving the screen cancels the test. Read/connect timeouts are five seconds and the 45-second cancellation watchdog is best-effort (platform I/O can delay cancellation). Redirects disabled, default TLS verification, no credentials or fragments in endpoint URLs. Results stay in memory. Server sees request metadata/IP. No unattended speed tests.

## Device validation (pending)

- Trusted controlled HTTPS GET response of 0, smaller than limit, equal to limit, larger than limit; redirect, 404, certificate error and stalled body.
- POST exact requested payload, server rejection, slow receiving endpoint, interrupted upload.
- Five HEAD requests: success, failed status, timeout and mixed responses.
- Confirm metered warning, cancel during every phase, leave screen, switch Wi-Fi/cellular and enable VPN mid-test. Compare observed application and server byte counts and verify no continued transfer after cancellation.
- Compare measured throughput and elapsed time against server records; do not treat small transfers as sustained bandwidth.
