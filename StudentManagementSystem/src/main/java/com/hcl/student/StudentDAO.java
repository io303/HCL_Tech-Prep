package com.hcl.student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

public class StudentDAO {
    private static final Logger LOGGER = Logger.getLogger(StudentDAO.class.getName());

    public void addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (roll_no, name, marks) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, student.getRollNo());
            statement.setString(2, student.getName());
            statement.setDouble(3, student.getMarks());
            statement.executeUpdate();
            LOGGER.info("Added student with roll number " + student.getRollNo());
        }
    }

    public Student getStudent(int rollNo)
            throws SQLException, StudentNotFoundException {
        String sql = "SELECT roll_no, name, marks FROM students WHERE roll_no = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rollNo);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Student(
                            resultSet.getInt("roll_no"),
                            resultSet.getString("name"),
                            resultSet.getDouble("marks")
                    );
                }
            }
        }

        throw new StudentNotFoundException("No student found with roll number: " + rollNo);
    }

    public void updateStudent(Student student)
            throws SQLException, StudentNotFoundException {
        String sql = "UPDATE students SET name = ?, marks = ? WHERE roll_no = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setDouble(2, student.getMarks());
            statement.setInt(3, student.getRollNo());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new StudentNotFoundException(
                        "No student found with roll number: " + student.getRollNo());
            }

            LOGGER.info("Updated student with roll number " + student.getRollNo());
        }
    }

    public void deleteStudent(int rollNo)
            throws SQLException, StudentNotFoundException {
        String sql = "DELETE FROM students WHERE roll_no = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, rollNo);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new StudentNotFoundException("No student found with roll number: " + rollNo);
            }

            LOGGER.info("Deleted student with roll number " + rollNo);
        }
    }
}
