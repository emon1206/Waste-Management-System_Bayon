package wastecollection;

import java.util.Scanner;

public class EmployeeDashboard {
    static Scanner sc = new Scanner(System.in);

    public static void openEmployeeDashboard(String employeeName) {
        int choice;

        do {
            System.out.println("\n========== EMPLOYEE DASHBOARD ==========");
            System.out.println("Welcome, " + employeeName);
            System.out.println("--------------------------------------");
            System.out.println("1. View Assigned Tasks");
            System.out.println("2. Update Task Status");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    EmployeeFunctions.viewAssignedTasks(employeeName);
                    break;
                case 2:
                    EmployeeFunctions.updateTaskStatus(employeeName);
                    break;
                case 3:
                    System.out.println("🔒 Logging out...");
                    break;
                default:
                    System.out.println("❌ Invalid choice. Try again.");
            }
        } while (choice != 3);
    }
}
