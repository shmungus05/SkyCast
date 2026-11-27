# SkyCast — Weather Forecast & Disaster Donation Web App

SkyCast is a Jakarta EE (Servlet 6.0 / JSP) web application for real-time weather forecasts, radar maps, air quality, health & activity recommendations, weather videos, AI chat, and disaster relief donations.

## Prerequisites
- **JDK 11 or 17** (e.g., Eclipse Temurin)
- **Apache Tomcat 10.1+** (Jakarta EE 10 — Tomcat 9 is not compatible)
- **MySQL 8.0+** (or XAMPP)

## Setup & Run

### 1. Database Setup
Start MySQL and execute [`database/Database.sql`](database/Database.sql).
Update credentials in `src/main/java/com/weather/DBConnection.java` if your MySQL `root` user has a password.

### 2. Create Upload Directory
```powershell
New-Item -ItemType Directory -Force -Path "C:\WeatherUploads"
```

### 3. Optional Environment Variables
- `HF_API_KEY` — Hugging Face Inference API token (for `/chat` AI chatbot)
- `ACCUWEATHER_API_KEY` — AccuWeather API key (automatically falls back to OpenWeatherMap 3-hour forecast if unset/expired)
- `SKYCAST_SMTP_USER` & `SKYCAST_SMTP_PASS` — Gmail address & App Password for daily scheduled weather emails

### 4. Deploy & Run
**Option A — Eclipse IDE for Enterprise Java:**
1. **File → Import → General → Existing Projects into Workspace** and select this folder.
2. Add an **Apache Tomcat v10.1** server in the **Servers** tab.
3. Right-click the project → **Run As → Run on Server**.
4. Open `http://localhost:8080/pp1/`.

**Option B — Standalone Tomcat:**
1. Compile `src/main/java` into `WEB-INF/classes` with `WEB-INF/lib/*` on the classpath.
2. Deploy `src/main/webapp` (minus `jakarta.servlet-api-6.0.0.jar`) into `TOMCAT_HOME/webapps/SkyCast/`.
3. Start Tomcat and open `http://localhost:8080/SkyCast/`.

### Default Admin Account
- **Email:** `admin@gmail.com`
- **Password:** `admin123`
