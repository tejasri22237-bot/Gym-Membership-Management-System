import java.sql.*;
import java.util.Scanner;

/**
 * Gym Membership Management and Fitness Activity Analysis System
 * Java console application using JDBC and MySQL.
 *
 * Configure DB_URL, DB_USER and DB_PASSWORD before running.
 */
public class GymManagementApp {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/gym_management";

    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Gym@2026$";

    private static final Scanner sc = new Scanner(System.in);
    private static Connection con;

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to Gym Management Database.");

            int choice;
            do {
                System.out.println("\\n===== GYM MANAGEMENT SYSTEM =====");
                System.out.println("1. Add Member");
                System.out.println("2. View Members");
                System.out.println("3. Add Membership Plan");
                System.out.println("4. View Plans");
                System.out.println("5. Register Membership");
                System.out.println("6. Record Attendance");
                System.out.println("7. Add Trainer");
                System.out.println("8. Assign Trainer");
                System.out.println("9. View Membership Status");
                System.out.println("10. Generate Summary Report");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");
                choice = readInt();

                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> viewMembers();
                    case 3 -> addPlan();
                    case 4 -> viewPlans();
                    case 5 -> registerMembership();
                    case 6 -> recordAttendance();
                    case 7 -> addTrainer();
                    case 8 -> assignTrainer();
                    case 9 -> viewMembershipStatus();
                    case 10 -> generateReport();
                    case 0 -> System.out.println("Thank you.");
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } while (choice != 0);
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC driver not found. Add MySQL Connector/J to the classpath.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException ignored) {}
            sc.close();
        }
    }

    private static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }

    private static void addMember() throws SQLException {
        System.out.print("Member ID: "); int id = readInt();
        System.out.print("Name: "); String name = sc.nextLine();
        System.out.print("Age: "); int age = readInt();
        System.out.print("Contact number: "); String contact = sc.nextLine();
        String sql = "INSERT INTO member(member_id,name,age,contact,registration_date) VALUES(?,?,?,?,CURDATE())";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); ps.setString(2, name); ps.setInt(3, age); ps.setString(4, contact);
            ps.executeUpdate();
            System.out.println("Member registered successfully.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Member ID already exists. Use a unique ID.");
        }
    }

    private static void viewMembers() throws SQLException {
        String sql = "SELECT member_id,name,age,contact,registration_date FROM member ORDER BY member_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\\nID | Name | Age | Contact | Registered");
            while (rs.next()) {
                System.out.printf("%d | %s | %d | %s | %s%n",
                    rs.getInt("member_id"), rs.getString("name"), rs.getInt("age"),
                    rs.getString("contact"), rs.getDate("registration_date"));
            }
        }
    }

    private static void addPlan() throws SQLException {
        System.out.print("Plan ID: "); int id = readInt();
        System.out.print("Plan name: "); String name = sc.nextLine();
        System.out.print("Duration in days: "); int days = readInt();
        System.out.print("Fee: "); double fee = Double.parseDouble(sc.nextLine());
        System.out.print("Facilities: "); String facilities = sc.nextLine();
        String sql = "INSERT INTO plan(plan_id,plan_name,duration_days,fee,facilities) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,id); ps.setString(2,name); ps.setInt(3,days);
            ps.setDouble(4,fee); ps.setString(5,facilities);
            ps.executeUpdate();
            System.out.println("Membership plan added.");
        }
    }

    private static void viewPlans() throws SQLException {
        String sql = "SELECT * FROM plan ORDER BY plan_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\\nID | Plan | Days | Fee | Facilities");
            while (rs.next()) {
                System.out.printf("%d | %s | %d | %.2f | %s%n",
                    rs.getInt("plan_id"), rs.getString("plan_name"),
                    rs.getInt("duration_days"), rs.getDouble("fee"), rs.getString("facilities"));
            }
        }
    }

    private static void registerMembership() throws SQLException {
        System.out.print("Membership ID: "); int mid = readInt();
        System.out.print("Member ID: "); int memberId = readInt();
        System.out.print("Plan ID: "); int planId = readInt();
        String sql = """
            INSERT INTO membership(membership_id,member_id,plan_id,start_date,expiry_date)
            SELECT ?, ?, plan_id, CURDATE(), DATE_ADD(CURDATE(), INTERVAL duration_days DAY)
            FROM plan WHERE plan_id = ?
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,mid); ps.setInt(2,memberId); ps.setInt(3,planId);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Membership registered." : "Plan ID not found.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Check that the member, plan and membership ID are valid and unique.");
        }
    }

    private static void recordAttendance() throws SQLException {
        System.out.print("Attendance ID: "); int aid = readInt();
        System.out.print("Member ID: "); int memberId = readInt();
        String sql = "INSERT INTO attendance(attendance_id,member_id,attendance_date,check_in) VALUES(?,?,CURDATE(),CURTIME())";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,aid); ps.setInt(2,memberId);
            ps.executeUpdate();
            System.out.println("Check-in recorded. Attendance ID: " + aid);
            System.out.print("Record check-out now? (Y/N): ");
            String answer = sc.nextLine();
            if (answer.equalsIgnoreCase("Y")) {
                try (PreparedStatement out = con.prepareStatement(
                        "UPDATE attendance SET check_out=CURTIME() WHERE attendance_id=?")) {
                    out.setInt(1,aid);
                    out.executeUpdate();
                    System.out.println("Check-out recorded.");
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Invalid member ID or duplicate attendance ID.");
        }
    }

    private static void addTrainer() throws SQLException {
        System.out.print("Trainer ID: "); int id = readInt();
        System.out.print("Trainer name: "); String name = sc.nextLine();
        System.out.print("Specialization: "); String spec = sc.nextLine();
        System.out.print("Contact: "); String contact = sc.nextLine();
        String sql = "INSERT INTO trainer(trainer_id,trainer_name,specialization,contact) VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,id); ps.setString(2,name); ps.setString(3,spec); ps.setString(4,contact);
            ps.executeUpdate();
            System.out.println("Trainer added successfully.");
        }
    }

    private static void assignTrainer() throws SQLException {
        System.out.print("Assignment ID: "); int aid = readInt();
        System.out.print("Member ID: "); int memberId = readInt();
        System.out.print("Trainer ID: "); int trainerId = readInt();
        String sql = "INSERT INTO trainer_assignment(assignment_id,member_id,trainer_id,assigned_date) VALUES(?,?,?,CURDATE())";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,aid); ps.setInt(2,memberId); ps.setInt(3,trainerId);
            ps.executeUpdate();
            System.out.println("Trainer assigned successfully.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Check member ID, trainer ID and assignment ID.");
        }
    }

    private static void viewMembershipStatus() throws SQLException {
        String sql = """
            SELECT m.member_id, m.name, ms.start_date, ms.expiry_date,
            CASE
              WHEN ms.expiry_date < CURDATE() THEN 'EXPIRED'
              WHEN ms.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 7 DAY) THEN 'EXPIRING SOON'
              ELSE 'ACTIVE'
            END AS status
            FROM membership ms JOIN member m ON ms.member_id=m.member_id
            ORDER BY ms.expiry_date
            """;
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\\nMember ID | Name | Start | Expiry | Status");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %s%n",
                    rs.getInt("member_id"), rs.getString("name"),
                    rs.getDate("start_date"), rs.getDate("expiry_date"), rs.getString("status"));
            }
        }
    }

    private static void generateReport() throws SQLException {
        String[] queries = {
            "SELECT COUNT(*) AS total FROM member",
            "SELECT COUNT(*) AS total FROM membership WHERE expiry_date >= CURDATE()",
            "SELECT COUNT(*) AS total FROM attendance WHERE attendance_date=CURDATE()",
            "SELECT COUNT(*) AS total FROM trainer"
        };
        String[] labels = {"Total members", "Currently valid memberships", "Today's attendance records", "Total trainers"};
        System.out.println("\\n===== GYM SUMMARY REPORT =====");
        for (int i=0; i<queries.length; i++) {
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(queries[i])) {
                if (rs.next()) System.out.println(labels[i] + ": " + rs.getInt("total"));
            }
        }
        String revenue = "SELECT COALESCE(SUM(p.fee),0) AS revenue FROM membership ms JOIN plan p ON ms.plan_id=p.plan_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(revenue)) {
            if (rs.next()) System.out.printf("Recorded membership revenue: %.2f%n", rs.getDouble("revenue"));    
            }
    }
}
