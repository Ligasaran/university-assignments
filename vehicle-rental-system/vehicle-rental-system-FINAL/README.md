# DriveLanka — Web-Based Vehicle Rental System

SE2030 – Software Engineering | Group Y2-S1-MLB-B7G1-08

A full-stack implementation of the project: **Java (Spring Boot) backend**, a **SQL database**
(H2, file-based — real SQL, zero install), a **JavaScript frontend** for customers, and a
**JavaScript Admin Panel** with full CRUD (Create, Read, Update, Delete) that persists every
change straight to the database.

```
vehicle-rental-system/
├── backend/     Java Spring Boot REST API + SQL database
└── frontend/    Plain HTML/CSS/JS — customer site + Admin panel
```

---

## 1. Run the backend (IntelliJ IDEA)

1. Open IntelliJ → **File → Open** → select the `backend` folder.
2. IntelliJ will detect it's a Maven project and download dependencies automatically
   (this step needs an internet connection the first time).
3. Open `src/main/java/com/rental/vehiclerental/VehicleRentalApplication.java`.
4. Click the green ▶ Run button (or press `Shift+F10`).
5. Wait for the console to show:
   ```
   Vehicle Rental System backend is running!
   API base URL : http://localhost:8080/api
   ```

The database is **H2 running in file mode** — a real SQL database, automatically created at
`backend/data/vehicledb.mv.db` the first time you run the app. No installation, no separate
database server, and your data survives restarts. On first launch it seeds:

- **Admin login:** `admin@rentalsystem.lk` / `admin123`
- **Demo customer:** `kasun@example.com` / `customer123`
- 8 demo vehicles

To browse the database directly in your browser, visit `http://localhost:8080/h2-console` while
the app is running and use JDBC URL `jdbc:h2:file:./data/vehicledb`, user `sa`, blank password.

### Switching to MySQL instead
Open `backend/src/main/resources/application.properties` — the file has a commented block with
MySQL connection settings and instructions. Uncomment it, comment out the H2 block above it, and
create the database first (`CREATE DATABASE vehicle_rental_db;`). The MySQL driver is already
included in `pom.xml`.

---

## 2. Open the website

The backend now serves the frontend too, so there is nothing extra to run. Once the console
shows the "backend is running" banner, open:

**http://localhost:8080/**

That's it: the site and the API come from the same server. Edits to HTML/CSS/JS inside
`frontend/` show up on a browser refresh without restarting the backend. (Other devices on the
same Wi-Fi can open `http://<your-PC-IP>:8080/` as well.)

How it works: `config/FrontendConfig.java` serves the `frontend` folder as static files, and
`pom.xml` copies the same folder into the jar at build time so `java -jar` also works. API
routes (`/api/...`) and the H2 console are unaffected.

The old ways still work too (CORS is still open): double-click `frontend/index.html`, or use
VS Code "Live Server". In those cases the pages call `http://localhost:8080/api`; if your backend
runs somewhere else, change `BACKEND_URL` at the top of `frontend/js/api.js`.

### Pages
| Page | Purpose |
|---|---|
| `index.html` | Homepage — hero, live fleet preview, FAQ |
| `vehicles.html` | Full fleet with search/filter/sort |
| `booking.html?id=<vehicleId>` | Vehicle detail, date selection, simulated payment |
| `login.html` / `register.html` | Customer authentication |
| `my-bookings.html` | Customer's own booking history (pay / cancel) |
| `admin.html` | **Admin Panel** — CRUD for Vehicles, Bookings, Users |

---

## 3. What the Admin Panel (CRUD) does

Log in with the admin account, then open **Admin Panel** from the nav bar (or go straight to
`admin.html`).

- **Vehicles tab** — Create, edit, and delete vehicles. Every save calls the REST API
  (`POST /api/vehicles`, `PUT /api/vehicles/{id}`, `DELETE /api/vehicles/{id}`), which writes
  directly to the SQL database through Spring Data JPA — refresh the page or check the H2
  console and the change is there.
- **Bookings tab** — Change a booking's status (which also updates the linked vehicle's
  availability) or delete a booking record.
- **Users tab** — Edit user details/role or delete an account.

Every list on every page (fleet, bookings, users) is fetched live from the backend on load, so
anything the admin changes is immediately reflected for customers too.

---

## 4. REST API reference

