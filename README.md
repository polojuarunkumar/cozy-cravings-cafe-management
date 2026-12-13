# Cozy Cravings

Cafe management system: Java 21, Spring Boot, MySQL 8, plain HTML/CSS/JS.

## Run
Needs JDK 21, Maven and a running MySQL 8. The database is created automatically.

    export DB_USER=root DB_PASSWORD=yourpassword    # PowerShell: $env:DB_PASSWORD="yourpassword"
    mvn test
    mvn spring-boot:run

Open http://localhost:8080

## Demo accounts
| Role    | Email              | Password   |
|---------|--------------------|------------|
| Admin   | admin@cozy.local   | admin123   |
| Kitchen | kitchen@cozy.local | kitchen123 |
| Cashier | cashier@cozy.local | cashier123 |

Customers register themselves. The login and register pages have Customer, Employee and Admin buttons,
and an account only logs in through its own button.

Staff and admin sign-ups need an access code (defaults `STAFF2026` and `ADMIN2026`; change them with
the `STAFF_CODE` and `ADMIN_CODE` environment variables). Admins can also add employees from the dashboard.

## QR table ordering
Phones can't open `localhost`. Set your computer's network address before starting, then
get each table's QR code from the admin dashboard (phone must be on the same Wi-Fi):

    export BASE_URL=http://192.168.1.10:8080

## Notes
- If you ran an earlier version, drop the `cozy_cravings` database first so the new menu loads.
- Food pictures are in `src/main/resources/static/img`; replace them with larger photos for a sharper look.
- Passwords are stored in plain text. Use dummy accounts on a trusted network only.
- Inventory is tracked as stock per menu item.
- Tax is 5% (`app.tax-percent`).
