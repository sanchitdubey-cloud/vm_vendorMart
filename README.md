# vm_vendorMart — Bharat Haat & Swadeshi Brand Festival

> **Make in India • Vocal for Local • Celebrating Bharat's Small Businesses & Cultural Heritage**

- **Live Website (Railway)**: https://vm-vendormart-production.up.railway.app
- **Interactive PDF Feature & README Guide**: [docs/vm_vendorMart_Guide.pdf](docs/vm_vendorMart_Guide.pdf)

A full-stack **Java + Spring Boot + MySQL** web platform where **event organizers** host cultural brand festivals, **small business & stall owners (vendors)** showcase their products and book stalls, and **customers** explore events and buy digital passes issued as **QR-coded Event ID Cards**.

---

## Key Features

- **Grand Indian Shop Gate Opening Animation**: Landing opens with carved teakwood & brass double bazaar doors, marigold toran, glowing center chakra medallion, sunburst rays, and falling marigold petals as the website pops forward from inside the doorway. Includes a **Replay Gate** button in the navbar & footer.
- **Fluid Scroll-Reveal Motion**: Every section, festival card, heritage pillar, and cultural mosaic tile smoothly floats up as you scroll down.
- **Indian Diversity & Heritage Theme**: Deep indigo, royal maroon, saffron, antique brass, emerald, and warm handmade khadi cream palette with authentic festival photography and regional craft spotlights from across Bharat.
- **Multi-Role Authentication & Security (Spring Security + BCrypt)**:
  - **Login** with quick demo fill buttons
  - **Forgot Password & Reset Password** with expiring UUID tokens stored in MySQL
  - **Role-Tabbed Signup** with full personal details + role-specific fields for:
    1. **Organizer** (organization details, event license, GST/Udyam, bio)
    2. **Vendor / Stall Owner** (business name, craft category, origin state, years in business, Udyam/GST, product showcase)
    3. **Customer** (ID proof type & last 4 digits, festival interests)
- **Organizer Studio**:
  - Dedicated **Host New Event** form after login
  - Edit event details & status
  - Live roster of **Vendor Stall Registrations** & **Issued Customer QR Passes**
- **Vendor Portal**:
  - Browse events by city, state, category, and keyword
  - Reserve stalls (`Standard 10×10`, `Corner 12×12`, `Heritage Pavilion 15×15`) with live fee calculation and auto-assigned stall numbers (`A-01`, `B-02`, `P-03`)
- **Customer Portal & Official QR ID Card Pass**:
  - Buy `General`, `Family`, or `VIP Artisan Lounge` passes
  - Instant generation of a printable & downloadable **Event ID Card** featuring:
    - Real **ZXing-generated QR Code** (scannable to `/verify/{uniquePassId}`)
    - **Holder Name**, **Unique Pass ID**, **Entry Gate**, and **Full Event Details**
    - **Print / Save as PDF** and offline **Download ID Card (PNG)**
- **`.env` Database Configuration**: All MySQL credentials and app ports load dynamically from `.env` (via `dotenv-java` + Spring Boot `spring.config.import`).

---

## Tech Stack

- **Backend**: Java 21 (runs on JDK 21–25), Spring Boot 3.5.16 (Web MVC, Data JPA, Security, Validation, Thymeleaf)
- **Database**: MySQL 8.x (`mysql-connector-j`)
- **QR Engine**: ZXing (`com.google.zxing:core` & `javase`)
- **Env Config**: `io.github.cdimascio:dotenv-java`
- **Frontend**: Server-rendered Thymeleaf + Custom Heritage CSS3 (3D gate perspective, scroll-reveal) + Vanilla JS (Canvas PNG ID card exporter)

---

## Getting Started

### 1. Configure `.env`

Copy `.env.example` to `.env` and fill in your MySQL credentials:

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
```

> The database `vm_vendormart` is automatically created on startup (`createDatabaseIfNotExist=true`) if your MySQL user has `CREATE` privileges.

### 2. Run the Application

```bash
mvn spring-boot:run
```

Then open **http://localhost:8080** in your browser.

---

## Demo Accounts (Seeded Automatically on First Run)

Password for all demo accounts: **`Bharat@123`**

| Role | Email | Dashboard Capabilities |
|------|-------|------------------------|
| **Organizer** | `organizer@vendormart.in` | Host events, edit festivals, view vendor & pass rosters |
| **Vendor** | `vendor@vendormart.in` | Browse events, reserve stalls, manage stall bookings |
| **Customer** | `customer@vendormart.in` | Buy passes, view/print/download QR Event ID Card |

---

## Project Structure

```text
vm_vendorMart/
├── .env.example
├── .gitignore
├── pom.xml
└── src/main/
    ├── java/com/vendormart/
    │   ├── VmVendorMartApplication.java   # Loads .env before Spring Boot starts
    │   ├── config/                        # SecurityConfig, DataSeeder
    │   ├── controller/                    # Home, Auth, Organizer, Vendor, Customer, Pass, Error
    │   ├── dto/                           # SignupRequest, EventForm, StallRegistrationForm, PassBookingForm
    │   ├── model/                         # User, FestivalEvent, VendorRegistration, CustomerPass, PasswordResetToken
    │   ├── repository/                    # Spring Data JPA repositories
    │   ├── service/                       # UserService, EventService, QrCodeService, CustomUserDetailsService
    │   └── util/                          # IndiaConstants
    └── resources/
        ├── application.properties         # Reads values from .env
        ├── static/css/style.css           # Indian Heritage Design System & Shop Gate Animation
        ├── static/js/app.js               # Gate controller, scroll reveal, fee calc, PNG ID exporter
        ├── static/images/                 # Bespoke Indian festival photography
        └── templates/                     # Thymeleaf views (home, events, auth, dashboards, ID card)
```

---

## Security Notes

- `.env` is listed in `.gitignore` and must never be committed.
- User passwords are never stored in plaintext — they are hashed using salted **BCrypt (strength 12)**.
- Password reset tokens are stored in MySQL as **SHA-256 hashes** (`token_hash`), never as raw tokens.
- Role-based access control enforces strict separation between `/organizer/**`, `/vendor/**`, and `/customer/**`.
- CSRF protection is enabled across all forms via Spring Security + Thymeleaf.

---

*Proudly built to celebrate India's diversity and empower small businesses under the **Make in India** vision.*
