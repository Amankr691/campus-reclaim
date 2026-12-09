# Smart Lost and Found System for Campus

A full-stack Java web application built with **Java 17**, **Jakarta Servlets (Tomcat 10.1)**, **JSP + JSTL 3.0 + EL (zero scriptlets)**, **plain JDBC (`PreparedStatement`)**, **MySQL 8**, **jBCrypt**, and **HTML5/CSS3/vanilla JS** following a strict MVC architecture.

---

## Tech Stack

- **Language & Build**: Java 17, Maven (WAR packaging)
- **Web Container**: Apache Tomcat 10.1 (`jakarta.servlet.*`, `jakarta.tags.core`)
- **View Layer**: JSP + JSTL + EL only (no scriptlets, `<c:out>` XSS escaping)
- **Database**: MySQL 8, `mysql-connector-j`, plain JDBC with `PreparedStatement`
- **Security**: `jBCrypt` password hashing, session fixation regeneration, per-session CSRF tokens, role-based filters
- **Testing**: JUnit 5 (`junit-jupiter`)

---

## Folder Structure

```text
Loss_Report/
├── pom.xml                                  # Maven WAR build & dependencies
├── README.md                                # Setup, architecture, algorithm & demo guide
├── sql/
│   ├── schema.sql                           # MySQL 8 DDL (7 tables, FKs, indexes)
│   └── seed.sql                             # Sample users, 18 campus items, claims & audit log
└── src/
    ├── main/
    │   ├── java/com/campus/lostfound/
    │   │   ├── model/                       # POJOs: User, Item, Claim, VerificationQuestion, ClaimAnswer, MatchResult, ItemHistory
    │   │   ├── dao/                         # JDBC DAOs: UserDAO, ItemDAO, QuestionDAO, ClaimDAO, HistoryDAO
    │   │   ├── service/                     # Business logic: MatchingService, VerificationService
    │   │   ├── servlet/                     # MVC controllers + AppStartupListener (30-day archival)
    │   │   ├── filter/                      # EncodingFilter, AuthFilter, AdminFilter
    │   │   └── util/                        # DBConnection, PasswordUtil, TextUtil, Validator, CsrfUtil, FileUploadUtil
    │   ├── resources/
    │   │   └── db.properties                # Externalized JDBC connection settings
    │   └── webapp/
    │       ├── css/style.css                # Hand-written responsive CSS
    │       ├── js/app.js                    # Minimal vanilla JS (validation & Q3 toggle)
    │       ├── uploads/                     # Uploaded item photos
    │       └── WEB-INF/
    │           ├── web.xml                  # Session & 404/500 error page configuration
    │           └── views/                   # JSP views (common/, error/, student & admin pages)
    └── test/
        └── java/com/campus/lostfound/service/
            ├── MatchingServiceTest.java     # Unit tests for rule-based matching
            └── VerificationServiceTest.java # Unit tests for answer normalization & claim verification
```

---

## Setup Steps

### 1. Prerequisites
- **JDK 17+**
- **Apache Maven 3.8+**
- **MySQL 8.0+**
- **Apache Tomcat 10.1**

### 2. Database Setup
Run `schema.sql` followed by `seed.sql` in MySQL 8:
```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed.sql
```

### 3. Configure Database Credentials
Edit `src/main/resources/db.properties` with your MySQL username and password:
```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/campus_lost_found?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=your_mysql_password
```

### 4. Build the WAR & Run Tests
```bash
mvn clean package
```
This runs the 11 JUnit 5 tests and produces `target/smart-lost-found.war`.

### 5. Deploy to Apache Tomcat 10.1
1. Copy `target/smart-lost-found.war` into `<TOMCAT_HOME>/webapps/`.
2. Start Tomcat (`startup.bat` / `catalina.sh run`).
3. Open `http://localhost:8080/smart-lost-found/`.

---

## Default Login Credentials

