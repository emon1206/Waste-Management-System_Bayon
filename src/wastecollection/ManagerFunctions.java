package wastecollection;

import config.config;
import java.util.*;

public class ManagerFunctions {
    static Scanner sc = new Scanner(System.in);
    static config database = new config();
   

    // ==========================================
    // 1️⃣ ASSIGN EMPLOYEES TO ROUTES
    // ==========================================
    public static void assignEmployeesToRoutes() {
    System.out.println("\n👷 ASSIGN EMPLOYEES TO ROUTES");

    try {
        // ✅ Fetch available employees (not assigned to any active route)
        String empQuery = "SELECT ID, Name FROM tbl_users " +
                "WHERE Role = 'Employee' " +
                "AND ID NOT IN (" +
                "    SELECT employee_id FROM tbl_assignments " +
                "    WHERE status IN ('Pending', 'In Progress')" +
                ")";
        
        List<Map<String, Object>> employees = database.fetchRecords(empQuery);

        if (employees == null || employees.isEmpty()) {
            System.out.println("⚠️ No available employees found.");
            return;
        }

        System.out.println("\nAvailable Employees:");
        for (Map<String, Object> emp : employees) {
            System.out.println(emp.get("ID") + ". " + emp.get("Name"));
        }

        // ✅ Fetch available routes
        String routeQuery = "SELECT RouteID, LocationName FROM tbl_routes";
        List<Map<String, Object>> routes = database.fetchRecords(routeQuery);

        if (routes == null || routes.isEmpty()) {
            System.out.println("⚠️ No routes found.");
            return;
        }

        System.out.println("\nAvailable Routes:");
        for (Map<String, Object> route : routes) {
            System.out.println(route.get("RouteID") + ". " + route.get("LocationName"));
        }

        // ✅ Ask which employee and route to assign
        System.out.print("\nEnter Employee ID to assign: ");
        int empId = sc.nextInt();
        System.out.print("Enter Route ID: ");
        int routeId = sc.nextInt();

        // ✅ Insert new assignment (Pending status by default)
        String insertQuery = "INSERT INTO tbl_assignments (employee_id, route_id, date_assigned, status) VALUES (?, ?, CURRENT_TIMESTAMP, 'Pending')";
        database.addRecord(insertQuery, empId, routeId);

        System.out.println("✅ Employee successfully assigned to route!");

    } catch (Exception e) {
        System.err.println("❌ Error assigning employee: " + e.getMessage());
    }
}

public static void completeAssignment() {
    System.out.println("\n✅ MARK ASSIGNMENT AS COMPLETED");

    try {
        // ✅ Fetch all active assignments (Pending or In Progress)
        String query = "SELECT a.id, u.Name AS Employee, r.LocationName AS Route, a.status " +
                       "FROM tbl_assignments a " +
                       "JOIN tbl_users u ON a.employee_id = u.ID " +
                       "JOIN tbl_routes r ON a.route_id = r.id " +
                       "WHERE a.status IN ('Pending', 'In Progress')";

        List<Map<String, Object>> assignments = database.fetchRecords(query);

        if (assignments == null || assignments.isEmpty()) {
            System.out.println("⚠️ No active assignments found.");
            return;
        }

        System.out.println("\nActive Assignments:");
        for (Map<String, Object> row : assignments) {
            System.out.println(row.get("id") + ". " + row.get("Employee") +
                    " → " + row.get("Route") + " [" + row.get("status") + "]");
        }

        System.out.print("\nEnter Assignment ID to mark as Completed: ");
        int id = sc.nextInt();

        String updateQuery = "UPDATE tbl_assignments SET status = 'Completed' WHERE id = ?";

        // ✅ Use your config.java method (updateRecord)
        database.updateRecord(updateQuery, id);

        System.out.println("🎉 Assignment marked as Completed!");
    } catch (Exception e) {
        System.err.println("❌ Error completing assignment: " + e.getMessage());
    }
}


