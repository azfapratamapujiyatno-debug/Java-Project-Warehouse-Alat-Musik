# Java Project Warehouse - Alat Musik 🎵

A Java-based Warehouse Management System for Musical Instruments with GUI interface and MySQL database integration.

## 📋 PROJECT WAREHOUSE

### Overview
- **Project Name**: Java Project Warehouse - Alat Musik (Musical Instruments)
- **Type**: Desktop Application with Database Backend
- **Technology Stack**: Java Swing, Maven, MySQL/MariaDB, JDBC
- **Purpose**: Manage warehouse inventory for musical instruments
- **Location**: `C:\xampp\htdocs\project_warehouse`

### Project Structure
```
project_warehouse/
├── src/
│   └── main/
│       ├── java/com/projectwarehouse/
│       │   ├── db/
│       │   │   └── DatabaseConnection.java      (Database utility class)
│       │   └── ui/
│       │       └── InstrumentForm.java          (GUI main form)
│       └── resources/
│           ├── db.properties                     (Database config)
│           └── images/
│               └── banner.png
├── lib/                                          (External libraries)
│   └── mysql-connector-j-8.0.33.jar
├── pom.xml                                       (Maven configuration)
├── run_without_maven.ps1                         (Alternative run script)
└── README.md                                     (This file)
```

---

## 📑 OUTLINE

### Main Components

#### 1. **Database Layer** (`db/DatabaseConnection.java`)
- JDBC utility class for MySQL connectivity
- Connection pooling & management
- Configuration from environment variables or properties file
- Methods: `getConnection()`, connection testing

#### 2. **User Interface** (`ui/InstrumentForm.java`)
- Java Swing-based GUI
- Custom rounded buttons and panels
- Instrument inventory management interface
- Features: Add, Edit, Delete, View instruments

#### 3. **Configuration** (`db.properties`)
- Database connection parameters
- URL, username, password settings
- Fallback configuration when environment variables not set

#### 4. **Build System** (`pom.xml`)
- Maven project configuration
- Dependency management (MySQL JDBC driver)
- Compilation & packaging settings

---

## ⏱️ TIMELINE

### Development Phases
- **Phase 1**: Database connectivity setup (DatabaseConnection.java)
- **Phase 2**: GUI development (InstrumentForm.java with custom components)
- **Phase 3**: Integration & testing
- **Phase 4**: Deployment & documentation
- **Phase 5**: Repository initialization & GitHub hosting

### Current Status: ✅ Complete - Repository initialized and pushed to GitHub

---

## ⚙️ VS CODE PETS

### VS Code Configuration
- **Settings Location**: `.vscode/settings.json`
- **Java Extension Support**: IntelliCode, Language Support for Java
- **Maven Support**: Maven for Java extension
- **Debugger**: Java Debugger extension ready

### Recommended VS Code Extensions
- Extension Pack for Java
- Maven for Java
- Debugger for Java
- Git Graph
- REST Client (for API testing)

---

## ☕ JAVA PROJECTS

### Project Details
- **Package Name**: `com.projectwarehouse`
- **Main Classes**:
  - `com.projectwarehouse.db.DatabaseConnection` - Database utility
  - `com.projectwarehouse.ui.InstrumentForm` - Main GUI application
  
### Java Version: 8+
- Supports modern Java features
- Compatible with Java 8 through Java 17+

### Key Java Features Used
- Swing GUI Framework
- JDBC for database access
- Properties file handling
- Custom component rendering (rounded buttons, panels)
- Event listeners for UI interactions

---

## 🏗️ MAVEN

### Maven Configuration (`pom.xml`)

**Project Details**:
```xml
<groupId>com.projectwarehouse</groupId>
<artifactId>project-warehouse</artifactId>
<version>1.0-SNAPSHOT</version>
```

**Dependencies**:
- MySQL Connector/J 8.0.33 (JDBC driver)

### Build Commands

#### 1. **Clean & Compile**
```powershell
mvn clean compile
```
Removes old build artifacts and compiles Java source files.

#### 2. **Package**
```powershell
mvn clean package
```
Compiles and creates JAR file in `target/` directory.

#### 3. **Skip Tests**
```powershell
mvn -DskipTests clean compile
```
Compiles without running test cases.

### Run Options

#### Option 1: Maven Compile + Direct Run (Recommended)
```powershell
mvn -DskipTests clean compile; java -cp "target/classes;lib/*" com.projectwarehouse.ui.InstrumentForm
```

#### Option 2: PowerShell Script
```powershell
.\run_without_maven.ps1
```
Direct compilation and execution without Maven.

#### Option 3: Built JAR
```powershell
mvn clean package
java -jar target/project-warehouse-1.0-SNAPSHOT.jar
```

---

## 🗄️ Database Configuration

### Environment Variables (Preferred)
Set these system environment variables:
- `DB_URL`: `jdbc:mysql://localhost:3306/warehouse_alat_musik?serverTimezone=UTC&useSSL=false`
- `DB_USER`: Your database username
- `DB_PASSWORD`: Your database password

### Alternative: Properties File
Edit `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/warehouse_alat_musik?serverTimezone=UTC&useSSL=false
db.user=root
db.password=your_password
```

### Database Setup
```sql
CREATE DATABASE warehouse_alat_musik;
-- Add your schema here
```

---

## 📦 How to Run

### Prerequisites
- Java 8 or higher installed
- MySQL/MariaDB server running (XAMPP recommended)
- Maven installed (or use `run_without_maven.ps1`)

### Steps

1. **Navigate to project directory**
   ```powershell
   cd C:\xampp\htdocs\project_warehouse
   ```

2. **Run the application**
   ```powershell
   mvn -DskipTests clean compile; java -cp "target/classes;lib/*" com.projectwarehouse.ui.InstrumentForm
   ```

3. **Application window opens** with warehouse management GUI

---

## 📝 License & Repository

- **Repository**: https://github.com/azfapratamapujiyatno-debug/Java-Project-Warehouse-Alat-Musik
- **Branch**: main
- **Last Updated**: May 2, 2026

---

## 🔗 Additional Resources

### Dependencies
- **MySQL JDBC Driver**: mysql-connector-j-8.0.33.jar
- **Java Version**: 8+
- **Build Tool**: Apache Maven 3.6+

### Troubleshooting
- **Connection Failed**: Check `DB_URL`, `DB_USER`, `DB_PASSWORD`
- **JAR Not Found**: Run `mvn clean compile` first
- **GUI Not Appearing**: Ensure Java GUI environment is properly set up

---

Made with ❤️ for Musical Instrument Warehouse Management
