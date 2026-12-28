# MelaMitra (`vm_vendorMart`) — Explore • Support • Celebrate

> **Make in India • Vocal for Local • Celebrating Bharat's Small Businesses & Cultural Heritage**

- **Live Website (Railway)**: https://vm-vendormart-production.up.railway.app
- **Interactive API Docs (Swagger UI)**: `/swagger-ui.html` (OpenAPI JSON at `/v3/api-docs`)
- **Health Endpoint (Actuator)**: `/actuator/health`
- **Interactive PDF Feature & README Guide**: [docs/vm_vendorMart_Guide.pdf](docs/vm_vendorMart_Guide.pdf)
- **Deferred / Planned Roadmap**: [docs/DEFERRED_RECOMMENDATIONS.md](docs/DEFERRED_RECOMMENDATIONS.md)

A full-stack **Java 25 + Spring Boot 3.5 + MySQL** web platform where **event organizers** host cultural brand festivals, **small business & stall owners (vendors)** showcase their products and book stalls, **customers** explore events and claim **QR-coded Event ID Cards**, and **administrators** regulate the entire platform with DB-backed RBAC permissions and live UI controls.

---

## Key Features

- **MelaMitra Branding & Heritage Theme**: Clean vector logos (`melamitra-logo.svg`, `melamitra-logo-light.svg`, `melamitra-icon.svg`), crimson/marigold/charcoal palette (`#8E141B` / `#F3701A` / `#231924`), and PWA manifest (`/manifest.webmanifest`).
- **Grand Indian Shop Gate Opening Animation**: Landing opens with carved teakwood & brass double bazaar doors, marigold toran, glowing center chakra medallion, sunburst rays, and falling marigold petals as the website pops forward from inside the doorway. Can be toggled live from the Admin Console.
- **Fluid Scroll-Reveal Motion**: Sections, festival cards, heritage pillars, and regional craft tiles animate smoothly as you scroll.
- **Multi-Role Authentication & Security (Spring Security + BCrypt strength 12)**:
  - **Login** with quick demo fill buttons
  - **Forgot Password & Reset Password** with **both a 6-digit OTP and an expiring reset link** stored as **SHA-256 hashes** (using either invalidates the other)
  - **Role-Tabbed Signup** with pledge-gated submit button, conditional `"Other"` dropdown inputs, and role-specific fields for **Organizer**, **Vendor**, and **Customer**
- **DB-Backed Admin Console (`/admin/**`)**:
  - Granular permissions stored in MySQL (`admin_permission_grants`) with preset access levels (`SUPER_ADMIN`, `CONTENT_MANAGER`, `USER_MODERATOR`, `ANALYST`, `CUSTOM`) and immutable Main Admin protection
  - **Banner & Photo Studio** (`/admin/banners`) with MySQL `LONGBLOB` persistence and **hardened upload validation** (5 MB cap, MIME + extension allowlist, magic-byte inspection, `ImageIO` decode check, sanitized filenames)
  - **Event Listing & User Management** (`/admin/events`, `/admin/users`, `/admin/registrations`)
  - **Live Website UI Controls** (`/admin/ui-settings`) backed by **Caffeine in-memory cache** (auto-evicted on update/reset)
  - **CSV Exports** (`/admin/export/{events|users|stalls|passes}.csv`) with UTF-8 BOM and formula-injection neutralization
  - **Admin Audit Trail** (`/admin/audit`)
- **Paginated & Sortable Event Discovery (`/events`)**:
  - Keyword search, category & state filters, sorting (date, pass price, title, newest), and Spring Data `Pageable` pagination
- **Public Read-Only REST API (`/api/v1/**`) + Swagger UI (`/swagger-ui.html`)**:
  - `GET /api/v1/health`
  - `GET /api/v1/events` (search, filter, sort, paginate)
  - `GET /api/v1/events/{id}`
  - `GET /api/v1/passes/{uniquePassId}/verify`
