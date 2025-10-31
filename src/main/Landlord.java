package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Landlord {

    // ===========================
    // LANDLORD MENU
    // ===========================
    public static void landlordMenu(config db, String landlordFullName) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== LANDLORD MENU ===");
            System.out.println("1. View All Tenants");
            System.out.println("2. Approve Pending Tenants");
            System.out.println("3. View All Rooms");
            System.out.println("4. Approve Pending Rooms");
            System.out.println("5. View All Properties");
            System.out.println("6. Approve Pending Properties");
            System.out.println("7. Exit");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // flush newline

            switch (choice) {
                case 1:
                    Main.viewTenants(db);
                    break;
                case 2:
                    approvePendingTenants(db, sc);
                    break;
                case 3:
                    viewAllRooms(db);
                    break;
                case 4:
                    if (hasApprovedTenants(db)) {
                        approvePendingRooms(db, sc, landlordFullName);
                    } else {
                        System.out.println("⚠️ You cannot approve rooms until at least one tenant is approved.");
                    }
                    break;
                case 5:
                    viewAllProperties(db);
                    break;
                case 6:
                    approvePendingProperties(db, sc, landlordFullName);
                    break;
                case 7:
                    System.out.println("👋 Exiting Landlord Menu...");
                    running = false;
                    continue;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            if (running) {
                System.out.print("Return to Landlord Menu? (Y/N): ");
                char cont = sc.nextLine().charAt(0);
                if (cont != 'Y' && cont != 'y') {
                    running = false;
                    System.out.println("👋 Exiting Landlord Menu...");
                }
            }
        }
    }

    // ===========================
    // VIEW ALL ROOMS
    // ===========================
    public static void viewAllRooms(config db) {
        System.out.println("\n=== ALL ROOMS ===");
        String qry = "SELECT * FROM rooms";
        String[] headers = {"Room ID", "Description", "Capacity", "Price", "Status", "Added By Agent", "Approved By Landlord"};
        String[] columns = {"room_id", "r_description", "r_capacity", "r_price", "r_status", "added_by_agent", "approved_by_landlord"};
        db.viewRecords(qry, headers, columns);
    }

    // ===========================
    // APPROVE PENDING TENANTS
    // ===========================
    public static void approvePendingTenants(config db, Scanner sc) {
        System.out.println("\n=== PENDING TENANTS ===");
        String qry = "SELECT * FROM roomrental WHERE t_status = 'Pending'";
        String[] headers = {"ID", "First Name", "Last Name", "Added By Agent"};
        String[] columns = {"s_id", "s_fname", "s_lname", "added_by_agent"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Tenant ID to approve: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE roomrental SET t_status = 'Approved' WHERE s_id = ?";
        db.updateRecord(sql, id);
        System.out.println("✅ Tenant approved successfully!");
    }

    // ===========================
    // APPROVE PENDING ROOMS
    // ===========================
    public static void approvePendingRooms(config db, Scanner sc, String landlordFullName) {
        System.out.println("\n=== PENDING ROOMS ===");
        String qry = "SELECT * FROM rooms WHERE r_status = 'Pending'";
        String[] headers = {"Room ID", "Description", "Capacity", "Price", "Added By Agent", "Status"};
        String[] columns = {"room_id", "r_description", "r_capacity", "r_price", "added_by_agent", "r_status"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Room ID to approve: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE rooms SET r_status = 'Available', approved_by_landlord = ? WHERE room_id = ?";
        db.updateRecord(sql, landlordFullName, roomId);

        System.out.println("🏠 Room approved successfully! Approved by " + landlordFullName + ".");
    }

    // ===========================
    // VIEW ALL PROPERTIES
    // ===========================
    public static void viewAllProperties(config db) {
        System.out.println("\n=== ALL PROPERTIES ===");
        String qry = "SELECT * FROM properties";
        String[] headers = {"Property ID", "Location", "Room Type", "Status", "Added By Agent", "Approved By Landlord"};
        String[] columns = {"property_id", "location", "type_of_room", "p_status", "added_by_agent", "approved_by_landlord"};
        db.viewRecords(qry, headers, columns);
    }

    // ===========================
    // APPROVE PENDING PROPERTIES
    // ===========================
    public static void approvePendingProperties(config db, Scanner sc, String landlordFullName) {
        System.out.println("\n=== PENDING PROPERTIES ===");
        String qry = "SELECT * FROM properties WHERE p_status = 'Pending'";
        String[] headers = {"Property ID", "Location", "Room Type", "Added By Agent", "Status"};
        String[] columns = {"property_id", "location", "type_of_room", "added_by_agent", "p_status"};
        db.viewRecords(qry, headers, columns);

        // Check if any pending property exists
        List<Map<String, Object>> pendingList = db.fetchRecords("SELECT * FROM properties WHERE p_status = 'Pending'");
        if (pendingList.isEmpty()) {
            System.out.println("⚠️ No pending properties found.");
            return;
        }

        System.out.print("Enter Property ID to approve: ");
        int propId = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE properties SET p_status = 'Available', approved_by_landlord = ? WHERE property_id = ?";
        db.updateRecord(sql, landlordFullName, propId);

        System.out.println("🏡 Property approved successfully! Approved by " + landlordFullName + ".");
    }

    // ===========================
    // CHECK IF THERE ARE APPROVED TENANTS
    // ===========================
    public static boolean hasApprovedTenants(config db) {
        String qry = "SELECT COUNT(*) AS count FROM roomrental WHERE t_status = 'Approved'";
        List<Map<String, Object>> result = db.fetchRecords(qry);
        int count = Integer.parseInt(result.get(0).get("count").toString());
        return count > 0;
    }
}