Base URL: `http://localhost:8080/api`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/vehicles` | List vehicles (optional `?type=&brand=&status=&search=`) |
| GET | `/vehicles/{id}` | Get one vehicle |
| POST | `/vehicles` | Create a vehicle |
| PUT | `/vehicles/{id}` | Update a vehicle |
| PATCH | `/vehicles/{id}/status` | Update just the status |
| DELETE | `/vehicles/{id}` | Delete a vehicle |
| POST | `/auth/register` | Register a customer account |
| POST | `/auth/login` | Log in |
| GET | `/users` | List users |
| PUT | `/users/{id}` | Update a user |
| DELETE | `/users/{id}` | Delete a user |
| GET | `/bookings` | List bookings (optional `?customerId=`) |
| POST | `/bookings` | Create a booking |
| PATCH | `/bookings/{id}/status` | Update booking status |
| PATCH | `/bookings/{id}/pay` | Mark a booking as paid (simulated) |
| PUT | `/bookings/{id}` | Update booking dates |
| DELETE | `/bookings/{id}` | Delete a booking |

---

## 5. Notes for the report/demo

- Passwords are hashed with BCrypt before being stored (`spring-security-crypto`) — never stored
  in plain text.
- CORS is open (`CorsConfig.java`) so the frontend can be opened as a static site or from a Live
  Server on any port while calling the API on port 8080.
- Payment is intentionally simulated (per the project proposal's stated limitation) — no real
  card processing occurs.
- This build covers the six core use cases from the group's use case documentation: registration/
  login, vehicle search & browsing, booking & payment, admin vehicle inventory management,
  booking/customer management, and reporting (dashboard stats), plus the AI recommendation/
  prediction module (UC-04, `AiController.java`).

---

## 6. Design patterns

We use the three patterns covered in our SE2030 sessions: **Factory Method** (creational),
**Strategy** (behavioural) and **Decorator** (structural), two members per pattern. All pattern
code lives in `backend/src/main/java/com/rental/vehiclerental/designpattern/`, one package per
pattern, and is used by the real controllers (not just examples).

| Pattern | Classes | Used in | Owner |
|---|---|---|---|
| **Factory Method** | `factory/user/UserFactory`, `AccountType` | `UserController.register`, `DataSeeder` | Jayaratne L S (IT25101457) |
| **Factory Method** | `factory/report/ReportFactory`, `Report`, `SummaryReport`, `TopVehiclesReport`, `CustomerActivityReport` | `ReportController` (`GET /api/reports/{type}`), admin Reports tab | Pathirana M P K S J (IT25102488) |
| **Strategy** | `strategy/payment/PaymentStrategy`, `CardPaymentStrategy`, `CashPaymentStrategy`, `PaymentContext` | `PATCH /api/bookings/{id}/pay` | Ligasaran N (IT25101680) |
| **Strategy** | `strategy/pricing/PricePredictionStrategy`, `VehicleRateStrategy`, `CategoryAverageStrategy`, `HistoryCalibratedStrategy`, `PricePredictor` | `AiController` (`/predict-price`, `/model-comparison`) | Ishki M A (IT25103555) |
| **Decorator** | `decorator/search/VehicleSearch`, `AllVehiclesSearch`, `VehicleSearchDecorator`, `Type/Brand/Status/KeywordFilterDecorator`, `PriceSortDecorator` | `VehicleController` (`GET /api/vehicles`), Fleet page | Navoda W P T (IT25103341) |
| **Decorator** | `decorator/notification/BookingNotifier`, `ActivityLogNotifier`, `BookingNotifierDecorator`, `EmailNotifierDecorator`, `SmsNotifierDecorator`, `NotificationConfig` | `BookingController` (create, status, pay, delete) | Sharaas M S M (IT25100533) |

SMS, like payment, is simulated: messages are printed to the server console.
A console-only version of every pattern is in `design-pattern-demo/` for screenshots.

### API changes that came with the patterns
| Method | Endpoint | Change |
|---|---|---|
| GET | `/vehicles` | Filters now combine (`?type=SUV&status=AVAILABLE` applies both); new `sort=price_asc|price_desc` |
| PATCH | `/bookings/{id}/pay` | Optional body `{"method":"CARD","cardNumber":"4242 4242 4242 4242","expiry":"12/28","cvv":"123"}` or `{"method":"CASH"}` runs the payment Strategy (card checked on the server, never stored). With no body the booking is marked PAID as before. |
| GET | `/reports` | Lists report types |
| GET | `/reports/{type}` | `summary`, `top-vehicles`, `customer-activity` |
