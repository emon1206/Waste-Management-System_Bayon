package wastecollection;

import config.config;
import java.util.Scanner;

public class WasteCollectionMain {
    private static char cont;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        config.connectDB(); // Initialize DB connection test
        showMenu(); // Run the main menu
    }

    // ============================================================
    // 🏠 MAIN MENU
    // ============================================================
    public static void showMenu() {
        do {
            System.out.println("\n========== WASTE COLLECTION MANAGEMENT SYSTEM ==========");
            System.out.println("1. LOGIN");
            System.out.println("2. REGISTER ACCOUNT");
            System.out.println("3. EXIT");
            System.out.print("Enter Choice: ");

            int choice = 0;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    String role = UserFunctions.login(); // returns role after successful login
                    openUserDashboard(role);
                    break;

                case 2:
                    UserFunctions.register();
                    break;

                case 3:
                    System.out.println("👋 Exiting Waste Collection System...");
                    return;

                default:
                    System.out.println("❌ Invalid choice. Please try again.");
                    break;
            }

            System.out.print("\nDo you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);
            sc.nextLine(); // consume newline

        } while (cont == 'Y' || cont == 'y');

        System.out.println("\n✅ Thank you for using the Waste Collection System!");
    }

    // ============================================================
    // 🎯 DASHBOARD REDIRECTOR (based on user role)
    // ============================================================
    private static void openUserDashboard(String role) {
        if (role == null) {
            System.out.println("⚠️ Login failed. Returning to main menu...");
            return;
        }

        switch (role.toLowerCase()) {
            case "admin":
                System.out.println("🧑‍💼 Opening Admin Dashboard...");
                AdminDashboard.openAdminDashboard("Admin");
                break;

            case "manager":
                System.out.println("👷 Opening Manager Dashboard...");
                ManagerDashboard.openManagerDashboard("Manager");
                break;

            case "employee":
                System.out.println("🚛 Opening Employee Dashboard...");
                EmployeeDashboard.openEmployeeDashboard("Employee");
                break;

            default:
                System.out.println("⚠️ Unknown role: " + role);
                break;
        }
    }
}