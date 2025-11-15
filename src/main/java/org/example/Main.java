import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.time.LocalDate;

import java.util.Scanner;


public class Main {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/hospital_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Gokul@352005"; // <-- CHANGE THIS

    private static Connection connection;
    private static final Scanner scanner = new Scanner(System.in);


    public static void main(String[] args) {
        try {
            // Establish database connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection established.");

            // Login
            if (handleLogin()) {
                // If login is successful, show the main menu
                showMainMenu();
            } else {
                System.out.println("Login failed. Exiting application.");
            }

        } catch (SQLException e) {
            System.err.println("Database Connection Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close scanner and connection when application exits
            scanner.close();
            if (connection != null) {
                try {
                    connection.close();
                    System.out.println("\nDatabase connection closed. Goodbye!");
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     *  STEP 1: LOGIN
     * Handles the admin login process.
     */
    private static boolean handleLogin() {
        System.out.println("--- Admin Login ---");
        System.out.print("log in using the admin account.\n");

        System.out.print("Enter Username: ");
        String username = scanner.nextLine();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        // SQL query to check credentials
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\nLogin successful. Welcome Admin!\n");
                return true;
            } else {
                System.out.println("\nInvalid username or password.");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Main Menu Loop
     * Displays all modules after successful login.
     */
    private static void showMainMenu() {
        boolean exit = false;
        while (!exit) {
            System.out.println("--- Hospital Management System Main Menu ---");
            System.out.println("1. Patients Module");
            System.out.println("2. Doctors Module");
            System.out.println("3. Appointments Module");
            System.out.println("4. Consultation Module");
            System.out.println("5. Pharmacy Module");
            System.out.println("6. Billing Module");
            System.out.println("7. Reports Module");
            System.out.println("8. Exit");
            System.out.print("Choose option: ");

            int choice = getIntInput();

            switch (choice) {
                case 1:
                    handlePatientModule();
                    break;
                case 2:
                    handleDoctorModule();
                    break;
                case 3:
                    handleAppointmentModule();
                    break;
                case 4:
                    handleConsultationModule();
                    break;
                case 5:
                    handlePharmacyModule();
                    break;
                case 6:
                    handleBillingModule();
                    break;
                case 7:
                    handleReportsModule();
                    break;
                case 8:
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            System.out.println(); // Add spacing
        }
    }

    /**
     * STEP 2: DOCTOR MODULE
     */
    private static void handleDoctorModule() {
        System.out.println("\n--- Doctors Module ---");
        System.out.println("1. Add Doctor");
        System.out.println("2. View All Doctors");
        System.out.print("Choose option: ");
        int choice = getIntInput();

        if (choice == 1) {
            addDoctor();
        } else if (choice == 2) {
            viewDoctors();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void addDoctor() {
        System.out.println("add doctors to the system.");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine();
        System.out.print("Enter Experience (years): ");
        int experience = getIntInput();

        String sql = "INSERT INTO doctors (name, specialization, experience) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, specialization);
            ps.setInt(3, experience);

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        // Format ID as D001
                        System.out.println("Doctor added successfully! Doctor ID: D" + String.format("%03d", id));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding doctor: " + e.getMessage());
        }
    }

    private static void viewDoctors() {
        System.out.println("\n--- List of All Doctors ---");
        String sql = "SELECT * FROM doctors";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-10s | %-25s | %-20s | %s\n", "Doctor ID", "Name", "Specialization", "Experience");
            System.out.println("--------------------------------------------------------------------------");
            while (rs.next()) {
                String doctorId = "D" + String.format("%03d", rs.getInt("doctor_id"));
                String name = rs.getString("name");
                String specialization = rs.getString("specialization");
                int exp = rs.getInt("experience");
                System.out.printf("%-10s | %-25s | %-20s | %d years\n", doctorId, name, specialization, exp);
            }
        } catch (SQLException e) {
            System.err.println("Error viewing doctors: " + e.getMessage());
        }
    }


    /**
     * STEP 3: PATIENT MODULE
     */
    private static void handlePatientModule() {
        System.out.println("\n--- Patients Module ---");
        System.out.println("1. Add Patient");
        System.out.println("2. View Patient Details");
        System.out.print("Choose option: ");
        int choice = getIntInput();

        if (choice == 1) {
            addPatient();
        } else if (choice == 2) {
            viewPatient();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void addPatient() {
        System.out.println("register a new patient.");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Age: ");
        int age = getIntInput();
        System.out.print("Enter Gender: ");
        String gender = scanner.nextLine();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter Address: ");
        String address = scanner.nextLine();

        String sql = "INSERT INTO patients (name, age, gender, phone, address) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        // Format ID as P001
                        System.out.println("Patient added successfully! Patient ID: P" + String.format("%03d", id));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding patient: " + e.getMessage());
        }
    }

    private static void viewPatient() {
        System.out.print("Enter Patient ID (e.g., P001): ");
        String patientIdStr = scanner.nextLine();
        int patientId = parseId(patientIdStr);

        String sql = "SELECT * FROM patients WHERE patient_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n--- Patient Details ---");
                System.out.println("Patient ID: P" + String.format("%03d", rs.getInt("patient_id")));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Gender: " + rs.getString("gender"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Address: " + rs.getString("address"));
            } else {
                System.out.println("No patient found with ID: " + patientIdStr);
            }
        } catch (SQLException e) {
            System.err.println("Error viewing patient: " + e.getMessage());
        }
    }


    /**
     *  STEP 4: BOOK APPOINTMENT
     */
    private static void handleAppointmentModule() {
        System.out.println("\n--- Appointments Module ---");
        System.out.println("1. Book Appointment");
        System.out.println("2. View Appointments by Doctor");
        System.out.print("Choose option: ");
        int choice = getIntInput();

        if (choice == 1) {
            bookAppointment();
        } else {
            System.out.println("Invalid choice or feature not shown.");
        }
    }

    private static void bookAppointment() {
        System.out.println("book an appointment for the patient with a doctor.");
        System.out.print("Enter Patient ID (e.g., P001): ");
        String patientIdStr = scanner.nextLine();
        System.out.print("Enter Doctor ID (e.g., D001): ");
        String doctorIdStr = scanner.nextLine();
        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();
        System.out.print("Enter Time (HH:MM): ");
        String time = scanner.nextLine();

        int patientId = parseId(patientIdStr);
        int doctorId = parseId(doctorIdStr);

        // Basic validation
        if (patientId == -1 || doctorId == -1) {
            System.out.println("Invalid Patient or Doctor ID format.");
            return;
        }

        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES (?, ?, ?, ?, 'Booked')";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, java.sql.Date.valueOf(date));
            ps.setTime(4, java.sql.Time.valueOf(time + ":00"));

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        System.out.println("Appointment booked successfully! Appointment ID: A" + String.format("%03d", id));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error booking appointment: " + e.getMessage());
            System.err.println("Please check if Patient ID and Doctor ID exist.");
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid date or time format. Use YYYY-MM-DD and HH:MM.");
        }
    }


    /**
     *  STEP 5: DOCTOR CONSULTATION
     */
    private static void handleConsultationModule() {
        System.out.println("\n--- Consultation Module ---");
        System.out.println("1. Add Consultation Details");
        System.out.print("Choose option: ");
        int choice = getIntInput();

        if (choice == 1) {
            addConsultation();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void addConsultation() {
        System.out.println("The patient has met the doctor.");
        System.out.println("The doctor will now add diagnosis and medicines.");

        System.out.print("Enter Appointment ID (e.g., A001): ");
        String appIdStr = scanner.nextLine();
        System.out.print("Enter Diagnosis: ");
        String diagnosis = scanner.nextLine();
        System.out.print("Enter Medicines: ");
        String medicines = scanner.nextLine();

        int appointmentId = parseId(appIdStr);


        Connection conn = null;
        PreparedStatement psInsert = null;
        PreparedStatement psUpdate = null;

        String sqlInsert = "INSERT INTO consultations (appointment_id, diagnosis, medicines_prescribed) VALUES (?, ?, ?)";
        String sqlUpdate = "UPDATE appointments SET status = 'Completed' WHERE appointment_id = ?";

        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            conn.setAutoCommit(false); // Start transaction

            // 1. Insert into consultations
            psInsert = conn.prepareStatement(sqlInsert);
            psInsert.setInt(1, appointmentId);
            psInsert.setString(2, diagnosis);
            psInsert.setString(3, medicines);
            psInsert.executeUpdate();

            // 2. Update appointments table
            psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, appointmentId);
            int affectedRows = psUpdate.executeUpdate();

            if (affectedRows > 0) {
                conn.commit(); // Commit transaction
                System.out.println("Consultation updated successfully!");
            } else {
                conn.rollback(); // Rollback if appointment ID was not found
                System.out.println("Error: No appointment found with ID " + appIdStr + ". Transaction rolled back.");
            }

        } catch (SQLException e) {
            System.err.println("Error updating consultation: " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            // Close all resources
            try { if (psInsert != null) psInsert.close(); } catch (Exception e) {}
            try { if (psUpdate != null) psUpdate.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }


    /**
     *  STEP 6: PHARMACY / MEDICINE ISSUE
     */
    private static void handlePharmacyModule() {
        System.out.println("\n--- Pharmacy Module ---");
        System.out.println("1. Issue Medicine");
        System.out.println("2. View Medicine Stock");
        System.out.print("Choose option: ");
        int choice = getIntInput();

        if (choice == 1) {
            issueMedicine();
        } else if (choice == 2) {
            handleReportsModule(3); // Re-use the stock report
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void issueMedicine() {
        System.out.println("Medicines are issued from the pharmacy.");
        System.out.print("Enter Patient ID (e.g., P001): ");
        String patientIdStr = scanner.nextLine();
        System.out.print("Medicine: ");
        String medicineName = scanner.nextLine();
        System.out.print("Quantity: ");
        int quantity = getIntInput();

        int patientId = parseId(patientIdStr);
        if (patientId == -1) {
            System.out.println("Invalid Patient ID format.");
            return;
        }

        // We must check stock and get price
        String checkSql = "SELECT stock_quantity, price_per_unit FROM pharmacy_stock WHERE medicine_name = ?";
        String updateSql = "UPDATE pharmacy_stock SET stock_quantity = ? WHERE medicine_name = ?";
        String issueSql = "INSERT INTO medicine_issued (patient_id, medicine_name, quantity, total_price, issue_date) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            conn.setAutoCommit(false);

            int currentStock = 0;
            double pricePerUnit = 0;

            // 1. Check stock and get price
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setString(1, medicineName);
                ResultSet rs = psCheck.executeQuery();

                if (rs.next()) {
                    currentStock = rs.getInt("stock_quantity");
                    pricePerUnit = rs.getDouble("price_per_unit");
                } else {
                    System.out.println("Error: Medicine '" + medicineName + "' not found in stock.");
                    conn.rollback();
                    return;
                }
            }

            // 2. Validate stock
            if (currentStock < quantity) {
                System.out.println("Error: Not enough stock. Available: " + currentStock);
                conn.rollback();
                return;
            }

            // 3. Update stock
            int newStock = currentStock - quantity;
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setInt(1, newStock);
                psUpdate.setString(2, medicineName);
                psUpdate.executeUpdate();
            }

            // 4. Record the issued medicine for billing
            double totalPrice = pricePerUnit * quantity;
            try (PreparedStatement psIssue = conn.prepareStatement(issueSql)) {
                psIssue.setInt(1, patientId);
                psIssue.setString(2, medicineName);
                psIssue.setInt(3, quantity);
                psIssue.setDouble(4, totalPrice);
                psIssue.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
                psIssue.executeUpdate();
            }

            conn.commit(); // Commit all changes
            System.out.println("Medicine issued successfully. Stock updated.");

            // *** Check for low stock alert as requested ***
            if (newStock < 3) {
                System.out.println("!!! ALERT: Medicine stock for '" + medicineName + "' is critically low (Remaining: " + newStock + ") !!!");
            } else if (newStock < 10) {
                System.out.println("ALERT: Medicine stock for '" + medicineName + "' is low (Remaining: " + newStock + ")");
            }


        } catch (SQLException e) {
            System.err.println("Error issuing medicine: " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }


    /**
     *  STEP 7: BILLING MODULE
     */
    private static void handleBillingModule() {
        System.out.println("\n--- Billing Module ---");
        System.out.println("1. Generate Bill for Patient");
        System.out.print("Choose option: ");
        int choice = getIntInput();

        if (choice == 1) {
            generateBill();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void generateBill() {
        System.out.println("The system generates the bill automatically.");
        System.out.print("Enter Patient ID (e.g., P001): ");
        String patientIdStr = scanner.nextLine();

        int patientId = parseId(patientIdStr);
        if (patientId == -1) {
            System.out.println("Invalid Patient ID format.");
            return;
        }

        double consultationFee = 500.00;
        double medicineCost = 0.0;

        // Calculate total medicine cost for all medicines issued TODAY
        String medSql = "SELECT SUM(total_price) AS total_med_cost FROM medicine_issued WHERE patient_id = ? AND issue_date = CURDATE()";

        try (PreparedStatement psMed = connection.prepareStatement(medSql)) {
            psMed.setInt(1, patientId);
            ResultSet rs = psMed.executeQuery();
            if (rs.next()) {
                medicineCost = rs.getDouble("total_med_cost");
            }

            // Calculate total
            double totalBillAmount = consultationFee + medicineCost;
            String paymentStatus = "PAID"; // Assume paid upon generation as per example

            // Insert the bill into the bills table
            String billSql = "INSERT INTO bills (patient_id, consultation_fee, medicine_cost, total_amount, payment_status, bill_date) VALUES (?, ?, ?, ?, ?, CURDATE())";
            try (PreparedStatement psBill = connection.prepareStatement(billSql)) {
                psBill.setInt(1, patientId);
                psBill.setDouble(1, consultationFee);
                psBill.setDouble(2, medicineCost);
                psBill.setDouble(3, totalBillAmount);
                psBill.setString(4, paymentStatus);
                psBill.executeUpdate();
            }

            // Display the output as requested
            System.out.println("\n--- Bill Generated ---");
            System.out.println("Consultation Fee: ₹" + String.format("%.2f", consultationFee));
            System.out.println("Medicine Cost: ₹" + String.format("%.2f", medicineCost));
            System.out.println("Total Bill Amount: ₹" + String.format("%.2f", totalBillAmount));
            System.out.println("Payment Status: " + paymentStatus);

        } catch (SQLException e) {
            System.err.println("Error generating bill: " + e.getMessage());
        }
    }


    /**
     *  STEP 8: ADMIN REPORTS
     */
    private static void handleReportsModule() {
        System.out.println("\n--- Reports Module ---");
        System.out.println("The admin reports.");
        System.out.println("1. Daily Appointments");
        System.out.println("2. Doctor-wise Patients");
        System.out.println("3. Medicine Stock Report");
        System.out.println("4. Revenue Report (Today)");
        System.out.print("Choose option: ");

        int choice = getIntInput();
        handleReportsModule(choice); // Call the overloaded helper
    }

    // Overloaded helper to be called from other modules (like Pharmacy)
    private static void handleReportsModule(int choice) {
        switch (choice) {
            case 1:
                reportDailyAppointments();
                break;
            case 2:
                reportDoctorWisePatients();
                break;
            case 3:
                reportMedicineStock();
                break;
            case 4:
                reportRevenueToday();
                break;
            default:
                System.out.println("Invalid report choice.");
        }
    }

    private static void reportDailyAppointments() {
        System.out.println("\n--- Report: Daily Appointments (Today) ---");
        String sql = "SELECT a.appointment_id, p.name AS patient_name, d.name AS doctor_name, a.appointment_time, a.status " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "WHERE a.appointment_date = CURDATE() " +
                "ORDER BY a.appointment_time";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-10s | %-20s | %-20s | %-10s | %-10s\n", "Appt ID", "Patient Name", "Doctor Name", "Time", "Status");
            System.out.println("-----------------------------------------------------------------------------------");
            while (rs.next()) {
                String appId = "A" + String.format("%03d", rs.getInt("appointment_id"));
                System.out.printf("%-10s | %-20s | %-20s | %-10s | %-10s\n",
                        appId,
                        rs.getString("patient_name"),
                        rs.getString("doctor_name"),
                        rs.getTime("appointment_time"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }
    }

    private static void reportDoctorWisePatients() {
        System.out.println("\n--- Report: Doctor-wise Patient Count (All Time) ---");
        String sql = "SELECT d.name, COUNT(DISTINCT a.patient_id) AS patient_count " +
                "FROM doctors d " +
                "LEFT JOIN appointments a ON d.doctor_id = a.doctor_id " +
                "GROUP BY d.doctor_id, d.name " +
                "ORDER BY patient_count DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-25s | %s\n", "Doctor Name", "Total Unique Patients");
            System.out.println("-------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-25s | %d\n",
                        rs.getString("name"),
                        rs.getInt("patient_count")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }
    }

    private static void reportMedicineStock() {
        System.out.println("\n--- Report: Medicine Stock ---");
        String sql = "SELECT medicine_name, stock_quantity, price_per_unit FROM pharmacy_stock ORDER BY stock_quantity ASC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-25s | %-10s | %s\n", "Medicine Name", "Stock", "Price/Unit");
            System.out.println("-------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-25s | %-10d | ₹%.2f\n",
                        rs.getString("medicine_name"),
                        rs.getInt("stock_quantity"),
                        rs.getDouble("price_per_unit")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }
    }

    private static void reportRevenueToday() {
        System.out.println("\n--- Report: Revenue (Today) ---");
        // This query matches the output format from your STEP 8 example
        String sql = "SELECT COUNT(DISTINCT patient_id) AS total_patients, SUM(total_amount) AS total_revenue " +
                "FROM bills WHERE bill_date = CURDATE()";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                int totalPatients = rs.getInt("total_patients");
                double totalRevenue = rs.getDouble("total_revenue");

                System.out.println("Total Patients Today: " + totalPatients);
                System.out.println("Total Revenue Today: ₹" + String.format("%.2f", totalRevenue));
            } else {
                System.out.println("No revenue recorded for today yet.");
            }
        } catch (SQLException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }
    }



    private static int getIntInput() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }


    private static int parseId(String idStr) {
        try {
            // Remove the prefix (e.g., 'P', 'D', 'A') and parse the number
            return Integer.parseInt(idStr.substring(1));
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            System.err.println("Invalid ID format for: " + idStr);
            return -1; // Return an invalid ID
        }
    }
}