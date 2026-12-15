# Student Management System

A Java learning project for creating, reading, updating, and deleting student records. Start with plain JDBC and MySQL to see how the database operations work, then run the same CRUD operations as a Spring Boot REST API. Both phases use the same MySQL table, so a record created in the CLI can be read through the API.

## Phase 1: Java + JDBC + MySQL

Open [`StudentDao.java`](jdbc-crud/src/main/java/dev/studentrecords/jdbc/StudentDao.java) to follow the SQL, parameter binding, result mapping, and resource handling. [`StudentCli.java`](jdbc-crud/src/main/java/dev/studentrecords/jdbc/StudentCli.java) exposes those operations as terminal commands.

### Set up MySQL

Requirements: JDK 17 or newer, Maven 3.6.3 or newer, and a local MySQL server. Run as a MySQL administrator from the repository root. Use your own local password in place of the placeholder.

```sql
CREATE DATABASE student_management CHARACTER SET utf8mb4;
CREATE USER 'student_app'@'localhost' IDENTIFIED BY 'replace-with-your-local-password';
GRANT SELECT, INSERT, UPDATE, DELETE ON student_management.* TO 'student_app'@'localhost';
USE student_management;
SOURCE database/schema.sql;
```

In your shell, set the credentials without adding them to source control. These examples use Bash:

```bash
export DB_URL='jdbc:mysql://localhost:3306/student_management'
export DB_USER='student_app'
read -rsp 'Local MySQL password: ' DB_PASSWORD; echo
export DB_PASSWORD
```

### Run the CLI

From the repository root, use the ID printed by `create` in place of `1` if it differs:

```bash
mvn -q -f jdbc-crud/pom.xml compile exec:java -Dexec.args='create "Asha Sharma" asha@example.com CSE'
mvn -q -f jdbc-crud/pom.xml compile exec:java -Dexec.args='list'
mvn -q -f jdbc-crud/pom.xml compile exec:java -Dexec.args='get 1'
mvn -q -f jdbc-crud/pom.xml compile exec:java -Dexec.args='update 1 "Asha Sharma" asha@example.com IT'
mvn -q -f jdbc-crud/pom.xml compile exec:java -Dexec.args='delete 1'
```

### Test without MySQL

```bash
mvn -f jdbc-crud/pom.xml test
```

The JUnit tests run against H2 in MySQL compatibility mode and cover create, read, list, update, delete and missing IDs. The app itself uses MySQL. Use sample data only.

## Phase 2: Spring Boot REST API

Use the same schema and environment variables from Phase 1, then run:

```bash
mvn -f spring-boot-api/pom.xml spring-boot:run
```

The API listens on `127.0.0.1:8080`. It is a local learning project without authentication. Do not expose it to the internet or use real student data.

| Operation | Method and path | Success |
| --- | --- | --- |
| Create | `POST /api/students` | `201 Created` with `Location` and student JSON |
| List | `GET /api/students` | `200 OK` with a JSON array |
| Read one | `GET /api/students/{id}` | `200 OK` with student JSON |
| Replace fields | `PUT /api/students/{id}` | `200 OK` with updated student JSON |
| Delete | `DELETE /api/students/{id}` | `204 No Content` |

A missing student returns `404` for read, update and delete. Malformed input or invalid fields return `400`. `PUT` takes the complete set of editable fields.

```bash
curl -i -X POST http://127.0.0.1:8080/api/students \
  -H 'Content-Type: application/json' \
  -d '{"name":"Asha Sharma","email":"asha@example.com","program":"CSE"}'
curl -i http://127.0.0.1:8080/api/students
```

### How the two versions compare

- **JDBC:** the CLI calls `StudentDao`, which writes SQL, binds values, and maps database rows by hand.
- **Spring Boot:** `StudentController` receives HTTP requests, `StudentService` handles operations in transactions, and `StudentRepository` uses Spring Data JPA. Hibernate maps the `Student` entity and handles database interaction through JDBC underneath.
- **Same database:** `database/schema.sql` creates the shared table. Spring Boot validates the schema; it does not create, update, or drop your local tables when it starts.

Run the Spring Boot tests with `mvn -f spring-boot-api/pom.xml test`. They use MockMvc and H2 in MySQL compatibility mode to exercise the API and shared schema without a MySQL server.
