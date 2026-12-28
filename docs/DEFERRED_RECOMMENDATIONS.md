# MelaMitra (`vm_vendorMart`) — Deferred & Ignored Recommendations

This document records the platform recommendations evaluated on branch `recommendations-audit` that are **intentionally deferred or blocked** as of December 2026, along with the reason and trigger to revisit each one.

---

## Deferred (Free, Low Priority for Current Stage)

| # | Recommendation | Why Deferred | When to Revisit |
|---|---|---|---|
| **2** | **Internationalization (i18n)** — `MessageSource` resource bundles | High refactor effort across 30+ Thymeleaf templates, validation messages, and dynamic DB seed content while copy is still settling after the MelaMitra rebrand. | After UI copy & brand messaging stabilize; prioritize Hindi + 1–2 regional languages first. |
| **8** | **Real-Time WebSockets** — Spring WebSocket + SockJS | Adds broker config, reconnection handling, and WS auth complexity; stall/pass counts are already accurate on page load and booking. | When simultaneous flash-sale traffic requires live seat/stall counters without refresh. |
| **11b** | **Full Authenticated Mobile REST API (JWT + Rate Limiting)** | Maintaining dual session auth (Thymeleaf) + token auth (API) doubles security surface area before a mobile client exists. *(Read-only public API `/api/v1/*` + Swagger UI IS implemented.)* | When starting a native Android/iOS app or third-party organizer integration. |
| **13b** | **Kubernetes Manifests & Helm Charts** | Over-engineered for Railway hosting; no K8s cluster is currently used. *(Multi-stage Dockerfile hardening, non-root user, `HEALTHCHECK`, and Actuator `/actuator/health` ARE implemented.)* | Only if migrating off Railway to EKS/GKE/AKS. |

---

## Blocked by Paid Services / External Credentials

| # | Recommendation | Blocker | Free Alternative Used Now |
|---|---|---|---|
| **4b** | **Live SMTP Email Delivery** | Railway blocks outbound port 25; Gmail/Resend/Brevo require user-owned credentials, domain verification (SPF/DKIM), and send quotas. | `EmailService` IS implemented as a graceful no-op when `SMTP_*` env vars are unset — add credentials later to activate instantly. |
| **12** | **SMS / OTP Integration (Twilio / AWS SNS / MSG91)** | Per-SMS billing + mandatory Indian DLT registration & template approval. | Email-based verification & password resets (when SMTP is configured). |
| **6b** | **Real-Time Virus Scanning (ClamAV)** | Requires ~1–2 GB extra RAM and a sidecar container on Railway. | `FileUploadValidator` enforces 5 MB cap, extension allowlist, MIME check, magic-byte header verification, filename sanitization, and `ImageIO.read` decode check. |
| **5b** | **Elasticsearch** | Requires a separate hosted cluster (paid / heavy RAM). | MySQL + Spring Data `Pageable` pagination & filtering on `/events`. |
| **10b** | **Redis Caching** | Requires provisioning a separate paid Redis service on Railway. | **Caffeine** in-memory caching for `site_settings` and `themeCss` (auto-evicted on admin updates). |
| **9** | **Automated Off-Site DB Backups (`mysqldump`)** | Container filesystem is ephemeral (wiped on redeploy); off-site backups require Railway backup add-on or S3/R2 credentials. | Enable Railway's managed MySQL backups or attach S3/R2 credentials when going to production scale. |
