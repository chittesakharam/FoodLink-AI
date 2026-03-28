# FoodLink-AI

**AI-Powered Food Waste Management & Redistribution System**

FoodLink-AI is a full-stack Spring Boot and Bootstrap web application that aims to reduce food waste by connecting food donors (Hotels, Event Organizers, Hostels) with nearby NGOs and shelters seamlessly. The AI component simulates freshness testing and expiry prediction.

---

## 🛠 Features

* **Admin Dashboard:** View overall statistics, user metrics, and donation statuses using Chart.js visualizations.
* **Donor Flow:** Hoteliers/Individuals can register and upload details of surplus food along with images. The system evaluates the image and description using a mock AI Engine to estimate quantity and shelf-life.
* **NGO Flow:** Shelters/NGOs have access to a dashboard displaying nearby food deposits. They can interact by requesting to pick up food items.
* **Location Engine:** Leverages the Haversine formula to find nearby resources.
* **Notification System:** In-app triggers act as dispatchers between donors and NGOs seamlessly.

---

## 🧩 Technology Stack

* **Backend:** Java 17, Spring Boot 3.2.4, Spring Data JPA, Spring Web MVC
* **Frontend:** Thymeleaf Templates, HTML5, CSS3, JavaScript, Bootstrap 5, FontAwesome
* **Database:** MySQL 8+
* **Build Tool:** Maven

---

## 🚀 Setup & Installation Steps

### Prerequisites
1. Install JDK 17 or higher.
2. Install Apache Maven (if not bundled with IDE).
3. Install and run MySQL Server locally on port 3306.

### 1. Database Configuration
Open MySQL console or a client like Workbench/DBeaver. The application automatically creates the database if configured via `application.properties`, but you must ensure the root credentials match `application.properties`:
```sql
-- The Spring Boot app will auto-run this if it doesn't exist:
CREATE DATABASE IF NOT EXISTS foodlink_db;
```

Update your `src/main/resources/application.properties` with your database credentials if they differ from the defaults:
```properties
spring.datasource.username=root
spring.datasource.password=root
```

### 2. Build the Application
Navigate to the project root directory where the `pom.xml` exists.
```bash
mvn clean install
```

### 3. Run the Application
Execute the Spring Boot command to start the embedded Tomcat server.
```bash
mvn spring-boot:run
```
Or run the `FoodLinkAiApplication.java` from your favorite IDE (IntelliJ, Eclipse, VS Code).

---

## 💻 Usage & Testing Walkthrough

1. Check that the console logs show `Tomcat started on port(s): 8080 (http)`.
2. Open your web browser and go to `http://localhost:8080/`. You will see the beautiful glassmorphism-themed landing page.
3. Click on **Join the Cause** or Register.

### Walkthrough Scenario:
*   **Step 1:** Register as an **Admin** via `http://localhost:8080/auth/register`. Set your role to "Admin".
*   **Step 2:** Register an **NGO** account.
*   **Step 3:** Register a **Donor** account and login.
*   **Step 4:** From the Donor dashboard, click "Upload Surplus Food", fill out a mock image, and submit. Look at the simulated AI metrics returned.
*   **Step 5:** Logout, and login as the NGO you created in Step 2. Accept the food donation.
*   **Step 6:** Login as Admin to view the analytics charts update dynamically.

---

## 🗄 Sample SQL Queries (Generated under the hood)

```sql
-- Fetching all NGOs:
SELECT * FROM users WHERE role = 'NGO';

-- Haversine approximate filtering (Spring Data fetches & processes via service logic):
-- However, an exact raw SQL haversine limit looks like this:
SELECT u.*, 
  (6371 * acos(cos(radians(28.7041)) * cos(radians(l.latitude)) * cos(radians(l.longitude) - radians(77.1025)) + sin(radians(28.7041)) * sin(radians(l.latitude)))) AS distance 
FROM users u 
JOIN locations l ON u.id = l.user_id 
HAVING distance < 15 ORDER BY distance;
```

Enjoy using FoodLink AI to eliminate food waste!