| Role | Name | Email | Roll No | Password |
| :--- | :--- | :--- | :--- | :--- |
| `ADMIN` | Dr. Rajesh Sharma | `admin@campus.edu` | `ADMIN001` | `Admin@123` |
| `STUDENT` | Aarav Mehta | `aarav.mehta@campus.edu` | `CS2023001` | `Student@123` |
| `STUDENT` | Priya Nair | `priya.nair@campus.edu` | `EC2023014` | `Student@123` |
| `STUDENT` | Rohan Verma | `rohan.verma@campus.edu` | `ME2023027` | `Student@123` |
| `STUDENT` | Sneha Kulkarni | `sneha.k@campus.edu` | `CS2023042` | `Student@123` |
| `STUDENT` | Kabir Singh | `kabir.singh@campus.edu` | `IT2023055` | `Student@123` |

---

## Feature Summary

- **Authentication & Security**: Student registration, BCrypt password hashing, session invalidation/regeneration on login, CSRF token validation on all POST forms, `<c:out>` XSS protection, and route protection via `AuthFilter` and `AdminFilter`.
- **Lost & Found Reporting**: Separate forms for LOST and FOUND reports with optional image upload (JPG/PNG/WEBP up to 2 MB). Found reports include pickup storage location (`kept_at`) and **2–3 hidden verification questions** whose answers are normalized and never sent to claimant HTML/JS.
- **Smart Matching**: Automatic rule-based matching on report submission plus an on-demand **Suggested Matches** page with a 4-part score breakdown.
- **Ownership Verification**: Claimants answer only the finder's questions (max **2 attempts** per item). Exact or typo-tolerant matches approve pickup (`APPROVED_PENDING_HANDOVER`); partial/wrong answers or competing claims route to Admin (`DISPUTED` / `UNDER_REVIEW`).
- **Admin Panel**: Dashboard counts, side-by-side disputed claim review (Approve/Reject with remark), physical handover marking (`RETURNED`), manual `"Archive Stale Items (>30d)"` action, and automatic daily archival via `AppStartupListener`.
- **History & Audit Log**: Filterable `RETURNED` and `UNCLAIMED` items plus claim/item `audit_log` (students see their own records; admin sees everything).

---

## Smart Matching Algorithm (`MatchingService`)

Each `(LOST, FOUND)` pair is scored from **0 to 100**; only matches with `Total >= 40` are shown, sorted descending:

$$\text{Total Score} = S_{\text{category}} + S_{\text{location}} + S_{\text{text}} + S_{\text{date}}$$

1. **Category Match ($S_{\text{category}}$, max 30 pts)**:
   - Exact category match = `30`, otherwise `0`.
2. **Location & Campus Proximity ($S_{\text{location}}$, max 25 pts)**:
   - Exact location = `25`
   - Same campus zone = `12`:
     - *Academic Zone*: `Block A`, `Block B`, `Block C`, `Library`, `Lab Complex`, `Auditorium`
     - *Student Life Zone*: `Canteen`, `Hostel`, `Sports Ground`
     - *Perimeter Zone*: `Main Gate`, `Parking`, `Admin Block`
   - Different zone = `0`
3. **Text Similarity & Keywords ($S_{\text{text}}$, max 30 pts)**:
   - Combines `title + description`, lowercases, removes punctuation and stopwords, and applies lightweight suffix stemming.
   - Computes Jaccard similarity: $\text{round}(24 \times \frac{|A \cap B|}{|A \cup B|})$.
   - Adds up to `6` bonus points (`+3` per matched color or brand keyword such as `black`, `blue`, `boat`, `casio`, `hp`, `hero`, `fossil`).
4. **Date Proximity ($S_{\text{date}}$, max 15 pts)**:
   - Found date on or within `0–7` days after lost date = `15`
   - `8–14` days after = `10`
   - `15–30` days after = `5`
   - `1–2` days before reported lost date (grace window) = `8`
   - Otherwise = `0`

---

## Ownership Verification Flow

