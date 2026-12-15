# Cafe Management Web

This Java-only browser application uses Vaadin for the interface and reuses the cafe system's Java/MySQL data layer. It opens on a responsive public cafe landing page, with sign-in, registration, point-of-sale ordering, and bill/receipt history.

## Requirements

- Java 17+
- Maven 3.9+
- MySQL with an existing database named `cms`

The app creates the `user`, `cafe_bill`, and `cafe_bill_item` tables on startup and updates the registered mobile-number column to support international numbers. It does not create the MySQL database itself.

## Run locally

From this directory:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/cms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
mvn spring-boot:run
```

Open `http://localhost:8080` for the public home page. Sign in at `/login`, register at `/register`, and open the protected order and bills area at `/pos`. `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` default to a local MySQL setup if omitted. The server uses the host-provided `PORT` value when deploying.

## Deploy

Build and run the included Docker image, or connect this GitHub repository to a host that supports Docker. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the host's environment settings and point them at a reachable cloud MySQL database. The database named in `DB_URL` must already exist.

```powershell
docker build -t cafe-management-web .
docker run --rm -p 8080:8080 `
  -e DB_URL="jdbc:mysql://host:3306/cms?useSSL=true&serverTimezone=UTC" `
  -e DB_USERNAME="your-user" `
  -e DB_PASSWORD="your-password" `
  cafe-management-web
```

The desktop Swing app remains in `src/cafe/management/system`; the Maven web build excludes those desktop screens and starts `cafe.management.web.CafeWebApplication`.
