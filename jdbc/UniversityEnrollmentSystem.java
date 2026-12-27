import java.sql.*;
import java.util.*;

// Custom Exceptions
class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}

class CourseFullException extends Exception {
    public CourseFullException(String message) {
        super(message);
    }
}

// 1. Abstract Class: Person
abstract class Person {
    private String name;
    private int age;

    protected Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public abstract String getDetails();
}

// 2. Class: Student (extends Person)
class Student extends Person {
    private int studentId;
    private List<String> enrolledCourses;
    private static int studentCount = 0;

    public Student(String name, int age, int studentId) throws InvalidAgeException {
        super(name, age);
        if (age < 18) {
            throw new InvalidAgeException("Invalid age");
        }
        this.studentId = studentId;
        this.enrolledCourses = new ArrayList<>();
        studentCount++;
    }

    public int getStudentId() {
        return studentId;
    }

    public void enrollCourse(String courseName) {
        enrolledCourses.add(courseName);
    }

    public List<String> getEnrolledCourses() {
        return enrolledCourses;
    }

    public static int getStudentCount() {
        return studentCount;
    }

    @Override
    public String getDetails() {
        return String.format("Student ID: %d, Name: %s, Age: %d, Courses: %s",
                studentId, getName(), getAge(), enrolledCourses.toString());
    }
}

public class UniversityEnrollmentSystem {

    // Update these credentials to match your local MySQL setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/university_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "password";

    // 3. Nested Class: Course
    public static class Course {
        private String courseName;
        private int capacity;

        public Course(String courseName, int capacity) {
            this.courseName = courseName;
            this.capacity = capacity;
        }

        public String getCourseName() {
            return courseName;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // Operation: ADD name age studentId
    public static void addStudent(Connection conn, String name, int age, int studentId) {
        try {
            Student student = new Student(name, age, studentId);
            String sql = "INSERT INTO students (student_id, name, age) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, student.getStudentId());
                pstmt.setString(2, student.getName());
                pstmt.setInt(3, student.getAge());
                pstmt.executeUpdate();
                System.out.println("Student added successfully");
            }
        } catch (InvalidAgeException e) {
            System.out.println("Invalid age");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Operation: ENROLL studentId courseName
    public static void enrollStudent(Connection conn, int studentId, String courseName) {
        String courseSql = "SELECT capacity FROM courses WHERE course_name = ?";
        String countSql = "SELECT COUNT(*) FROM enrollments WHERE course_name = ?";
        String insertSql = "INSERT INTO enrollments (student_id, course_name) VALUES (?, ?)";

        try {
            Course course = null;
            try (PreparedStatement pstmt = conn.prepareStatement(courseSql)) {
                pstmt.setString(1, courseName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        course = new Course(courseName, rs.getInt("capacity"));
                    } else {
                        System.out.println("Course not found");
                        return;
                    }
                }
            }

            int currentEnrollments = 0;
            try (PreparedStatement pstmt = conn.prepareStatement(countSql)) {
                pstmt.setString(1, courseName);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        currentEnrollments = rs.getInt(1);
                    }
                }
            }

            if (currentEnrollments >= course.getCapacity()) {
                throw new CourseFullException("Course is full");
            }

            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setInt(1, studentId);
                pstmt.setString(2, courseName);
                pstmt.executeUpdate();
                System.out.println("Enrolled successfully");
            }
        } catch (CourseFullException e) {
            System.out.println("Course is full");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Operation: VIEW_ALL
    public static void viewAllStudents(Connection conn) {
        String sql = "SELECT s.student_id, s.name, s.age, e.course_name " +
                     "FROM students s " +
                     "LEFT JOIN enrollments e ON s.student_id = e.student_id " +
                     "LEFT JOIN courses c ON e.course_name = c.course_name " +
                     "ORDER BY s.student_id";

        Map<Integer, Student> studentMap = new LinkedHashMap<>();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String courseName = rs.getString("course_name");

                Student student = studentMap.get(id);
                if (student == null) {
                    student = new Student(name, age, id);
                    studentMap.put(id, student);
                }
                if (courseName != null) {
                    student.enrollCourse(courseName);
                }
            }

            for (Student s : studentMap.values()) {
                System.out.println(s.getDetails());
            }
        } catch (SQLException | InvalidAgeException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Operation: DELETE studentId
    public static void deleteStudent(Connection conn, int studentId) {
        String deleteEnrollmentsSql = "DELETE FROM enrollments WHERE student_id = ?";
        String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";

        try {
            // Delete associated enrollments first due to foreign key constraint
            try (PreparedStatement pstmt = conn.prepareStatement(deleteEnrollmentsSql)) {
                pstmt.setInt(1, studentId);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(deleteStudentSql)) {
                pstmt.setInt(1, studentId);
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Student deleted successfully");
                } else {
                    System.out.println("Student not found");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) {
            sc.close();
            return;
        }

        int n = Integer.parseInt(sc.nextLine().trim());

        try (Connection conn = getConnection()) {
            for (int i = 0; i < n; i++) {
                if (!sc.hasNextLine()) break;
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                String command = parts[0];

                switch (command) {
                    case "ADD":
                        String name = parts[1];
                        int age = Integer.parseInt(parts[2]);
                        int studentId = Integer.parseInt(parts[3]);
                        addStudent(conn, name, age, studentId);
                        break;

                    case "ENROLL":
                        int enrollId = Integer.parseInt(parts[1]);
                        String courseName = parts[2];
                        enrollStudent(conn, enrollId, courseName);
                        break;

                    case "VIEW_ALL":
                        viewAllStudents(conn);
                        break;

                    case "DELETE":
                        int deleteId = Integer.parseInt(parts[1]);
                        deleteStudent(conn, deleteId);
                        break;

                    default:
                        System.out.println("Invalid command");
                        break;
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}