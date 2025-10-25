package wastecollection;

import config.config;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class UserFunctions {

    static Scanner sc = new Scanner(System.in);
    static config database = new config();

    // =====================================================
    // 🔐 HASH PASSWORD (SHA-256)
    // =====================================================
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();

            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b)); // convert byte to hex
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password: " + e.getMessage());
        }
    }

    // =====================================================
    // 🔑 LOGIN FUNCTION
    // =====================================================
    public static String login() {
    System.out.print("Enter Email: ");
    String email = sc.next();
    System.out.print("Enter Password: ");
    String pass = sc.next();

    // 🔐 Convert password to hash
    String hashedInput = hashPassword(pass);

    // 👀 Display conversion for testing (optional)
    System.out.println("\n===============================");
    System.out.println("🔍 Password entered: " + pass);
    System.out.println("🔐 Hashed password:  " + hashedInput);
    System.out.println("===============================\n");

    String qry = "SELECT * FROM tbl_users WHERE Email = ? AND Password = ?";

    List<Map<String, Object>> result = null;

    try {
        result = database.fetchRecords(qry, email, hashedInput);
    } catch (Exception e) {
        System.err.println("❌ Database error during login: " + e.getMessage());
        return null;
    }

    if (result == null || result.isEmpty()) {
        System.out.println("❌ Invalid email or password.");
        return null;
    }

    Map<String, Object> user = result.get(0);
    if (user == null) {
        System.out.println("❌ Error: User data missing.");
        return null;
    }

    String name = user.get("Name").toString();
    String stat = user.get("Status").toString();
    String role = user.get("Role").toString();

    if (stat.equalsIgnoreCase("Pending")) {
        System.out.println("⚠️ Account is Pending. Please contact Admin.");
        return null;
    } else if (stat.equalsIgnoreCase("Rejected")) {
        System.out.println("❌ Account has been rejected by Admin.");
        return null;
    } else {
        System.out.println("✅ LOGIN SUCCESS! Welcome, " + name + ".");
        return role;
    }
}


    // =====================================================
    // 📝 REGISTER FUNCTION
    // =====================================================
    public static void register() {
        config con = new config();

        System.out.print("Enter Your Name: ");
        String name = sc.next();

        String email;
        while (true) {
            System.out.print("Enter Email: ");
            email = sc.next();

            String checkQry = "SELECT * FROM tbl_users WHERE Email = ?";
            List<Map<String, Object>> checkResult = con.fetchRecords(checkQry, email);

            if (checkResult == null || checkResult.isEmpty()) {
                break;
            } else {
                System.out.println("⚠️ Email already exists, please try another.");
            }
        }

        System.out.print("Enter Phone Number: ");
        String phone = sc.next();

        // ROLE SELECTION
        String role = "";
        while (true) {
            System.out.println("Select Role:");
            System.out.println("1 - Admin");
            System.out.println("2 - Manager");
            System.out.println("3 - Employee");
            System.out.print("Enter your choice: ");
            String input = sc.next();

            if (input.equals("1")) {
                role = "Admin";
                break;
            } else if (input.equals("2")) {
                role = "Manager";
                break;
            } else if (input.equals("3")) {
                role = "Employee";
                break;
            } else {
                System.out.println("❌ Invalid choice! Please select 1, 2, or 3.");
            }
        }

        System.out.print("Enter Password: ");
        String password = sc.next();
        String hashedPassword = hashPassword(password);
        String status = "Pending"; // All new accounts start as pending

        String insertSQL = "INSERT INTO tbl_users (Name, Password, Email, Phone, Role, Status) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            con.addRecord(insertSQL, name, hashedPassword, email, phone, role, status);
            System.out.println("✅ Registration successful! Role: " + role + ", Status: " + status);
        } catch (Exception e) {
            System.err.println("❌ Database error while registering: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // =====================================================
    // ✏️ UPDATE USER FUNCTION
    // =====================================================
    public static void updateUser() {
        System.out.println("\n=== CURRENT USERS ===");
        AdminDashboard.viewUsers(); // Show existing users for reference

        System.out.print("\nEnter User ID to Update: ");
        int id = sc.nextInt();

        System.out.print("Enter New Name: ");
        String name = sc.next();
        System.out.print("Enter New Password: ");
        String password = sc.next();
        System.out.print("Enter New Email: ");
        String email = sc.next();
        System.out.print("Enter New Phone: ");
        String phone = sc.next();
        System.out.print("Enter New Role (Admin/Manager/Employee): ");
        String role = sc.next();

        String hashedPassword = hashPassword(password);
        String sql = "UPDATE tbl_users SET Name = ?, Password = ?, Email = ?, Phone = ?, Role = ? WHERE ID = ?";

        try {
            database.updateRecord(sql, name, hashedPassword, email, phone, role, id);
            System.out.println("✅ User updated successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error updating user: " + e.getMessage());
        }
    }

    // =====================================================
    // 🗑️ DELETE USER FUNCTION
    // =====================================================
    public static void deleteUser() {
        System.out.println("\n=== CURRENT USERS ===");
        AdminDashboard.viewUsers();

        System.out.print("\nEnter User ID to Delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM tbl_users WHERE ID = ?";
        try {
            database.deleteRecord(sql, id);
            System.out.println("🗑️ User deleted successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error deleting user: " + e.getMessage());
        }
    }
public static void manageUsers() {
    int c;
    do {
        System.out.println("\n👤 USER MANAGEMENT");
        System.out.println("1. View All Users");
        System.out.println("2. Approve User");
        System.out.println("3. Reject User");
        System.out.println("4. Update User Info");
        System.out.println("5. Delete User");
        System.out.println("6. Back to Admin Menu");
        System.out.print("Enter choice: ");
        c = sc.nextInt();
        sc.nextLine();

        switch (c) {
            case 1:
                viewUsers();
                break;
            case 2:
                approveUser();
                break;
            case 3:
                rejectUser();
                break;
            case 4:
                updateUser();
                break;
            case 5:
                deleteUser();
                break;
            case 6:
                System.out.println("⬅ Returning to Admin Dashboard...");
                break;
            default:
                System.out.println("❌ Invalid choice. Try again.");
        }
    } while (c != 6);
}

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
}
