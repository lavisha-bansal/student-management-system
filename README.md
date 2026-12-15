# Student Management System

A Java learning project for creating, reading, updating, and deleting student records. Start with plain JDBC and MySQL to see how the database operations work.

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
