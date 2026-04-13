# Online Course Registration System

A complete mini project for an online course registration system using **Java**, **Spring Boot**, **MySQL**, and **Swing GUI**. This system allows students to register for courses, manage enrollments, and process payments.

## Features

### Core Features
- **User Authentication & Authorization**
  - User registration (Student, Instructor, Admin roles)
  - Login with JWT token-based authentication
  - Role-based access control

- **Course Management**
  - View available courses
  - Search courses by keyword or category
  - Browse course details (price, duration, instructor, capacity)
  - Instructors can create and manage courses

- **Student Enrollment**
  - Enroll in available courses
  - View enrollment status
  - Track course progress
  - Earn certificates on course completion
  - Drop courses if needed

- **Payment Processing**
  - Initiate payments for course enrollment
  - Multiple payment method support (Credit Card, Debit Card, Net Banking, Wallet)
  - Payment confirmation and tracking
  - Refund processing

- **GUI Desktop Application**
  - User-friendly Swing GUI
  - Dashboard with multiple tabs
  - Real-time course browsing
  - Payment and enrollment management

## Technology Stack

### Backend
- **Spring Boot** (REST API)
- **Spring Security** (Authentication & Authorization)
- **JWT** (JSON Web Tokens)
- **Spring Data JPA** (ORM)
- **MySQL** (Relational Database)

### Frontend
- **Java Swing** (Desktop GUI)
- **HttpURLConnection** (REST client)
- **JSON** (Data format)

### Build Tool
- **Maven**

## Project Structure

```
course-registration-system/
├── pom.xml                          # Maven configuration
├── src/main/
│   ├── java/com/onlinecourse/
│   │   ├── CourseRegistrationApplication.java    # Main app entry point
│   │   ├── controller/              # REST API endpoints
│   │   │   ├── AuthController.java
│   │   │   ├── CourseController.java
│   │   │   ├── EnrollmentController.java
│   │   │   └── PaymentController.java
│   │   ├── service/                 # Business logic
│   │   │   ├── AuthService.java
│   │   │   ├── CourseService.java
│   │   │   ├── EnrollmentService.java
│   │   │   └── PaymentService.java
│   │   ├── entity/                  # Database entities
│   │   │   ├── User.java
│   │   │   ├── Course.java
│   │   │   ├── Enrollment.java
│   │   │   └── Payment.java
│   │   ├── repository/              # Data access layer
│   │   │   ├── UserRepository.java
│   │   │   ├── CourseRepository.java
│   │   │   ├── EnrollmentRepository.java
│   │   │   └── PaymentRepository.java
│   │   ├── dto/                     # Data transfer objects
│   │   │   ├── LoginRequest.java
│   │   │   ├── LoginResponse.java
│   │   │   ├── RegisterRequest.java
│   │   │   ├── CourseDTO.java
│   │   │   ├── EnrollmentDTO.java
│   │   │   └── PaymentDTO.java
│   │   ├── security/                # JWT & Security
│   │   │   ├── JwtTokenProvider.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   ├── config/                  # Configuration
│   │   │   └── SecurityConfig.java
│   │   └── gui/                     # Swing GUI
│   │       ├── GuiApplication.java
│   │       ├── ApiClient.java
│   │       ├── LoginFrame.java
│   │       ├── RegisterFrame.java
│   │       └── DashboardFrame.java
│   └── resources/
│       └── application.yml           # Application configuration
├── database_schema.sql              # MySQL database schema
└── README.md                        # This file
```

## Prerequisites

- **Java 17+**
- **MySQL 8.0+**
- **Maven 3.6+**

## Installation & Setup

### Step 1: Clone or Download the Project

```bash
cd course-registration-system
```

### Step 2: Create MySQL Database

1. Open MySQL command line or MySQL Workbench
2. Run the SQL script to create the database:

```bash
mysql -u root -p < database_schema.sql
```

Or copy the contents of `database_schema.sql` and execute in MySQL:

3. Verify the database creation:
```sql
USE course_registration_db;
SHOW TABLES;
```