    // ==========================================
    // 2️⃣ MANAGE LOCATIONS
    // ==========================================
    public static void manageLocations() {
        System.out.println("\n📍 MANAGE LOCATIONS");
        System.out.println("1. Add Location");
        System.out.println("2. View Locations");
        System.out.println("3. Update Location");
        System.out.println("4. Delete Location");
        System.out.print("Enter choice: ");
        int c = sc.nextInt();

        switch (c) {
            case 1:
                addLocation();
                break;
            case 2:
                viewLocations();
                break;
            case 3:
                updateLocation();
                break;
            case 4:
                deleteLocation();
                break;
            default:
                System.out.println("❌ Invalid choice.");
        }
    }

    private static void addLocation() {
    try {
        // If previous input left a newline, consume it.
        // If you're calling this right after a nextInt(), this prevents reading an empty line.
        sc.nextLine();

        System.out.print("Enter location name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("⚠️ Location name cannot be empty.");
            return;
        }

        String query = "INSERT INTO tbl_routes (LocationName) VALUES (?)";

        // Use the existing config.addRecord(...) method (this exists in your config.java)
        database.addRecord(query, name);

        System.out.println("✅ Location added successfully!");
    } catch (Exception e) {
        System.err.println("❌ Error adding location: " + e.getMessage());
    }
}



    private static void viewLocations() {
        try {
            String query = "SELECT * FROM tbl_routes";
            List<Map<String, Object>> routes = database.fetchRecords(query);

            System.out.println("\n📍 Locations List:");
            for (Map<String, Object> r : routes) {
                System.out.println(r.get("id") + ". " + r.get("LocationName"));
            }
        } catch (Exception e) {
            System.err.println("❌ Error fetching locations: " + e.getMessage());
        }
    }

    private static void updateLocation() {
    try {
        System.out.print("Enter Location ID to update: ");
        int id = sc.nextInt();
        sc.nextLine(); // consume newline

        System.out.print("Enter new Location Name: ");
        String name = sc.nextLine();

        String query = "UPDATE tbl_routes SET LocationName = ? WHERE RouteID = ?";

        // ✅ Use config.updateRecord()
        database.updateRecord(query, name, id);

        System.out.println("✅ Location updated successfully!");
    } catch (Exception e) {
        System.err.println("❌ Error updating location: " + e.getMessage());
    }
}


   private static void deleteLocation() {
    try {
        System.out.print("Enter Location ID to delete: ");
        int id = sc.nextInt();

        String query = "DELETE FROM tbl_routes WHERE RouteID = ?";

        // ✅ Use config.deleteRecord()
        database.deleteRecord(query, id);

        System.out.println("🗑 Location deleted successfully!");
    } catch (Exception e) {
        System.err.println("❌ Error deleting location: " + e.getMessage());
    }
}


    // ==========================================
    // 3️⃣ MANAGE SCHEDULES
    // ==========================================
   public static void manageSchedules() {
    int choice;
    do {
        System.out.println("\n🗓 MANAGE COLLECTION SCHEDULES");
        System.out.println("1. Add Schedule");
        System.out.println("2. View Schedules");
        System.out.println("3. Update Schedule");
        System.out.println("4. Delete Schedule");
        System.out.println("5. Back");
        System.out.print("Enter choice: ");
        choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1:
                addSchedule();
                break;
            case 2:
                viewSchedules();
                break;
            case 3:
                updateSchedule();
                break;
            case 4:
                deleteSchedule();
                break;
            case 5:
                System.out.println("⬅ Returning to menu...");
                break;
            default:
                System.out.println("❌ Invalid choice.");
        }
    } while (choice != 5);
}
private static void addSchedule() {
    try {
        System.out.println("\n📍 Available Routes:");
        String routeQuery = "SELECT RouteID, LocationName FROM tbl_routes";
        java.util.List<java.util.Map<String, Object>> routes = database.fetchRecords(routeQuery);

        if (routes == null || routes.isEmpty()) {
            System.out.println("⚠️ No routes found. Please add a route first.");
            return;
        }

        for (java.util.Map<String, Object> route : routes) {
            System.out.println(route.get("RouteID") + ". " + route.get("LocationName"));
        }

        System.out.print("\nEnter Route ID: ");
        int routeId = sc.nextInt();
        sc.nextLine(); // consume newline

        System.out.print("Enter Collection Date (YYYY-MM-DD): ");
        String collectionDate = sc.nextLine();

        // ✅ Use config.addRecord() — it already handles parameters and SQL safely
        String insertQuery = "INSERT INTO tbl_schedules (RouteID, collection_date, Status) VALUES (?, ?, 'Scheduled')";
        database.addRecord(insertQuery, routeId, collectionDate);

        System.out.println("✅ Schedule added successfully!");
    } catch (Exception e) {
        System.err.println("❌ Error adding schedule: " + e.getMessage());
    }
}

