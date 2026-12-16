# Team Division

**Section D, Group G2 (5 Members)**

| No. | Name | ID | Area of Responsibility | Requirements |
|:---:|------|----|------------------------|--------------|
| 1 | Yared Tsehaye | ETS 1488/17 | Domain Model | FR-01, FR-02, FR-04 (foundation) |
| 2 | Tsarkan Desalegn | ETS 1432/17 | Core Engine (FEFO and Alerts) | FR-04, FR-05, FR-06, FR-08 |
| 3 | Sagni Miresa | ETS 1276/17 | Persistence, Authentication, and CSV | FR-10, FR-11 |
| 4 | Yoseph Shibiru | ETS 1602/17 | Sales, Orders, and Reports | FR-07, FR-09, FR-12 |
| 5 | Tilahun Berga | ETS 1420/17 | Swing User Interface | FR-03, NFR-01 |

---

## Member 1: Yared Tsehaye (Domain Model)

### Files

- `domain/ExpiryStatus.java`
- `domain/PricingMode.java`
- `domain/Role.java`
- `domain/Expirable.java`
- `domain/PricedItem.java`
- `domain/ScannerInput.java`
- `domain/Item.java`
- `domain/PerishableItem.java`
- `domain/NonPerishableItem.java`
- `domain/Batch.java`

### Tasks

- Build the `Item` class hierarchy.
- Implement `Batch` validation:
  - The manufacturing date must be earlier than the expiry date.
  - The quantity must be greater than zero.
- Define `ExpiryStatus`.
- Define the interfaces.

---

## Member 2: Tsarkan Desalegn (Core Engine: FEFO and Alerts)

### Files

- `domain/Supplier.java`
- `domain/Alert.java`
- `domain/SaleLine.java`
- `domain/Sale.java`
- `service/Inventory.java`

### Tasks

- Implement `fefoSort`: First Expired, First Out (earliest expiry first), with FIFO as the tie-breaker.
- Implement `checkExpiry`.
- Implement `lowStock`.
- Implement sale blocking and confirmation.
- Manage alert status transitions: **Safe → Near → Expired**.

---

## Member 3: Sagni Miresa (Persistence, Authentication, and CSV)

### Files

- `domain/User.java`
- `domain/Admin.java`
- `domain/Cashier.java`
- `persistence/DataStore.java`
- `persistence/AuthService.java`
- `persistence/CsvUtil.java`
- `service/KeyboardWedgeScanner.java`

### Tasks

- Implement login with SHA-256 password hashing.
- Implement role-based authorization.
- Maintain an audit log.
- Save data atomically to `expiry.db`.
- Implement CSV import and export, with validation of the entire file.

---

## Member 4: Yoseph Shibiru (Sales, Orders, and Reports)

### Files

- `service/SaleService.java`
- `service/OrderService.java`
- `service/ReportService.java`

### Tasks

- Calculate totals for unit-priced and weight-priced items, rounded to 2 decimal places.
- Implement point-of-sale (POS) transaction commits with an expiry check.
- Generate reorder suggestions for low-stock and expiring items, including the supplier reference.
- Generate the following reports:
  - Daily sales
  - Wastage
  - Stock

---

## Member 5: Tilahun Berga (Swing User Interface)

### Files

- `ui/LoginFrame.java`
- `ui/DashboardFrame.java`
- `app/Main.java`

### Tasks

- Build the login screen.
- Build the admin dashboard:
  - Summary counters
  - FEFO table
  - Access to features within 3 clicks
- Build the cashier POS screen.
- Build the alerts tab.
- Display validation messages.
- Use labels that combine color and text.

---

## Integration Rules

- All code must be written against interfaces.
- The UI may call only the following components:
  - `Inventory`
  - `SaleService`
  - `AuthService`
  - `DataStore`

## Demo Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Cashier | `cashier` | `cashier123` |
