# Consumable Expiration Engine  v1.0.0
 
Desktop inventory + POS system for perishable goods (pharmacy / grocery).
Built with **Java 17+ Swing only, no external dependencies**.
 
![v1.0.0](https://img.shields.io/badge/version-v1.0.0-green) ![java](https://img.shields.io/badge/java-17%2B-blue) ![swing](https://img.shields.io/badge/UI-Swing-orange)
 
## What it does
 
- **FEFO stock engine**: auto-sells earliest-expiring batches first
- **Expiry gate at POS**: expired batches blocked, near-expiry needs confirmation + auto discount
- **POS sale screen**: barcode / batch input, keyboard-wedge scanner ready, void + restock
- **Inventory**: items, batches, locations, low-stock + expiring-within alerts
- **Suppliers + purchase orders**: reorder suggestions
- **Roles + audit**: Admin / Cashier login (SHA-256) with audit log
- **Reports + CSV**: expired / near-expiry / low-stock / stock value, import-export CSV
- **Offline**: saves to local `expiry.db`, no internet needed
 
##  How to run
 
**Need:** JDK 17 or newer. Check with:
 
```
java -version
```
 
**Windows  easiest:**
```
double-click compile_run.bat
```
 
**Mac / Linux:**
```bash
chmod +x compile_run.sh
./compile_run.sh
```
 
**Manual (any OS):**
 
PowerShell (Windows):
```powershell
mkdir out -Force
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out com.expiryengine.app.Main
```
 
Bash (Mac/Linux):
```bash
javac -d out $(find src -name "*.java")
java -cp out com.expiryengine.app.Main
```
 
Or in VS Code: open `src/com/expiryengine/app/Main.java` → press **Run**.
 
##  Demo logins (created on first run)
 
| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Cashier | `cashier` | `cashier123` |
 
Demo data included: medicines, dairy, grocery + sample batches (some near-expired / expired for testing the block).
 
## Project layout
 
```
com/expiryengine/src
  app/          Main.java (entry point, seeds demo data)
  domain/       Item, Batch, Sale, Supplier, User, ...
  service/      Inventory (FEFO), SaleService, DiscountService, ReportService, ...
  persistence/  DataStore, AuthService, CsvUtil
  ui/           LoginFrame, DashboardFrame
compile_run.bat / compile_run.sh
docs/
```
 
##  v1.0.0 release notes
 
First working release. Compiles with 0 errors, core flow tested: login → inventory → FEFO sale → save/load.
 
Download `consumable-expiration-engine.zip` from Releases, unzip, run with Java 17+.
 
## Team
 
Course project  see `docs/TEAM_DIVISION.md` for member roles.
