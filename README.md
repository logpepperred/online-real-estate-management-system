# EstateHub – Online Real Estate Management System

A Java-based web application designed to simplify property listing, rental management, tenant applications, and real estate operations through a centralized platform.

## Project Overview

EstateHub provides a web-based platform connecting property managers, tenants, and administrators. It supports property discovery, rental applications, property inquiries, appointment scheduling, and management of rental-related activities.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3 | Application framework |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| JDBC | Database connectivity |
| Thymeleaf | Server-side web pages |
| Bootstrap 5 | Responsive user interface |
| Maven | Build and dependency management |
| H2 Database | Default local database |
| MySQL | Alternative database |

## Main Modules

### 1. Tenant Module
- Tenant dashboard
- Property browsing
- Rental applications
- Property inquiries
- Appointment management
- Rental agreement viewing
- Profile management
- Notifications

### 2. Property Manager Module
- Manager dashboard
- Property management
- Tenant application management
- Inquiry management
- Appointment management
- Rental agreement management

### 3. Administrator Module
- Admin dashboard
- User management
- Property management
- Application management
- Inquiry management
- Appointment management
- Agreement management
- Reports and analytics
- Notification management

## Project Structure

```text
online-real-estate-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/realestate/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── util/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       ├── application.properties
│   │       └── application-mysql.properties
│   └── test/
├── database/
│   └── schema.sql
├── docs/
│   ├── er-diagram.md
│   └── images/
├── .env.example
├── .gitignore
├── pom.xml
├── README.md
└── run.sh
```

## Prerequisites

Before running the project, install:

- Java Development Kit (JDK) 21
- Apache Maven
- Git
- A web browser

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/logpepperred/online-real-estate-management-system.git
```

### 2. Navigate to the Project

```bash
cd online-real-estate-management-system
```

### 3. Configure the Database

The default configuration uses an H2 file-based database. No separate database installation is required for the default setup.

The application stores its local database files in the `data/` directory.

For MySQL, configure the required environment variables:

- `MYSQL_URL`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`

Then activate the MySQL profile.

### 4. Run the Application

Using the provided script:

```bash
chmod +x run.sh
./run.sh
```

Alternatively, use Maven:

```bash
mvn spring-boot:run
```

### 5. Open the Application

Visit:

http://localhost:8080

## Running Tests

Execute the following command:

```bash
mvn clean test
```

## Database Documentation

The project includes:

- Database schema: `database/schema.sql`
- Entity relationship documentation: `docs/er-diagram.md`
- Entity relationship diagram: `docs/images/er-diagram.svg`

## Application Screenshots

Screenshots of the application are available in:

`docs/images/screenshots/`

## Security Notes

- Local database files and environment-specific configuration are excluded from version control.
- Configure your own database credentials when using MySQL.
- Change demo account passwords before any production deployment.
- The default H2 configuration is intended for local development and demonstration.

## Author

**Lalit Kumar**

## GitHub Repository

https://github.com/logpepperred/online-real-estate-management-system

---

*EstateHub – Online Real Estate Management System*  
*Academic Project*
