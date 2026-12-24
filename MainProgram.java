
package com.codegnan.app.cpms;

import java.sql.*;
import java.util.*;

public class MainProgram {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/campus_placement_db";
        String username = "root";
        String password = "#Rekha101";

        try (Connection connection =
                DriverManager.getConnection(url, username, password)) {

            System.out.println("Database connected successfully!");

            boolean running = true;

            while (running) {

                System.out.println("\n======================================");
                System.out.println(" CAMPUS PLACEMENT MANAGEMENT SYSTEM");
                System.out.println("======================================");
                System.out.println("1. Register Student");
                System.out.println("2. Admin Menu");
                System.out.println("3. Student Menu");
                System.out.println("0. Exit");
                System.out.print("Enter your choice: ");

                int choice;

                try {
                    choice = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Enter a number.");
                    continue;
                }

                switch (choice) {

                    // =====================================
                    // 1. STUDENT REGISTRATION
                    // =====================================

                    case 1: {

                        System.out.println("\n===== STUDENT REGISTRATION =====");

                        System.out.print("Enter student name: ");
                        String studentName = sc.nextLine().trim();

                        System.out.print("Enter department: ");
                        String department = sc.nextLine().trim();

                        if (studentName.isEmpty() || department.isEmpty()) {
                            System.out.println("Name and department cannot be blank.");
                            break;
                        }

                        double[] marks = new double[6];
                        double total = 0;

                        System.out.println("Enter six semester marks:");

                        boolean validMarks = true;

                        for (int i = 0; i < 6; i++) {

                            System.out.print("Semester " + (i + 1) + ": ");

                            try {
                                marks[i] = Double.parseDouble(sc.nextLine().trim());

                                if (marks[i] < 0 || marks[i] > 100) {
                                    System.out.println("Marks must be between 0 and 100.");
                                    validMarks = false;
                                    break;
                                }

                                total += marks[i];

                            } catch (NumberFormatException e) {
                                System.out.println("Invalid mark! Enter a numeric value.");
                                validMarks = false;
                                break;
                            }
                        }

                        if (!validMarks) {
                            System.out.println("Registration cancelled. Please try again.");
                            break;
                        }

                        double average = total / 6;

                        System.out.printf("Average Percentage: %.2f%%\n", average);

                        System.out.print("Enter skills separated by commas: ");
                        String skillInput = sc.nextLine();

                        HashSet<String> skills = new HashSet<>();

                        for (String skill : skillInput.split(",")) {

                            String formattedSkill =
                                    skill.trim().toUpperCase(Locale.ROOT);

                            if (!formattedSkill.isEmpty()) {
                                skills.add(formattedSkill);
                            }
                        }

                        connection.setAutoCommit(false);

                        try {

                            int studentId;

                            String studentSql =
                                    "INSERT INTO students(student_name, department) VALUES (?, ?)";

                            try (PreparedStatement ps = connection.prepareStatement(
                                    studentSql, Statement.RETURN_GENERATED_KEYS)) {

                                ps.setString(1, studentName);
                                ps.setString(2, department);

                                ps.executeUpdate();

                                try (ResultSet keys = ps.getGeneratedKeys()) {

                                    if (!keys.next()) {
                                        throw new SQLException("Student ID was not generated.");
                                    }

                                    studentId = keys.getInt(1);
                                }
                            }

                            // Insert semester marks using batch processing

                            String marksSql =
                                    "INSERT INTO student_semester_marks(student_id, semester_no, percentage) VALUES (?, ?, ?)";

                            try (PreparedStatement ps =
                                    connection.prepareStatement(marksSql)) {

                                for (int i = 0; i < 6; i++) {

                                    ps.setInt(1, studentId);
                                    ps.setInt(2, i + 1);
                                    ps.setDouble(3, marks[i]);

                                    ps.addBatch();
                                }

                                ps.executeBatch();
                            }

                            // Insert unique skills using batch processing

                            String skillsSql =
                                    "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

                            try (PreparedStatement ps =
                                    connection.prepareStatement(skillsSql)) {

                                for (String skill : skills) {

                                    ps.setInt(1, studentId);
                                    ps.setString(2, skill);

                                    ps.addBatch();
                                }

                                if (!skills.isEmpty()) {
                                    ps.executeBatch();
                                }
                            }

                            connection.commit();

                            System.out.println("\nStudent registered successfully!");
                            System.out.println("Generated Student ID: " + studentId);
                            System.out.printf("Average: %.2f%%\n", average);
                            System.out.println("Skills: " + skills);

                        } catch (SQLException e) {

                            connection.rollback();

                            System.out.println("Registration failed!");
                            System.out.println(e.getMessage());

                        } finally {

                            connection.setAutoCommit(true);
                        }

                        break;
                    }

                    // =====================================
                    // 2. ADMIN MENU
                    // =====================================

                    case 2: {

                        boolean adminRunning = true;

                        while (adminRunning) {

                            System.out.println("\n========== ADMIN MENU ==========");
                            System.out.println("1. View All Students");
                            System.out.println("2. Add a Job");
                            System.out.println("3. View All Jobs");
                            System.out.println("4. View All Applications");
                            System.out.println("5. Update Application Status");
                            System.out.println("6. View Reports");
                            System.out.println("0. Back to Main Menu");
                            System.out.print("Enter your choice: ");

                            int adminChoice;

                            try {
                                adminChoice = Integer.parseInt(sc.nextLine().trim());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input!");
                                continue;
                            }

                            switch (adminChoice) {

                                // ---------------------------------
                                // VIEW ALL STUDENTS
                                // ---------------------------------

                                case 1: {

                                    String sql =
                                            "SELECT student_id, student_name, department FROM students ORDER BY student_id";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            int studentId = rs.getInt("student_id");

                                            System.out.println("\n--------------------------------");
                                            System.out.println("Student ID: " + studentId);
                                            System.out.println("Name: " + rs.getString("student_name"));
                                            System.out.println("Department: " + rs.getString("department"));

                                            // Display semester marks

                                            String marksSql =
                                                    "SELECT semester_no, percentage FROM student_semester_marks WHERE student_id = ? ORDER BY semester_no";

                                            try (PreparedStatement marksPs =
                                                    connection.prepareStatement(marksSql)) {

                                                marksPs.setInt(1, studentId);

                                                try (ResultSet marksRs = marksPs.executeQuery()) {

                                                    System.out.println("Semester Marks:");

                                                    while (marksRs.next()) {

                                                        System.out.println(
                                                                "Semester " +
                                                                marksRs.getInt("semester_no") +
                                                                ": " +
                                                                marksRs.getDouble("percentage"));
                                                    }
                                                }
                                            }

                                            // Display skills

                                            String skillsSql =
                                                    "SELECT skill_name FROM student_skills WHERE student_id = ?";

                                            try (PreparedStatement skillsPs =
                                                    connection.prepareStatement(skillsSql)) {

                                                skillsPs.setInt(1, studentId);

                                                try (ResultSet skillsRs = skillsPs.executeQuery()) {

                                                    System.out.print("Skills: ");

                                                    boolean hasSkills = false;

                                                    while (skillsRs.next()) {

                                                        hasSkills = true;
                                                        System.out.print(
                                                                skillsRs.getString("skill_name") + " ");
                                                    }

                                                    if (!hasSkills) {
                                                        System.out.print("No skills added");
                                                    }

                                                    System.out.println();
                                                }
                                            }
                                        }

                                        if (!found) {
                                            System.out.println("No records found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // ADD A JOB
                                // ---------------------------------

                                case 2: {

                                    System.out.println("\n===== ADD JOB =====");

                                    System.out.print("Enter company name: ");
                                    String companyName = sc.nextLine().trim();

                                    System.out.print("Enter job title: ");
                                    String jobTitle = sc.nextLine().trim();

                                    if (companyName.isEmpty() || jobTitle.isEmpty()) {
                                        System.out.println("Company name and job title cannot be blank.");
                                        break;
                                    }

                                    double minimumPercentage;

                                    try {

                                        System.out.print("Enter minimum percentage: ");
                                        minimumPercentage =
                                                Double.parseDouble(sc.nextLine().trim());

                                        if (minimumPercentage < 0 ||
                                                minimumPercentage > 100) {

                                            System.out.println(
                                                    "Percentage must be between 0 and 100.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {

                                        System.out.println("Invalid percentage.");
                                        break;
                                    }

                                    String sql =
                                            "INSERT INTO jobs(company_name, job_title, min_percentage) VALUES (?, ?, ?)";

                                    try (PreparedStatement ps = connection.prepareStatement(
                                            sql, Statement.RETURN_GENERATED_KEYS)) {

                                        ps.setString(1, companyName);
                                        ps.setString(2, jobTitle);
                                        ps.setDouble(3, minimumPercentage);

                                        ps.executeUpdate();

                                        try (ResultSet keys = ps.getGeneratedKeys()) {

                                            if (keys.next()) {

                                                System.out.println("Job added successfully!");
                                                System.out.println(
                                                        "Generated Job ID: " + keys.getInt(1));
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println("Unable to add job: " + e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // VIEW ALL JOBS
                                // ---------------------------------

                                case 3: {

                                    String sql =
                                            "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nJob ID: " +
                                                    rs.getInt("job_id"));

                                            System.out.println("Company: " +
                                                    rs.getString("company_name"));

                                            System.out.println("Title: " +
                                                    rs.getString("job_title"));

                                            System.out.println("Minimum Percentage: " +
                                                    rs.getDouble("min_percentage"));
                                        }

                                        if (!found) {
                                            System.out.println("No records found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // VIEW ALL APPLICATIONS
                                // ---------------------------------

                                case 4: {

                                    String sql =
                                            "SELECT a.application_id, a.student_id, s.student_name, a.job_id, j.company_name, j.job_title, a.application_status " +
                                            "FROM job_applications a " +
                                            "JOIN students s ON a.student_id = s.student_id " +
                                            "JOIN jobs j ON a.job_id = j.job_id " +
                                            "ORDER BY a.application_id";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nApplication ID: " +
                                                    rs.getInt("application_id"));

                                            System.out.println("Student ID: " +
                                                    rs.getInt("student_id"));

                                            System.out.println("Student Name: " +
                                                    rs.getString("student_name"));

                                            System.out.println("Job ID: " +
                                                    rs.getInt("job_id"));

                                            System.out.println("Company: " +
                                                    rs.getString("company_name"));

                                            System.out.println("Job Title: " +
                                                    rs.getString("job_title"));

                                            System.out.println("Status: " +
                                                    rs.getString("application_status"));
                                        }

                                        if (!found) {
                                            System.out.println("No applications found.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // UPDATE APPLICATION STATUS
                                // ---------------------------------

                                case 5: {

                                    System.out.println("\n===== UPDATE APPLICATION STATUS =====");

                                    int applicationId;

                                    try {

                                        System.out.print("Enter application ID: ");
                                        applicationId =
                                                Integer.parseInt(sc.nextLine().trim());

                                    } catch (NumberFormatException e) {

                                        System.out.println("Invalid application ID.");
                                        break;
                                    }

                                    System.out.println("1. SELECTED");
                                    System.out.println("2. REJECTED");
                                    System.out.print("Choose new status: ");

                                    int statusChoice;

                                    try {
                                        statusChoice =
                                                Integer.parseInt(sc.nextLine().trim());
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid choice.");
                                        break;
                                    }

                                    String newStatus;

                                    if (statusChoice == 1) {
                                        newStatus = "SELECTED";
                                    } else if (statusChoice == 2) {
                                        newStatus = "REJECTED";
                                    } else {
                                        System.out.println("Invalid status choice.");
                                        break;
                                    }

                                    String sql =
                                            "UPDATE job_applications SET application_status = ? " +
                                            "WHERE application_id = ? AND application_status = 'PENDING'";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql)) {

                                        ps.setString(1, newStatus);
                                        ps.setInt(2, applicationId);

                                        int rows = ps.executeUpdate();

                                        if (rows == 1) {
                                            System.out.println("Application status updated successfully!");
                                        } else {
                                            System.out.println(
                                                    "Application not found or already decided.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // VIEW REPORTS
                                // ---------------------------------

                                case 6: {

                                    String sql =
                                            "SELECT " +
                                            "(SELECT COUNT(*) FROM students) AS total_students, " +
                                            "(SELECT COUNT(*) FROM jobs) AS total_jobs, " +
                                            "(SELECT COUNT(*) FROM job_applications) AS total_applications";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        if (rs.next()) {

                                            System.out.println("\n===== PLACEMENT REPORT =====");

                                            System.out.println("Total Students: " +
                                                    rs.getInt("total_students"));

                                            System.out.println("Total Jobs: " +
                                                    rs.getInt("total_jobs"));

                                            System.out.println("Total Applications: " +
                                                    rs.getInt("total_applications"));
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    int pending = 0;
                                    int selected = 0;
                                    int rejected = 0;

                                    String statusSql =
                                            "SELECT application_status, COUNT(*) AS application_count " +
                                            "FROM job_applications GROUP BY application_status";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(statusSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        while (rs.next()) {

                                            String status =
                                                    rs.getString("application_status");

                                            int count =
                                                    rs.getInt("application_count");

                                            if (status.equals("PENDING")) {
                                                pending = count;
                                            } else if (status.equals("SELECTED")) {
                                                selected = count;
                                            } else if (status.equals("REJECTED")) {
                                                rejected = count;
                                            }
                                        }

                                        System.out.println("\nApplication Status Report:");
                                        System.out.println("PENDING: " + pending);
                                        System.out.println("SELECTED: " + selected);
                                        System.out.println("REJECTED: " + rejected);

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                case 0:
                                    adminRunning = false;
                                    break;

                                default:
                                    System.out.println("Invalid admin choice!");
                            }
                        }

                        break;
                    }

                    // =====================================
                    // 3. STUDENT MENU
                    // =====================================

                    case 3: {

                        int studentId;

                        try {

                            System.out.print("Enter your student ID: ");
                            studentId = Integer.parseInt(sc.nextLine().trim());

                        } catch (NumberFormatException e) {

                            System.out.println("Invalid student ID.");
                            break;
                        }

                        // Verify student exists

                        String checkSql =
                                "SELECT student_id FROM students WHERE student_id = ?";

                        boolean studentExists = false;

                        try (PreparedStatement ps =
                                connection.prepareStatement(checkSql)) {

                            ps.setInt(1, studentId);

                            try (ResultSet rs = ps.executeQuery()) {
                                studentExists = rs.next();
                            }

                        } catch (SQLException e) {
                            System.out.println(e.getMessage());
                            break;
                        }

                        if (!studentExists) {
                            System.out.println("Student not found!");
                            break;
                        }

                        boolean studentRunning = true;

                        while (studentRunning) {

                            System.out.println("\n========== STUDENT MENU ==========");
                            System.out.println("1. View My Profile");
                            System.out.println("2. View Jobs");
                            System.out.println("3. Apply for a Job");
                            System.out.println("4. View My Applications");
                            System.out.println("0. Back to Main Menu");
                            System.out.print("Enter your choice: ");

                            int studentChoice;

                            try {
                                studentChoice =
                                        Integer.parseInt(sc.nextLine().trim());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid input!");
                                continue;
                            }

                            switch (studentChoice) {

                                // ---------------------------------
                                // VIEW MY PROFILE
                                // ---------------------------------

                                case 1: {

                                    String sql =
                                            "SELECT student_name, department FROM students WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (rs.next()) {

                                                System.out.println("\n===== MY PROFILE =====");

                                                System.out.println("Student ID: " + studentId);
                                                System.out.println("Name: " +
                                                        rs.getString("student_name"));

                                                System.out.println("Department: " +
                                                        rs.getString("department"));
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    // Display semester marks

                                    String marksSql =
                                            "SELECT semester_no, percentage FROM student_semester_marks WHERE student_id = ? ORDER BY semester_no";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(marksSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\nSemester Marks:");

                                            double total = 0;
                                            int count = 0;

                                            while (rs.next()) {

                                                double mark =
                                                        rs.getDouble("percentage");

                                                total += mark;
                                                count++;

                                                System.out.println(
                                                        "Semester " +
                                                        rs.getInt("semester_no") +
                                                        ": " + mark);
                                            }

                                            if (count > 0) {
                                                System.out.printf(
                                                        "Average: %.2f%%\n",
                                                        total / count);
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    // Display skills

                                    String skillsSql =
                                            "SELECT skill_name FROM student_skills WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(skillsSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.print("Skills: ");

                                            boolean found = false;

                                            while (rs.next()) {

                                                found = true;

                                                System.out.print(
                                                        rs.getString("skill_name") + " ");
                                            }

                                            if (!found) {
                                                System.out.print("No skills found.");
                                            }

                                            System.out.println();
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // VIEW JOBS
                                // ---------------------------------

                                case 2: {

                                    String sql =
                                            "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        boolean found = false;

                                        System.out.println("\n===== AVAILABLE JOBS =====");

                                        while (rs.next()) {

                                            found = true;

                                            System.out.println("\nJob ID: " +
                                                    rs.getInt("job_id"));

                                            System.out.println("Company: " +
                                                    rs.getString("company_name"));

                                            System.out.println("Title: " +
                                                    rs.getString("job_title"));

                                            System.out.println("Minimum Percentage: " +
                                                    rs.getDouble("min_percentage"));
                                        }

                                        if (!found) {
                                            System.out.println("No jobs available.");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // APPLY FOR A JOB
                                // ---------------------------------

                                case 3: {

                                    System.out.println("\n===== APPLY FOR A JOB =====");

                                    int jobId;

                                    try {

                                        System.out.print("Enter job ID: ");
                                        jobId = Integer.parseInt(sc.nextLine().trim());

                                    } catch (NumberFormatException e) {

                                        System.out.println("Invalid job ID.");
                                        break;
                                    }

                                    // Calculate student's average

                                    double studentAverage;

                                    String averageSql =
                                            "SELECT AVG(percentage) AS average_percentage " +
                                            "FROM student_semester_marks WHERE student_id = ?";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(averageSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            rs.next();

                                            studentAverage =
                                                    rs.getDouble("average_percentage");

                                            if (rs.wasNull()) {
                                                System.out.println("Semester marks not found.");
                                                break;
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    // Check whether job exists

                                    double minimumPercentage;

                                    String jobSql =
                                            "SELECT min_percentage FROM jobs WHERE job_id = ?";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(jobSql)) {

                                        ps.setInt(1, jobId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (!rs.next()) {
                                                System.out.println("Job not found!");
                                                break;
                                            }

                                            minimumPercentage =
                                                    rs.getDouble("min_percentage");
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    System.out.printf(
                                            "Your average: %.2f%%\n", studentAverage);

                                    System.out.printf(
                                            "Required percentage: %.2f%%\n",
                                            minimumPercentage);

                                    // Check eligibility

                                    if (studentAverage < minimumPercentage) {

                                        System.out.println(
                                                "Sorry! You are not eligible for this job.");

                                        break;
                                    }

                                    // Check duplicate application

                                    String duplicateSql =
                                            "SELECT application_id FROM job_applications " +
                                            "WHERE student_id = ? AND job_id = ?";

                                    boolean alreadyApplied = false;

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(duplicateSql)) {

                                        ps.setInt(1, studentId);
                                        ps.setInt(2, jobId);

                                        try (ResultSet rs = ps.executeQuery()) {
                                            alreadyApplied = rs.next();
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                        break;
                                    }

                                    if (alreadyApplied) {
                                        System.out.println(
                                                "You have already applied for this job!");
                                        break;
                                    }

                                    // Insert application

                                    String insertSql =
                                            "INSERT INTO job_applications(student_id, job_id, application_status) " +
                                            "VALUES (?, ?, 'PENDING')";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(insertSql)) {

                                        ps.setInt(1, studentId);
                                        ps.setInt(2, jobId);

                                        int rows = ps.executeUpdate();

                                        if (rows == 1) {
                                            System.out.println(
                                                    "Application submitted successfully!");
                                            System.out.println("Status: PENDING");
                                        }

                                    } catch (SQLIntegrityConstraintViolationException e) {

                                        System.out.println(
                                                "Duplicate application is not allowed.");

                                    } catch (SQLException e) {

                                        System.out.println(
                                                "Application failed: " + e.getMessage());
                                    }

                                    break;
                                }

                                // ---------------------------------
                                // VIEW MY APPLICATIONS
                                // ---------------------------------

                                case 4: {

                                    String sql =
                                            "SELECT a.application_id, j.company_name, j.job_title, a.application_status " +
                                            "FROM job_applications a " +
                                            "JOIN jobs j ON a.job_id = j.job_id " +
                                            "WHERE a.student_id = ? " +
                                            "ORDER BY a.application_id";

                                    try (PreparedStatement ps =
                                            connection.prepareStatement(sql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            boolean found = false;

                                            while (rs.next()) {

                                                found = true;

                                                System.out.println(
                                                        "\nApplication ID: " +
                                                        rs.getInt("application_id"));

                                                System.out.println("Company: " +
                                                        rs.getString("company_name"));

                                                System.out.println("Job Title: " +
                                                        rs.getString("job_title"));

                                                System.out.println("Status: " +
                                                        rs.getString("application_status"));
                                            }

                                            if (!found) {
                                                System.out.println(
                                                        "No applications found.");
                                            }
                                        }

                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }

                                    break;
                                }

                                case 0:
                                    studentRunning = false;
                                    break;

                                default:
                                    System.out.println("Invalid student choice!");
                            }
                        }

                        break;
                    }

                    // =====================================
                    // EXIT
                    // =====================================

                    case 0:

                        running = false;
                        System.out.println("Thank you for using CPMS!");
                        break;

                    default:

                        System.out.println("Invalid choice! Try again.");
                }
            }

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());

        } finally {

            sc.close();
        }
    }
}
