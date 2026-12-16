# Team Division - 5 Members (Section D, Group G2)
## Member 1 - Yared Tsehaye (ETS 1488/17): Domain Model
Files: domain/ExpiryStatus.java, domain/PricingMode.java, domain/Role.java, domain/Expirable.java, domain/PricedItem.java, domain/ScannerInput.java, domain/Item.java, domain/PerishableItem.java, domain/NonPerishableItem.java, domain/Batch.java
Tasks: Item hierarchy, Batch validation (mfg<exp, qty>0), ExpiryStatus, interfaces. FR-01, FR-02, FR-04 foundation.
## Member 2 - Tsarkan Desalegn (ETS 1432/17): Core Engine (FEFO + Alerts)
Files: domain/Supplier.java, domain/Alert.java, domain/SaleLine.java, domain/Sale.java, service/Inventory.java
Tasks: fefoSort (earliest expiry first, FIFO tie-break), checkExpiry, lowStock, sale block/confirm, alert transitions Safe->Near->Expired. FR-04, FR-05, FR-06, FR-08.
## Member 3 - Sagni Miresa (ETS 1276/17): Persistence + Auth + CSV
Files: domain/User.java, domain/Admin.java, domain/Cashier.java, persistence/DataStore.java, persistence/AuthService.java, persistence/CsvUtil.java, service/KeyboardWedgeScanner.java
Tasks: SHA-256 hashed login, role auth, audit log, atomic file save (expiry.db), CSV import/export with full-file validation. FR-10, FR-11.
## Member 4 - Yoseph Shibiru (ETS 1602/17): Sales / Orders / Reports
Files: service/SaleService.java, service/OrderService.java, service/ReportService.java
Tasks: unit/weight totals rounded 2dp, POS commit with expiry gate, reorder suggestions (low-stock + expiring with supplier ref), daily sales/wastage/stock reports. FR-07, FR-09, FR-12.
## Member 5 - Tilahun Berga (ETS 1420/17): Swing UI
Files: ui/LoginFrame.java, ui/DashboardFrame.java, app/Main.java
Tasks: login, admin dashboard (counters + FEFO table + 3-click reach), cashier POS, alerts tab, validation messages, color+text labels. NFR-01, FR-03.
Integration: all code to interfaces; UI only calls Inventory/SaleService/AuthService/DataStore. Demo accounts: admin/admin123, cashier/cashier123.
Project Team Division — Section D, Group G2
Team Size: 5 Members
Group: G2, Section D

Team Overview
Table

#	Name	ID	Responsibility Area	Key Requirements
1	Yared Tsehaye	ETS 1488/17	Domain Model	FR-01, FR-02, FR-04 (foundation)
2	Tsarkan Desalegn	ETS 1432/17	Core Engine (FEFO + Alerts)	FR-04, FR-05, FR-06, FR-08
3	Sagni Miresa	ETS 1276/17	Persistence + Auth + CSV	FR-10, FR-11
4	Yoseph Shibiru	ETS 1602/17	Sales / Orders / Reports	FR-07, FR-09, FR-12
5	Tilahun Berga	ETS 1420/17	Swing UI	FR-03, NFR-01
Member 1 — Yared Tsehaye (ETS 1488/17): Domain Model
Role: Domain Model Designer

Files:

domain/ExpiryStatus.java
domain/PricingMode.java
domain/Role.java
domain/Expirable.java
domain/PricedItem.java
domain/ScannerInput.java
domain/Item.java
domain/PerishableItem.java
domain/NonPerishableItem.java
domain/Batch.java
Tasks:

Design Item hierarchy (Perishable and Non-Perishable items)
Implement Batch validation (mfg < exp, qty > 0)
Define ExpiryStatus and core interfaces
Establish foundation for FR-01, FR-02, and FR-04
Member 2 — Tsarkan Desalegn (ETS 1432/17): Core Engine (FEFO + Alerts)
Role: Core Engine Developer

Files:

domain/Supplier.java
domain/Alert.java
domain/SaleLine.java
domain/Sale.java
service/Inventory.java
Tasks:

Implement FEFO sorting (earliest expiry first, FIFO tie-break)
Implement expiry checking, low-stock detection
Handle sale blocking and confirmation logic
Manage alert transitions: Safe → Near Expiry → Expired
Covers FR-04, FR-05, FR-06, and FR-08
Member 3 — Sagni Miresa (ETS 1276/17): Persistence + Auth + CSV
Role: Persistence and Authentication Developer

Files:

domain/User.java
domain/Admin.java
domain/Cashier.java
persistence/DataStore.java
persistence/AuthService.java
persistence/CsvUtil.java
service/KeyboardWedgeScanner.java
Tasks:

Implement SHA-256 hashed login and role-based authentication
Maintain audit log
Implement atomic file save (expiry.db)
Implement CSV import/export with full-file validation
Covers FR-10 and FR-11
Member 4 — Yoseph Shibiru (ETS 1602/17): Sales / Orders / Reports
Role: Sales, Orders, and Reports Developer

Files:

service/SaleService.java
service/OrderService.java
service/ReportService.java
Tasks:

Calculate unit/weight-based totals rounded to 2 decimal places
Implement POS commit with expiry gate
Generate reorder suggestions (low-stock + expiring items with supplier reference)
Generate daily sales, wastage, and stock reports
Covers FR-07, FR-09, and FR-12
Member 5 — Tilahun Berga (ETS 1420/17): Swing UI
Role: UI Developer

Files:

ui/LoginFrame.java
ui/DashboardFrame.java
app/Main.java
Tasks:

Develop login screen and admin dashboard (counters + FEFO table + 3-click reach)
Develop cashier POS interface and alerts tab
Implement validation messages with color + text labels
Covers NFR-01 and FR-03
