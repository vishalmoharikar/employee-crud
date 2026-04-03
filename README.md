# Employee CRUD — Spring Boot + MongoDB Atlas

A production-ready REST API for Employee management built with **Spring Boot 3** and **MongoDB Atlas**.

---

## Tech Stack

| Layer        | Technology                         |
|--------------|------------------------------------|
| Framework    | Spring Boot 3.2.4                  |
| Language     | Java 17                            |
| Database     | MongoDB Atlas (cloud.mongodb.com)  |
| Build Tool   | Maven                              |
| Utilities    | Lombok, Spring Validation          |

---

## Project Structure

```
employee-crud/
├── src/main/java/com/example/employeecrud/
│   ├── EmployeeCrudApplication.java      ← Main entry point
│   ├── config/
│   │   └── MongoConfig.java              ← Auditing config
│   ├── controller/
│   │   └── EmployeeController.java       ← REST endpoints
│   ├── service/
│   │   ├── EmployeeService.java          ← Interface
│   │   └── EmployeeServiceImpl.java      ← Business logic
│   ├── repository/
│   │   └── EmployeeRepository.java       ← MongoDB queries
│   ├── model/
│   │   └── Employee.java                 ← MongoDB document
│   ├── dto/
│   │   ├── EmployeeRequest.java          ← Input DTO
│   │   ├── EmployeeResponse.java         ← Output DTO
│   │   └── ApiResponse.java              ← Generic wrapper
│   └── exception/
│       ├── GlobalExceptionHandler.java   ← Centralized errors
│       ├── ResourceNotFoundException.java
│       └── DuplicateResourceException.java
├── src/main/resources/
│   └── application.properties            ← Config (update MongoDB URI here)
└── pom.xml
```

---

## ⚙️ Setup Instructions

### Step 1 — Get MongoDB Atlas Connection String

1. Log in to [https://cloud.mongodb.com](https://cloud.mongodb.com)
2. Create a **Free Tier** cluster (M0) if you don't have one
3. Click **Connect** → **Connect your application**
4. Copy the connection string — it looks like:
   ```
   mongodb+srv://myuser:mypassword@cluster0.abcde.mongodb.net/myDatabase?retryWrites=true&w=majority
   ```
5. Also go to **Network Access** → add `0.0.0.0/0` (allow all IPs) or your specific IP

### Step 2 — Configure the Application

Open `src/main/resources/application.properties` and replace:

```properties
spring.data.mongodb.uri=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/<dbname>?retryWrites=true&w=majority
spring.data.mongodb.database=employee_db
```

With your actual credentials:

```properties
spring.data.mongodb.uri=mongodb+srv://myuser:mypassword@cluster0.abcde.mongodb.net/employee_db?retryWrites=true&w=majority
spring.data.mongodb.database=employee_db
```

### Step 3 — Build & Run

```bash
# Using Maven Wrapper
./mvnw spring-boot:run

# Or build JAR first
./mvnw clean package
java -jar target/employee-crud-1.0.0.jar
```

The application starts at: **http://localhost:8080**

---

## API Reference

Base URL: `http://localhost:8080/api/v1/employees`

### Create Employee
```
POST /api/v1/employees
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "department": "Engineering",
  "designation": "Software Engineer",
  "salary": 75000,
  "address": "Pune, Maharashtra",
  "active": true
}
```

### Get All Employees (Paginated)
```
GET /api/v1/employees?page=0&size=10&sort=firstName
```

### Get Employee by ID
```
GET /api/v1/employees/{id}
```

### Get Employee by Email
```
GET /api/v1/employees/email/john.doe@example.com
```

### Update Employee
```
PUT /api/v1/employees/{id}
Content-Type: application/json

{ ...same body as create... }
```

### Delete Employee
```
DELETE /api/v1/employees/{id}
```

### Get by Department
```
GET /api/v1/employees/department/Engineering
```

### Search by Name
```
GET /api/v1/employees/search?keyword=john
```

### Filter Active/Inactive
```
GET /api/v1/employees/active?status=true&page=0&size=10
```

### Filter by Salary Range
```
GET /api/v1/employees/salary?min=50000&max=100000
```

---

## Sample Response Format

All endpoints return a consistent envelope:

```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": {
    "id": "664abc123def456789",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "9876543210",
    "department": "Engineering",
    "designation": "Software Engineer",
    "salary": 75000.0,
    "address": "Pune, Maharashtra",
    "active": true,
    "createdAt": "2024-05-01T10:30:00",
    "updatedAt": "2024-05-01T10:30:00"
  },
  "timestamp": "2024-05-01T10:30:00"
}
```

---

## Running Tests

```bash
./mvnw test
```

---

## Common Issues

| Problem | Solution |
|---------|----------|
| `Connection refused` | Check your MongoDB Atlas URI and network access settings |
| `Authentication failed` | Verify username/password in the URI |
| `IP not whitelisted` | Add your IP (or `0.0.0.0/0`) in Atlas Network Access |
| Port 8080 in use | Change `server.port` in `application.properties` |
