package wastecollection;

import java.util.Scanner;

public class ManagerDashboard {
    static Scanner sc = new Scanner(System.in);

    public static void openManagerDashboard(String managerName) {
        int choice;

        do {
            System.out.println("\n========== MANAGER DASHBOARD ==========");
            System.out.println("Welcome, " + managerName);
            System.out.println("--------------------------------------");
            System.out.println("1. Assign Employees to Routes");
            System.out.println("2. Manage Locations");
            System.out.println("3. Manage Collection Schedules");
            System.out.println("4. Monitor Collections");
            System.out.println("5. Generate Reports");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");
            
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    ManagerFunctions.assignEmployeesToRoutes();
                    break;
                case 2:
                    ManagerFunctions.manageLocations();
                    break;
                case 3:
                    ManagerFunctions.manageSchedules();
                    break;
                case 4:
                    ManagerFunctions.monitorCollections();
                    break;
                case 5:
                    ManagerFunctions.generateReports();
                    break;
                case 6:
                    System.out.println("🔒 Logging out...");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Try again.");
            }
        } while (choice != 6);
    }
}