private static void viewSchedules() {
    try {
        String query = 
            "SELECT s.id, r.LocationName, s.collection_date, s.Status " +
            "FROM tbl_schedules s " +
            "JOIN tbl_routes r ON s.RouteID = r.RouteID " +
            "ORDER BY s.collection_date DESC";

        // ✅ Uses config.fetchRecords()
        java.util.List<java.util.Map<String, Object>> schedules = database.fetchRecords(query);

        if (schedules == null || schedules.isEmpty()) {
            System.out.println("⚠️ No schedules found.");
            return;
        }

        System.out.println("\n🗓 COLLECTION SCHEDULES");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("| %-5s | %-20s | %-15s | %-12s |\n", "ID", "Route", "Collection Date", "Status");
        System.out.println("--------------------------------------------------------------------------------");

        for (java.util.Map<String, Object> s : schedules) {
            System.out.printf("| %-5s | %-20s | %-15s | %-12s |\n",
                    s.get("id"),
                    s.get("LocationName"),
                    s.get("collection_date"),
                    s.get("Status"));
        }

        System.out.println("--------------------------------------------------------------------------------");
    } catch (Exception e) {
        System.err.println("❌ Error viewing schedules: " + e.getMessage());
    }
}



private static void updateSchedule() {
    try {
        System.out.print("Enter Schedule ID to update: ");
        int id = sc.nextInt();
        sc.nextLine(); // consume leftover newline

        System.out.print("Enter new Collection Date (YYYY-MM-DD): ");
        String newDate = sc.nextLine();

        System.out.print("Enter new Status (Scheduled / Ongoing / Completed): ");
        String newStatus = sc.nextLine();

        String updateQuery = "UPDATE tbl_schedules SET collection_date = ?, Status = ? WHERE id = ?";

        // ✅ Fully utilize config.updateRecord()
        database.updateRecord(updateQuery, newDate, newStatus, id);

        System.out.println("✅ Schedule updated successfully!");
    } catch (Exception e) {
        System.err.println("❌ Error updating schedule: " + e.getMessage());
    }
}

private static void deleteSchedule() {
    try {
        System.out.print("Enter Schedule ID to delete: ");
        int id = sc.nextInt();

        // ✅ Use your config's deleteRecord() method
        String deleteQuery = "DELETE FROM tbl_schedules WHERE id = ?";
        database.deleteRecord(deleteQuery, id);

        System.out.println("🗑 Schedule deleted successfully!");
    } catch (Exception e) {
        System.err.println("❌ Error deleting schedule: " + e.getMessage());
    }
}



    // ==========================================
    // 4️⃣ MONITOR COLLECTIONS
    // ==========================================
    public static void monitorCollections() {
        System.out.println("📊 Monitoring waste collection progress...");
    }

    // ==========================================
    // 5️⃣ GENERATE REPORTS
    // ==========================================
    public static void generateReports() {
        System.out.println("🧾 Generating waste collection reports...");
    }
}
