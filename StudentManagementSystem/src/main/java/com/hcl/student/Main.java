package com.hcl.student;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        configureLogging();

        try (Scanner scanner = new Scanner(System.in)) {
            // Verify the database connection before showing the menu.
            try (Connection ignored = DBConnection.getConnection()) {
                LOGGER.info("Database connection established.");
                System.out.println("Database connected successfully.");
            } catch (SQLException exception) {
                LOGGER.log(Level.SEVERE, "Could not connect to the database.", exception);
                System.out.println("Database connection failed. Check MySQL and DBConnection.java settings.");
                return;
            }

            StudentService service = new StudentService();
            boolean running = true;

            while (running) {
                printMenu();
                int choice = readInt(scanner, "Enter your choice: ");

                try {
                    switch (choice) {
                        case 1 -> addStudent(scanner, service);
                        case 2 -> viewStudent(scanner, service);
                        case 3 -> updateStudent(scanner, service);
                        case 4 -> deleteStudent(scanner, service);
                        case 5 -> {
                            running = false;
                            System.out.println("Exiting application. Goodbye!");
                        }
                        default -> System.out.println("Invalid choice. Please select 1 to 5.");
                    }
                } catch (StudentNotFoundException exception) {
                    LOGGER.warning(exception.getMessage());
                    System.out.println(exception.getMessage());
                } catch (SQLException exception) {
                    LOGGER.log(Level.SEVERE, "Database operation failed.", exception);
                    System.out.println("Database error: " + exception.getMessage());
                } catch (IllegalArgumentException exception) {
                    System.out.println("Input error: " + exception.getMessage());
                }

                if (running && !askToContinue(scanner)) {
                    running = false;
                    System.out.println("Thank you for using Student Management System.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Student");
        System.out.println("2. View Student");
        System.out.println("3. Update Student");
        System.out.println("4. Delete Student");
        System.out.println("5. Exit");
    }

    private static void addStudent(Scanner scanner, StudentService service)
            throws SQLException {
        int rollNo = readInt(scanner, "Enter student roll number: ");
        String name = readNonEmptyLine(scanner, "Enter student name: ");
        double marks = readDouble(scanner, "Enter student marks (0-100): ");

        service.addStudent(new Student(rollNo, name, marks));
        System.out.println("Student added successfully.");
    }

    private static void viewStudent(Scanner scanner, StudentService service)
            throws SQLException, StudentNotFoundException {
        int rollNo = readInt(scanner, "Enter student roll number: ");
        System.out.println(service.viewStudent(rollNo));
    }

    private static void updateStudent(Scanner scanner, StudentService service)
            throws SQLException, StudentNotFoundException {
        int rollNo = readInt(scanner, "Enter student roll number to update: ");
        String name = readNonEmptyLine(scanner, "Enter new student name: ");
        double marks = readDouble(scanner, "Enter new marks (0-100): ");

        service.updateStudent(new Student(rollNo, name, marks));
        System.out.println("Student updated successfully.");
    }

    private static void deleteStudent(Scanner scanner, StudentService service)
            throws SQLException, StudentNotFoundException {
        int rollNo = readInt(scanner, "Enter student roll number to delete: ");
        service.deleteStudent(rollNo);
        System.out.println("Student deleted successfully.");
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readNonEmptyLine(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static boolean askToContinue(Scanner scanner) {
        while (true) {
            System.out.print("\nDo you want to continue? (yes/no): ");
            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please enter yes or no.");
        }
    }

    private static void configureLogging() {
        try {
            FileHandler fileHandler = new FileHandler("student-management.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
            LOGGER.setLevel(Level.INFO);
        } catch (Exception exception) {
            System.err.println("Could not configure file logging: " + exception.getMessage());
        }
    }
}
