package wastecollection;

import java.util.Scanner;
import static wastecollection.UserFunctions.database;

public class AdminDashboard {
    
    static Scanner sc = new Scanner(System.in);

    public static void openAdminDashboard(String adminName) {
        int choice;

        do {
            System.out.println("\n========== ADMIN DASHBOARD ==========");
            System.out.println("Welcome, " + adminName);
            System.out.println("-------------------------------------");
            System.out.println("1. Manage Users");
            System.out.println("2. View Waste Reports");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");
            
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    UserFunctions.manageUsers();
                    break;
                case 2:
                    viewReports();
                    break;
                case 3:
                    System.out.println("🔒 Logging out...");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Try again.");
            }
        } while (choice != 3);
    }

    // ============================================
    // 🧍 USER MANAGEMENT ACTIONS (for Admin only)
    // ============================================

    public static void viewUsers() {
        String query = "SELECT ID, Name, Email, Role, Status FROM tbl_users";
        String[] headers = {"ID", "Name", "Email", "Role", "Status"};
        String[] columns = {"ID", "Name", "Email", "Role", "Status"};

        database.viewRecords(query, headers, columns);
    }

    public static void approveUser() {
        viewUsers();
        System.out.print("\nEnter User ID to APPROVE: ");
        int id = sc.nextInt();

        String sql = "UPDATE tbl_users SET Status = 'Approved' WHERE ID = ?";
        database.updateRecord(sql, id);
        System.out.println("✅ User approved successfully!");
    }

    public static void rejectUser() {
        viewUsers();
        System.out.print("\nEnter User ID to REJECT: ");
        int id = sc.nextInt();

        String sql = "UPDATE tbl_users SET Status = 'Rejected' WHERE ID = ?";
        database.updateRecord(sql, id);
        System.out.println("🚫 User rejected successfully!");
    }

    // ============================================
    // 📊 VIEW REPORTS
    // ============================================
   private static void viewReports() {
    System.out.println("📊 Viewing Waste Reports...");

    String query = "SELECT ReportID, RouteID, Location, TotalWaste, CollectionDate, Status FROM tbl_report";
    String[] headers = {"ID", "Route", "Location", "Total Waste (kg)", "CollectionDate", "Status"};
    String[] columns = {"ReportID", "RouteID", "Location", "TotalWaste", "CollectionDate", "Status"};

    database.viewRecords(query, headers, columns);
}
}
