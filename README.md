# EventTix — Event Ticketing System

EventTix is a full-stack web-based **Event Ticketing System** developed using **Java 21, Spring Boot 3, Spring MVC, Spring Data JPA, Thymeleaf, MySQL, Maven and Bootstrap 5**.

The system allows users to browse events, register/login, book tickets, make simulated/test payments, view booking history and access their dashboard. Administrators can manage events, categories, users and bookings through a dedicated admin dashboard.

The system also implements **concurrent booking/load handling** using database-level locking, optimistic versioning and HikariCP connection pooling to prevent ticket overselling when multiple users attempt to book tickets simultaneously.

---

## 🚀 Features

### 👤 User Features

- User registration and login
- Secure authentication using Spring Security
- BCrypt password encryption
- Role-based access control
- Browse available events
- Search and filter events
- Filter events by:
  - Category
  - City
  - Date
  - Keyword
- View detailed event information
- Select ticket quantity
- Book event tickets
- Simulated Razorpay payment flow
- Payment success and failure handling
- Booking confirmation
- Booking history
- User dashboard with booking statistics
- Ticket details after successful booking

### 👨‍💼 Admin Features

- Secure admin login
- Admin dashboard
- Dashboard statistics
- Event management
  - Add event
  - Update event
  - Delete event
  - View events
- Category management
- User management
- Enable/disable users
- Delete users
- View and manage bookings
- Monitor booking status

### ⚡ Load Handling & Concurrency

The application is designed to handle concurrent ticket booking requests safely.

Implemented mechanisms include:

- **Pessimistic Row Locking**
- **Optimistic Locking using `@Version`**
- **Database transaction management**
- **Thread-safe booking service**
- **HikariCP connection pooling**
- Transaction isolation using `READ_COMMITTED`
- `REQUIRES_NEW` transaction propagation
- Ticket availability validation
- Prevention of ticket overselling
- Spring Cache for event listing and event details

When multiple users try to book the last available tickets at the same time, the database lock ensures that requests are processed safely and available tickets never become negative.

---

# 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3 | Application framework |
| Spring MVC | Web/MVC architecture |
| Spring Security | Authentication & authorization |
| Spring Data JPA | Database access |
| Hibernate | ORM |
| Thymeleaf | Server-side UI |
| MySQL 8 | Database |
| Maven | Dependency management & build |
| Bootstrap 5 | Responsive UI |
| HTML5 | Page structure |
| CSS3 | Styling |
| JavaScript | Client-side functionality |
| HikariCP | Database connection pooling |
| Razorpay | Test/simulated payment flow |
| Docker | Containerized deployment |
| Render | Cloud deployment |

---

# 📁 Project Structure

