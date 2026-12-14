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
