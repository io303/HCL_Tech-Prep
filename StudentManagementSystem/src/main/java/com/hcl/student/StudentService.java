package com.hcl.student;

import java.sql.SQLException;

public class StudentService {
    private final StudentDAO studentDAO = new StudentDAO();

    public void addStudent(Student student) throws SQLException {
        validateStudent(student);
        studentDAO.addStudent(student);
    }

    public Student viewStudent(int rollNo)
            throws SQLException, StudentNotFoundException {
        return studentDAO.getStudent(rollNo);
    }

    public void updateStudent(Student student)
            throws SQLException, StudentNotFoundException {
        validateStudent(student);
        studentDAO.updateStudent(student);
    }

    public void deleteStudent(int rollNo)
            throws SQLException, StudentNotFoundException {
        studentDAO.deleteStudent(rollNo);
    }

    private void validateStudent(Student student) {
        if (student.getRollNo() <= 0) {
            throw new IllegalArgumentException("Roll number must be a positive integer.");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (student.getMarks() < 0 || student.getMarks() > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
    }
}
