# Database connection helper (Java)

This small example provides a simple JDBC helper to connect to a MySQL/MariaDB database.

Files added:

- `pom.xml` — minimal Maven project with MySQL JDBC dependency.
- `src/main/java/com/projectwarehouse/db/DatabaseConnection.java` — utility class with `getConnection()` and a `main()` test.
- `src/main/resources/db.properties` — sample properties file (fallback if environment variables are not set).

Configuration

1. Preferred: set environment variables (recommended):

   - `DB_URL` (e.g. `jdbc:mysql://localhost:3306/your_db?serverTimezone=UTC&useSSL=false`)
   - `DB_USER`
   - `DB_PASSWORD`

2. Or edit `src/main/resources/db.properties` and set `db.url`, `db.user`, and `db.password`.

Build and run

From the project root (`C:\xampp\htdocs\project_warehouse`) run:

```powershell
# build
mvn -DskipTests package

# run the test main (after build)
java -cp target/project-warehouse-1.0-SNAPSHOT.jar;target/lib/* com.projectwarehouse.db.DatabaseConnection
```

Notes

- This example expects a MySQL-compatible database (XAMPP ships MariaDB) and uses the MySQL Connector/J driver.
- If you want to integrate this into an existing project, move the class into your package structure and wire configuration through your application's config system.
