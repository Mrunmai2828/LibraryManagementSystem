import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/librarydb";
        String user = "root";
        String pass = "WJ28@krhps"; // change if neededs

        try (Scanner sc = new Scanner(System.in)) {
            try (Connection con = DriverManager.getConnection(url, user, pass)) {
                System.out.println("✅ Connected to Library Database!");

                while (true) {
                    System.out.println("\n===== LIBRARY MANAGEMENT MENU =====");
                    System.out.println("1. Add Book");
                    System.out.println("2. View Books");
                    System.out.println("3. Update Book Price/Status");
                    System.out.println("4. Delete Book");
                    System.out.println("5. Exit");
                    System.out.print("Enter your choice: ");
                    int choice = sc.nextInt();
                    sc.nextLine();

                    switch (choice) {

                        case 1:
                            System.out.print("Enter Book Title: ");
                            String title = sc.nextLine();
                            System.out.print("Enter Author Name: ");
                            String author = sc.nextLine();
                            System.out.print("Enter Price: ");
                            double price = sc.nextDouble();
                            sc.nextLine();
                            System.out.print("Enter Status (Available/Issued): ");
                            String status = sc.nextLine();

                            String insertQuery = "INSERT INTO books (title, author, price, status) VALUES (?, ?, ?, ?)";
                            try (PreparedStatement psInsert = con.prepareStatement(insertQuery)) {
                                psInsert.setString(1, title);
                                psInsert.setString(2, author);
                                psInsert.setDouble(3, price);
                                psInsert.setString(4, status);

                                int rowsInserted = psInsert.executeUpdate();
                                System.out.println("✅ " + rowsInserted + " Book Added Successfully!");
                            }
                            break;

                        case 2:
                            String selectQuery = "SELECT * FROM books";
                            try (Statement stmt = con.createStatement();
                                 ResultSet rs = stmt.executeQuery(selectQuery)) {

                                System.out.println("\nID | Title                 | Author           | Price   | Status     | Added On");
                                System.out.println("--------------------------------------------------------------------------------");
                                while (rs.next()) {
                                    System.out.printf("%-2d | %-20s | %-15s | %-7.2f | %-10s | %s%n",
                                            rs.getInt("book_id"),
                                            rs.getString("title"),
                                            rs.getString("author"),
                                            rs.getDouble("price"),
                                            rs.getString("status"),
                                            rs.getTimestamp("added_on"));
                                }
                            }
                            break;

                        case 3:
                            System.out.print("Enter Book ID to Update: ");
                            int uid = sc.nextInt();
                            System.out.print("Enter New Price: ");
                            double newPrice = sc.nextDouble();
                            sc.nextLine();
                            System.out.print("Enter New Status (Available/Issued): ");
                            String newStatus = sc.nextLine();

                            String updateQuery = "UPDATE books SET price=?, status=? WHERE book_id=?";
                            try (PreparedStatement psUpdate = con.prepareStatement(updateQuery)) {
                                psUpdate.setDouble(1, newPrice);
                                psUpdate.setString(2, newStatus);
                                psUpdate.setInt(3, uid);

                                int rowsUpdated = psUpdate.executeUpdate();
                                if (rowsUpdated > 0) {
                                    System.out.println("✏️ Book Updated Successfully!");
                                } else {
                                    System.out.println("❌ Book ID not found.");
                                }
                            }
                            break;

                        case 4:
                            System.out.print("Enter Book ID to Delete: ");
                            int did = sc.nextInt();
                            sc.nextLine();

                            String deleteQuery = "DELETE FROM books WHERE book_id=?";
                            try (PreparedStatement psDelete = con.prepareStatement(deleteQuery)) {
                                psDelete.setInt(1, did);

                                int rowsDeleted = psDelete.executeUpdate();
                                if (rowsDeleted > 0) {
                                    System.out.println("🗑 Book Deleted Successfully!");
                                } else {
                                    System.out.println("❌ Book ID not found.");
                                }
                            }
                            break;

                        case 5:
                            System.out.println("👋 Exiting Library Management System...");
                            return;

                        default:
                            System.out.println("❌ Invalid choice! Try again.");
                    }
                }
            } catch (SQLException e) {
                System.err.println("Database Error: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
