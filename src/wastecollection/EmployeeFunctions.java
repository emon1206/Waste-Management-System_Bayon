package wastecollection;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class EmployeeFunctions {
    
    static Scanner sc = new Scanner(System.in);
    static config database = new config();

    // 🔹 Get employee ID from database by their name
    private static int getEmployeeIdByName(String name) {
        try {
            String query = "SELECT ID FROM tbl_users WHERE Name = ? AND Role = 'Employee'";
            List<Map<String, Object>> result = database.fetchRecords(query, name);

            if (result != null && !result.isEmpty()) {
                Object idValue = result.get(0).get("ID");
                if (idValue instanceof Number) {
                    return ((Number) idValue).intValue();
                } else {
                    return Integer.parseInt(idValue.toString());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error fetching employee ID: " + e.getMessage());
        }
        return -1;
    }

    // 🔹 View all tasks assigned to this employee
    public static void viewAssignedTasks(String employeeName) {
        System.out.println("\n📋 VIEW ASSIGNED TASKS");

        try {
            // 🔍 Find employee ID using their name
            String empQuery = "SELECT ID FROM tbl_users WHERE Name = ?";
            List<Map<String, Object>> empResult = database.fetchRecords(empQuery, employeeName);

            if (empResult == null || empResult.isEmpty()) {
                System.out.println("⚠️ Employee not found in the system.");
                return;
            }

            int employeeId = Integer.parseInt(empResult.get(0).get("ID").toString());

            // 📦 Fetch assignments for this employee
            String assignQuery = "SELECT a.id, r.LocationName, a.date_assigned, a.status " +
                                 "FROM tbl_assignments a " +
                                 "JOIN tbl_routes r ON a.route_id = r.id " +
                                 "WHERE a.employee_id = ?";

            List<Map<String, Object>> assignments = database.fetchRecords(assignQuery, employeeId);

            if (assignments == null || assignments.isEmpty()) {
                System.out.println("📭 No assigned tasks found.");
                return;
            }

            System.out.println("\n🗂 ASSIGNED TASKS:");
            System.out.println("-----------------------------------------------");
            System.out.printf("%-5s %-20s %-25s %-15s\n", "ID", "Route", "Date Assigned", "Status");
            System.out.println("-----------------------------------------------");

            for (Map<String, Object> task : assignments) {
                System.out.printf("%-5s %-20s %-25s %-15s\n",
                        task.get("id"),
                        task.get("LocationName"),
                        task.get("date_assigned"),
                        task.get("status"));
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching assigned tasks: " + e.getMessage());
        }
    }

    // ✅ MARK ASSIGNMENT AS COMPLETED
    public static void completeAssignment(String employeeName) {
    System.out.println("\n✅ MARK ASSIGNMENT AS COMPLETED");

    try {
        // ✅ Find employee ID
        String empQuery = "SELECT ID FROM tbl_users WHERE Name = ?";
        List<Map<String, Object>> empResult = database.fetchRecords(empQuery, employeeName);

        if (empResult == null || empResult.isEmpty()) {
            System.out.println("⚠️ Employee not found.");
            return;
        }

        int employeeId = Integer.parseInt(empResult.get(0).get("ID").toString());

        // ✅ Fetch employee’s active assignments
        String query = "SELECT a.id, r.LocationName, a.status " +
                       "FROM tbl_assignments a " +
                       "JOIN tbl_routes r ON a.route_id = r.id " +
                       "WHERE a.employee_id = ? AND a.status IN ('Pending', 'In Progress')";
        
        List<Map<String, Object>> assignments = database.fetchRecords(query, employeeId);

        if (assignments == null || assignments.isEmpty()) {
            System.out.println("⚠️ You have no active assignments.");
            return;
        }

        System.out.println("\nYour Active Assignments:");
        for (Map<String, Object> row : assignments) {
            System.out.println(row.get("id") + ". " + row.get("LocationName") +
                    " [" + row.get("status") + "]");
        }

        System.out.print("\nEnter Assignment ID to mark as Completed: ");
        int id = sc.nextInt();

        // ✅ Update assignment status
        String updateQuery = "UPDATE tbl_assignments SET status = 'Completed' WHERE id = ? AND employee_id = ?";
        database.updateRecord(updateQuery, id, employeeId);

        System.out.println("🎉 Assignment marked as Completed!");

    } catch (Exception e) {
        System.err.println("❌ Error completing assignment: " + e.getMessage());
    }
}



    // 🔹 Update status of a specific task
   public static void updateTaskStatus(String employeeName) {
    int employeeId = getEmployeeIdByName(employeeName);

    if (employeeId == -1) {
        System.out.println("⚠️ Employee not found in database.");
        return;
    }

    // ✅ Display current tasks (assuming this method works)
    viewAssignedTasks(employeeName);

    try {
        System.out.print("\nEnter Task ID to update: ");
        int taskId = sc.nextInt();
        sc.nextLine(); // consume newline

        System.out.println("Select new status:");
        System.out.println("1. In Progress");
        System.out.println("2. Completed");
        System.out.print("Enter choice: ");
        int statusChoice = sc.nextInt();
        sc.nextLine();

        String newStatus = null;
        if (statusChoice == 1) {
            newStatus = "In Progress";
        } else if (statusChoice == 2) {
            newStatus = "Completed";
        }

        if (newStatus == null) {
            System.out.println("❌ Invalid choice.");
            return;
        }

        String sql = "UPDATE tbl_assignments SET status = ? WHERE id = ? AND employee_id = ?";

        // ✅ Use updateRecord instead of execute
        database.updateRecord(sql, newStatus, taskId, employeeId);

        System.out.println("✅ Task status updated successfully!");

    } catch (Exception e) {
        System.err.println("❌ Error updating task status: " + e.getMessage());
    }
   }
}