```text
Event-Ticketing-System/
│
├── .github/
│
├── database/
│   ├── schema.sql
│   └── data.sql
│
├── src/
│   ├── main/
│   │   │
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── eventticket/
│   │   │           │
│   │   │           ├── config/
│   │   │           │   ├── SecurityConfig.java
│   │   │           │   ├── CacheConfig.java
│   │   │           │   ├── DataSeeder.java
│   │   │           │   └── WebConfig.java
│   │   │           │
│   │   │           ├── controller/
│   │   │           │   ├── AdminBookingController.java
│   │   │           │   ├── AdminCategoryController.java
│   │   │           │   ├── AdminDashboardController.java
│   │   │           │   ├── AdminEventController.java
│   │   │           │   ├── AdminUserController.java
│   │   │           │   ├── AuthController.java
│   │   │           │   ├── BookingController.java
│   │   │           │   ├── DashboardController.java
│   │   │           │   ├── EventController.java
│   │   │           │   ├── PaymentController.java
│   │   │           │   └── HomeController.java
│   │   │           │
│   │   │           ├── entity/
│   │   │           │   ├── User.java
│   │   │           │   ├── Event.java
│   │   │           │   ├── Category.java
│   │   │           │   ├── Booking.java
│   │   │           │   ├── Payment.java
│   │   │           │   └── Enums
│   │   │           │
│   │   │           ├── repository/
│   │   │           ├── service/
│   │   │           ├── dto/
│   │   │           ├── security/
│   │   │           └── exception/
│   │   │
│   │   └── resources/
│   │       ├── database/
│   │       │   ├── schema.sql
│   │       │   └── data.sql
│   │       │
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── images/
│   │       │
│   │       ├── templates/
│   │       │   ├── admin/
│   │       │   ├── auth/
│   │       │   ├── fragments/
│   │       │   └── error/
│   │       │
│   │       └── application.properties
│   │
├── Dockerfile
├── pom.xml
├── README.md
└── .gitignore
---
## 📋 Prerequisites

Before running the project, install:

JDK 21
Maven 3.8+
MySQL 8.x
Git
Internet connection for downloading Maven dependencies

Optional:

Razorpay Test Account
Docker
Render account for deployment

Verify Java:

java -version

Verify Maven:

mvn -version
---
🗄️ Database Setup

The project includes SQL scripts for creating and seeding the database.

database/
├── schema.sql
└── data.sql
schema.sql

Creates the required database tables such as:

Users
Categories
Events
Bookings
Payments
data.sql

Contains initial/demo data including:

Admin account
Demo user
Event categories
Sample events

The same SQL files are also available inside:

src/main/resources/database/

Spring Boot automatically executes these scripts during application startup.
---
⚙️ Database Configuration

Open:

src/main/resources/application.properties

For local MySQL configuration:

spring.datasource.url=jdbc:mysql://localhost:3306/event_ticketing_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root

Update the username and password according to your MySQL installation.

The database name is:

event_ticketing_db
---
▶️ Running the Project Locally
Step 1 — Clone the repository
git clone https://github.com/Bhumika1604/Event-Ticketing-Platform-with-load-Handling-.git
Step 2 — Open the project
cd Event-Ticketing-Platform-with-load-Handling-
Step 3 — Build the project
mvn clean install
Step 4 — Run the Spring Boot application
mvn spring-boot:run

Or run the generated JAR:

java -jar target/*.jar
Step 5 — Open the application
http://localhost:8080
---
🔐 Demo Login Credentials
Admin
Email: admin@eventticket.com
Password: admin123
User
Email: user@eventticket.com
Password: user123

For production use, change demo credentials and configure secure secrets.
---

💳 Payment Configuration

The project supports a simulated/test payment workflow.

Payment simulation can be enabled using:

payment.simulation.enabled=true

The application supports the complete demo flow:

Select Event
      ↓
Select Ticket Quantity
      ↓
Create Booking
      ↓
Create Payment Order
      ↓
Payment
      ↓
Payment Success
      ↓
Booking Confirmed
      ↓
Ticket Availability Updated

Razorpay test credentials can be configured if real test gateway integration is required.

razorpay.key.id=YOUR_TEST_KEY
razorpay.key.secret=YOUR_TEST_SECRET

Never commit real API keys or passwords to GitHub.
---

📧 Email Configuration

Email confirmation is optional and disabled by default.

To enable email:

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password

app.mail.enabled=true

For normal demo usage:

app.mail.enabled=false
---
🔒 Security

The application uses Spring Security for authentication and authorization.

Security features include:

Login/logout
BCrypt password hashing
Role-based authorization
Protected admin routes
Protected booking routes
User-specific booking access
Admin-only management functions

Roles:

ROLE_USER
ROLE_ADMIN
---
⚡ Load Handling Architecture

One of the important features of EventTix is safe concurrent ticket booking.

Problem

Suppose an event has:

Available Tickets = 1

and two users try to book the final ticket at almost the same time.

Without proper concurrency handling, both requests could successfully book the ticket, resulting in:

Available Tickets = -1

This is called ticket overselling.

Solution

The system uses:

User Request
     ↓
Booking Service
     ↓
Database Transaction
     ↓
Pessimistic Row Lock
     ↓
Check Available Tickets
     ↓
Decrease Tickets
     ↓
Create Booking
     ↓
Commit Transaction

The event row is locked using:

@Lock(LockModeType.PESSIMISTIC_WRITE)

which results in database-level row locking.

Additional mechanisms include:

@Version optimistic locking
@Transactional
READ_COMMITTED isolation
REQUIRES_NEW
Synchronized booking method
HikariCP connection pool
Ticket availability validation
HikariCP Configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000

This allows the application to efficiently manage multiple database connections under concurrent requests.
---
📊 Load Handling Testing

The booking system can be tested using a load-testing tool such as Apache JMeter.

Example test scenario:

Event Available Tickets = 100

Concurrent Users = 20

Each User → Books 1 Ticket

Expected result:

Initial Tickets:     100
Successful Bookings: 20
Remaining Tickets:    80

The important validation is:

Available Tickets >= 0

and the number of successful bookings must never exceed the available ticket capacity.

This demonstrates that the system is designed to prevent overselling during concurrent booking requests.
---
🧠 Caching

Spring Cache is used for frequently accessed event data.

Cached operations include:

Active event listing
Event details

Caches are evicted when events are:

Created
Updated
Deleted

This reduces unnecessary database queries and improves application performance.
---
🎨 User Interface

The application uses a responsive dark glassmorphism UI.

Main UI technologies:

HTML5
CSS3
Bootstrap 5
JavaScript
Thymeleaf

The interface includes:

Responsive navigation
Event cards
Search/filter controls
Dashboard cards
Admin sidebar
Booking forms
Payment pages
Responsive tables
Event details pages
---
☁️ Deployment

The application can be deployed using Docker-compatible hosting platforms such as Render.

The repository includes a:

Dockerfile
Docker Build
docker build -t event-ticketing-system .
Run Docker Container
docker run -p 8080:8080 event-ticketing-system

For cloud deployment, configure environment variables for:

DATABASE_URL
DATABASE_USERNAME
DATABASE_PASSWORD

and any required payment/email configuration.

Do not hardcode production database credentials or API secrets in source code.
---
🌐 Deployment Architecture
                Internet
                    │
                    ▼
              Render Server
                    │
                    ▼
        Spring Boot Application
                    │
        ┌───────────┴───────────┐
        │                       │
        ▼                       ▼
   Thymeleaf UI          Spring Security
        │
        ▼
   Booking Service
        │
        ▼
     MySQL DB
        │
        ├── Users
        ├── Events
        ├── Bookings
        └── Payments
---
🔄 Booking Workflow
User Login
    ↓
Browse Events
    ↓
Select Event
    ↓
Choose Quantity
    ↓
Create Pending Booking
    ↓
Lock Event Row
    ↓
Check Ticket Availability
    ↓
Decrease Available Tickets
    ↓
Create Payment Order
    ↓
Payment Success
    ↓
Confirm Booking
    ↓
Update Dashboard
    ↓
Update Booking History
    ↓
Ticket Confirmed
---
📌 Main Modules
Public Module
Home
Events
Event Details
About
Contact
Authentication Module
Registration
Login
Logout
Role-based access
User Module
Dashboard
Event booking
Payment
Booking history
Ticket details
Admin Module
Dashboard
Event CRUD
Category CRUD
User management
Booking management
Payment Module
Payment order creation
Payment success
Payment failure
Booking confirmation
Load Handling Module
Pessimistic locking
Optimistic locking
Transaction management
Connection pooling
Ticket availability protection
---
🧪 Testing

The project can be tested at multiple levels:

Functional Testing

Test:

Registration
Login
Event browsing
Event search
Event filtering
Ticket booking
Payment
Booking history
Admin operations
Concurrency Testing

Use concurrent booking requests to verify:

Tickets are not oversold
Available tickets never become negative
Transactions remain consistent
Multiple users can access the system safely
Database Testing

Verify:

User records
Event records
Booking records
Payment records
Ticket availability
Foreign-key relationships
---
📂 Important Files
File	Purpose
pom.xml	Maven dependencies and project configuration
Dockerfile	Docker deployment configuration
application.properties	Application and database configuration
schema.sql	Database schema
data.sql	Initial/demo data
SecurityConfig.java	Spring Security configuration
BookingServiceImpl.java	Booking and concurrency logic
PaymentServiceImpl.java	Payment processing
EventRepository.java	Event database operations
BookingRepository.java	Booking database operations
---
🚀 Future Enhancements

Possible future improvements include:

Real-time seat availability
Redis-based distributed locking
Redis caching
WebSocket notifications
QR-code based ticket verification
PDF ticket generation
Advanced analytics
Email/SMS notifications
Kubernetes deployment
CI/CD pipeline
Distributed load testing
Real payment gateway production integration
---
🤝 Contributing

Contributions are welcome.

1. Fork the repository
2. Clone your fork
git clone <your-fork-url>
3. Create a feature branch
git checkout -b feature-name
4. Make your changes
5. Commit your changes
git add .
git commit -m "Add new feature"
6. Push the branch
git push origin feature-name
7. Create a Pull Request
---
⚠️ Security Notes

Never commit:

Database passwords
Razorpay secret keys
Gmail app passwords
Production credentials
API tokens

Use environment variables for sensitive production configuration.
---

📄 License

This project is open source and can be used for educational and learning purposes.

If you use or modify this project, please provide appropriate credit to the original project.
---
👩‍💻 Author

Bhumika Patil

GitHub:

https://github.com/Bhumika1604
