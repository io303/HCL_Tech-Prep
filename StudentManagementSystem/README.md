# Student Management System (Java + JDBC + MySQL)

A menu-driven CRUD application for HCLTech training practice.

## Requirements
- JDK 17 or later
- Maven
- MySQL Server and MySQL Workbench (or MySQL CLI)

## 1. Create the database
Run `database.sql` in MySQL Workbench.

## 2. Configure database credentials
Open `src/main/java/com/hcl/student/DBConnection.java` and update:
- `USER`
- `PASSWORD`

The default database URL uses `localhost:3306` and database `student_db`.

## 3. Open and run
1. Open the extracted `StudentManagementSystem` folder in IntelliJ IDEA.
2. Import/reload it as a Maven project.
3. Wait for Maven to download MySQL Connector/J.
4. Run `com.hcl.student.Main`.

Alternatively, from the project directory:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.hcl.student.Main"
```
If you use the command above, add the Maven Exec plugin to `pom.xml`, or run the `Main` class directly from IntelliJ.

## Menu
1. Add Student
2. View Student
3. Update Student
4. Delete Student
5. Exit

Student fields: roll number, name, marks (0–100).

## Notes
- `StudentDAO` contains SQL/database operations.
- `StudentService` provides the service layer.
- `StudentNotFoundException` is the custom checked exception.
- Java Util Logging writes application events to the console and `student-management.log`.
- The app uses `PreparedStatement` for parameterized SQL and try-with-resources to close JDBC resources.
