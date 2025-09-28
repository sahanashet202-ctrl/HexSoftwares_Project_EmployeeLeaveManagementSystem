import java.sql.*;
import java.util.Scanner;

public class EmployeeManagement {
   private static final String URL = "jdbc:mysql://localhost:3306/employee_db";
    private static final String USER = "root";  // change as per your MySQL setup
    private static final String PASSWORD = "ise@567"; // change to your password
    private static Connection conn;
    private static Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println(" Connected to Database!");
            int choice;
            do {
                System.out.println("\n==== Employee Leave Management ====");
                System.out.println("1. Add Employee");
                System.out.println("2. View Employees");
                System.out.println("3. Request Leave");
                System.out.println("4. View Leave Requests");
                System.out.println("5. Approve/Reject Leave");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1: addEmployee(); break;
                    case 2: viewEmployees(); break;
                    case 3: requestLeave(); break;
                    case 4: viewLeaveRequests(); break;
                    case 5: manageLeave(); break;
                    case 0: System.out.println("Exiting..."); break;
                    default: System.out.println("Invalid choice!");
                }
            } while (choice != 0);
        conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add employee
    private static void addEmployee() throws SQLException {
        System.out.print("Enter employee name: ");
        String name = sc.nextLine();
        PreparedStatement ps = conn.prepareStatement("INSERT INTO employees(name) VALUES (?)");
        ps.setString(1, name);
        ps.executeUpdate();
        System.out.println("✅ Employee added successfully!");
    }

    // View employees
    private static void viewEmployees() throws SQLException {
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM employees");
        System.out.println("\nID | Name | Leave Balance");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("name") + " | " + rs.getInt("leave_balance"));
      }
    }

    // Request leave
    private static void requestLeave() throws SQLException {
        System.out.print("Enter employee ID: ");
        int empId = sc.nextInt();
        System.out.print("Enter leave days: ");
        int days = sc.nextInt();

        PreparedStatement ps = conn.prepareStatement("INSERT INTO leave_requests(employee_id, leave_days) VALUES (?, ?)");
        ps.setInt(1, empId);
        ps.setInt(2, days);
        ps.executeUpdate();
        System.out.println("Leave request submitted!");
    }

    // View leave requests
    private static void viewLeaveRequests() throws SQLException {
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT lr.id, e.name, lr.leave_days, lr.status FROM leave_requests lr JOIN employees e ON lr.employee_id = e.id");
        System.out.println("\nRequest ID | Employee | Days | Status");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("name") + " | " + rs.getInt("leave_days") + " | " + rs.getString("status"));
        }
        }

    // Approve/Reject leave
    private static void manageLeave() throws SQLException {
        System.out.print("Enter Request ID: ");
        int reqId = sc.nextInt();
        System.out.print("Approve (A) / Reject (R): ");
        char decision = sc.next().toUpperCase().charAt(0);

        if (decision == 'A') {
            PreparedStatement ps1 = conn.prepareStatement("SELECT employee_id, leave_days FROM leave_requests WHERE id=?");
            ps1.setInt(1, reqId);
            ResultSet rs = ps1.executeQuery();
            if (rs.next()) {
                int empId = rs.getInt("employee_id");
                int days = rs.getInt("leave_days");

                PreparedStatement ps2 = conn.prepareStatement("UPDATE employees SET leave_balance = leave_balance - ? WHERE id=?");
                ps2.setInt(1, days);
                ps2.setInt(2, empId);
                ps2.executeUpdate();
            }
             PreparedStatement ps3 = conn.prepareStatement("UPDATE leave_requests SET status='APPROVED' WHERE id=?");
            ps3.setInt(1, reqId);
            ps3.executeUpdate();
            System.out.println("✅ Leave Approved!");
        } else {
            PreparedStatement ps4 = conn.prepareStatement("UPDATE leave_requests SET status='REJECTED' WHERE id=?");
            ps4.setInt(1, reqId);
            ps4.executeUpdate();
            System.out.println(" Leave Rejected!");
        }
    }

 
}