```mermaid
flowchart TD
    A["Claimant clicks 'This is Mine'"] --> B{"Attempts < 2?"}
    B -- No --> C["Blocked: Max 2 attempts reached"]
    B -- Yes --> D["Show finder questions ONLY (no answers)"]
    D --> E["Claimant submits answers"]
    E --> F["Normalize & compare (Exact + Levenshtein <= 1-2)"]
    F --> G{"All answers correct?"}
    G -- Yes --> H["Claim = APPROVED_PENDING_HANDOVER<br/>Show pickup location"]
    G -- No --> I["Claim = DISPUTED<br/>Item = UNDER_REVIEW"]
    H --> J{"Multiple claimants?"}
    J -- Yes --> I
    I --> K["Admin reviews answers side-by-side"]
    K -- Approve --> L["Claim = APPROVED<br/>Ready for handover"]
    K -- Reject --> M["Claim = REJECTED"]
    H --> N["Admin marks physical handover -> RETURNED"]
    L --> N
    N --> O["Recorded in History & Audit Log"]
```

---

## Demo Walkthrough

Follow these 6 steps using the seeded database:

1. **Submit a Lost Report**:
   - Log in as **Priya Nair** (`priya.nair@campus.edu` / `Student@123`).
   - Go to **Report Lost** and submit: Title `Black boAt Airdopes Wireless Earbuds`, Category `Electronics`, Location `Library`, Date `today`, Description `Black boAt earbuds in charging case with scratch near port`.
2. **See Match Suggestions with Score Breakdown**:
   - Upon submission, you are redirected to **Suggested Matches** (`/matches`), showing **Black boAt Wireless Earbuds Case** (seeded item `#8`) with a high match score (`>= 85/100`) and breakdown (`Category: 30/30 | Location: 25/25 | Text: .../30 | Date: 15/15`).
   - Also inspect **Rohan Verma** (`rohan.verma@campus.edu`) → **My Reports** → **Brown Leather Fossil Wallet** → **Matches**: the near-miss *Black Canvas Zip Coin Wallet* scores `< 40` and is filtered out.
3. **Claim with Correct Answers (Auto-Approved)**:
   - Click **This is Mine** on *Black boAt Wireless Earbuds Case*.
   - Answer Q1: `neon green`, Q2: `right` → Submit.
   - Claim status becomes `APPROVED_PENDING_HANDOVER` and **My Claims** reveals the pickup location (`Library Counter`).
4. **Claim with Wrong Answers (Disputed)**:
   - Log in as **Rohan Verma** (`rohan.verma@campus.edu` / `Student@123`), open item `#9` (*Blue Casio Scientific Calculator* via `/item-details?id=9`) and click **This is Mine**.
   - Enter wrong answers (`xy`, `red`) → Submit.
   - Claim status becomes `DISPUTED` and the item moves to `UNDER_REVIEW` in the Admin queue.
5. **Admin Resolves Dispute & Records Handover**:
   - Log in as **Admin** (`admin@campus.edu` / `Admin@123`).
   - Open **Disputed Claims** → review the seeded disputed ID Card (`#11`, competing claims from Aarav Mehta and Rohan Verma) or Rohan's calculator claim side by side against the expected answers, and click **Approve** or **Reject** with a remark.
   - On **Admin Dashboard**, enter `Priya Nair (EC2023014)` in **Handed over to** for the earphones and click **Mark Returned**.
6. **Item Shows in History**:
   - Open **History** (`/history`) to view all `RETURNED` and `UNCLAIMED` items (including the seeded Titan Watch, Wildcraft Backpack, Milton Bottle, and Umbrella) alongside the full **Audit Log** of actions.

---

## Screenshots

> Add screenshots of the running application here after deploying to Tomcat 10.1:
> - `docs/screenshots/student-dashboard.png` — Student Dashboard & Suggested Matches Breakdown
> - `docs/screenshots/claim-verification.png` — Hidden Verification Questions & Approval
> - `docs/screenshots/admin-dispute-review.png` — Admin Side-by-Side Dispute Resolution
> - `docs/screenshots/history-audit.png` — History & Audit Log