### Step 3: Update Database Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/course_registration_db
    username: root              # Your MySQL username
    password: password          # Your MySQL password
```

### Step 4: Build the Project

```bash
mvn clean install
```

### Step 5: Run the Backend Server

```bash
mvn spring-boot:run
```

The backend API will start at `http://localhost:8080/api`

### Step 6: Run the GUI Application (in a new terminal)

```bash
mvn exec:java -Dexec.mainClass="com.onlinecourse.gui.GuiApplication"
```

Or compile and run:

```bash
mvn compile
java -cp target/classes:target/dependency/* com.onlinecourse.gui.GuiApplication
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login and get JWT token

### Courses
- `GET /api/courses/available` - Get all available courses
- `GET /api/courses/{courseId}` - Get course details
- `GET /api/courses/search?keyword=java` - Search courses
- `GET /api/courses/category/{category}` - Get courses by category
- `POST /api/courses` - Create course (Instructor only)
- `PUT /api/courses/{courseId}` - Update course
- `DELETE /api/courses/{courseId}` - Delete course

### Enrollments
- `POST /api/enrollments/enroll?studentId={id}&courseId={id}` - Enroll student
- `GET /api/enrollments/student/{studentId}` - Get student enrollments
- `GET /api/enrollments/course/{courseId}` - Get course enrollments
- `PUT /api/enrollments/{enrollmentId}/progress?completionPercentage={percent}` - Update progress
- `DELETE /api/enrollments/{enrollmentId}` - Drop course

### Payments
- `POST /api/payments/initiate?studentId={id}&courseId={id}&paymentMethod={method}` - Initiate payment
- `POST /api/payments/{paymentId}/confirm?transactionId={id}` - Confirm payment
- `GET /api/payments/student/{studentId}` - Get student payments
- `POST /api/payments/{paymentId}/refund` - Refund payment

## Sample Test Credentials

After running the database setup, you can use:

**Instructor Account:**
- Email: instructor@example.com
- Password: password (or set your own)

**Create Student Account:**
- Use the Register button in the GUI

## GUI Application Usage

### Login/Registration
1. Launch the GUI application
2. Register a new account or login with existing credentials

### Browse Courses
1. Go to "Available Courses" tab
2. Search for courses using keywords
3. View course details

### Enroll in Courses
1. Select a course from the available courses list
2. Click "Enroll" button
3. Proceed with payment

### Manage Enrollments
1. View "My Enrollments" tab
2. Track course progress
3. View certificate status

### Payment Management
1. View "My Payments" tab
2. Track payment status
3. View payment history

## Database Schema

### Users Table
- Stores user information (students, instructors, admins)
- Email and username are unique
- Password stored with BCrypt encryption

### Courses Table
- Course information and details
- Links to instructor
- Tracks enrollment capacity

### Enrollments Table
- Student-course relationships
- Tracks progress and certificate status
- Prevents duplicate enrollments

### Payments Table
- Payment records for course registrations
- Multiple payment statuses
- Transaction tracking

## Security Features

1. **JWT Authentication** - Secure token-based authentication
2. **Password Encryption** - BCrypt password hashing
3. **Role-Based Access Control** - Different permissions for roles
4. **CORS Configuration** - Cross-origin resource sharing

## Running Tests

```bash
mvn test
```

## Troubleshooting

### Database Connection Error
- Verify MySQL is running
- Check database credentials in `application.yml`
- Ensure database is created

### Port 8080 Already in Use
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### GUI Application Won't Start
- Ensure backend server is running on port 8080
- Check Java version (17+)
- Enable Java Swing if running on Linux with WSL

## Future Enhancements

- Video streaming for course content
- Discussion forums and messaging
- Student assignments and quizzes
- Automated certificate generation
- Email notifications
- Admin dashboard
- Analytics and reporting
- Mobile app integration

## License

This project is open source and available for educational purposes.

## Author

Created as a Mini Project for Online Course Registration System

---

**Happy Learning!** 🎓