- **Graceful Email Service (Brevo HTTPS API + SMTP)**:
  - Prefers **Brevo HTTPS API (`BREVO_API_KEY`, port 443)** for Railway/cloud hosts where outbound SMTP ports are blocked; falls back to **SMTP (`SMTP_HOST`)** for local dev; logs safely as a no-op when unset.
  - Sends **welcome**, **password-reset OTP + link**, **event-published**, **vendor stall confirmation**, **customer QR pass confirmation**, and **organizer booking alerts**.
- **Footer Social Links (Admin-Editable)**:
  - Clickable **Facebook, Instagram, WhatsApp, and X** icon buttons in the footer, editable live under **Admin Console → Website UI Controls → Footer & Contact**.
- **Customer Portal & Official QR ID Card Pass**:
  - Instant printable & downloadable **Event ID Card** featuring ZXing QR code (`/verify/{uniquePassId}`), Holder Name, Unique Pass ID, Entry Gate, and full event details.
- **Production-Ready Docker Container**:
  - Multi-stage Java 25 build, non-root `melamitra` runtime user, and `HEALTHCHECK` against `/actuator/health`.

---

## Tech Stack

- **Backend**: Java 25, Spring Boot 3.5.16 (Web MVC, Data JPA, Security, Validation, Thymeleaf, Cache/Caffeine, Mail, Actuator)
- **API Docs**: Springdoc OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui` 2.8.6)
- **Database**: MySQL 8.x / 9.x (`mysql-connector-j`)
- **QR Engine**: ZXing (`com.google.zxing:core` & `javase`)
- **Env Config**: `io.github.cdimascio:dotenv-java`
- **Testing**: JUnit 5 (13 tests across 6 test suites)
- **Frontend**: Server-rendered Thymeleaf + Responsive Heritage CSS3 + Vanilla JS + PWA manifest

---

## Getting Started

### 1. Configure `.env`

Copy `.env.example` to `.env` and fill in your values:

```env
SERVER_PORT=8080
APP_BASE_URL=http://localhost:8080

DB_HOST=localhost
DB_PORT=3306
DB_NAME=vm_vendormart
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
DB_SSL_MODE=false

JPA_DDL_AUTO=update
JPA_SHOW_SQL=false

# Main Admin bootstrap credentials (synced on startup when explicitly set)
ADMIN_EMAIL=admin@vendormart.in
ADMIN_PASSWORD=change_me_strong_password

# Optional SMTP (leave SMTP_HOST blank to run in no-op mode)
SMTP_HOST=
SMTP_PORT=587
SMTP_USERNAME=
SMTP_PASSWORD=
SMTP_AUTH=true
SMTP_STARTTLS=true
MAIL_FROM=no-reply@melamitra.in
```

### 2. Run & Test

```bash
mvn test
mvn spring-boot:run
```

Then open **http://localhost:8080** (and **http://localhost:8080/swagger-ui.html** for API docs).

---

## Demo Accounts (Seeded Automatically)

| Role | Email | Password |
|------|-------|----------|
| **Main Admin** | `ADMIN_EMAIL` (default `admin@vendormart.in`) | `ADMIN_PASSWORD` (default `Admin@2026`) |
| **Organizer** | `organizer@vendormart.in` | `Bharat@123` |
| **Vendor** | `vendor@vendormart.in` | `Bharat@123` |
| **Customer** | `customer@vendormart.in` | `Bharat@123` |

---

## Security Notes

- `.env` is gitignored and must never be committed.
- Passwords are hashed using salted **BCrypt (strength 12)**; password reset tokens are stored as **SHA-256 hashes**.
- Uploaded images pass size, MIME, extension, **magic-byte**, `ImageIO` decode, and path-traversal filename validation.
- Admin CSV exports neutralize spreadsheet formula injection (`=`, `+`, `-`, `@`).
- Docker runs as a non-root `melamitra` user.
- Role-based access control enforces separation across `/admin/**` (plus live DB permission checks), `/organizer/**`, `/vendor/**`, and `/customer/**`.

---

*Proudly built to celebrate India's diversity and empower small businesses under the **Make in India** vision.*
