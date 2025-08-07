import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.sql.*;
import java.util.Scanner;

public class CrudOperation {

    private static final String URL = "jdbc:postgresql://localhost:5432/test_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "smey12345";
    private static final Scanner SCANNER = new Scanner(System.in);

    public void createUser() throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.print("Enter user name: ");
            String name = SCANNER.nextLine();

            System.out.print("Enter user email: ");
            String email = SCANNER.nextLine();

            System.out.print("Enter gender (Male/Female): ");
            String gender = SCANNER.nextLine();

            if (!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female")) {
                System.out.println("❌ Invalid gender. Please enter 'Male' or 'Female'.");
                return;
            }

            if (emailExists(email)) {
                System.out.println("❌ Email already exists. Please use another email.");
                return;
            }

            String sql = "INSERT INTO users (name, email, gender) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, gender);
                int rowsAffected = ps.executeUpdate();

                System.out.println(rowsAffected > 0
                        ? "✅ User created successfully!"
                        : "❌ Failed to create user.");
            }
        }
    }

    public void showAllUsers() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY id";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            Table table = new Table(4, BorderStyle.UNICODE_ROUND_BOX);
            table.addCell("ID");
            table.addCell("Name");
            table.addCell("Email");
            table.addCell("Gender");

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                table.addCell(String.valueOf(rs.getInt("id")));
                table.addCell(rs.getString("name"));
                table.addCell(rs.getString("email"));
                table.addCell(rs.getString("gender"));
            }

            if (hasData) {
                System.out.println("📋 All Users:");
                System.out.println(table.render());
            } else {
                System.out.println("ℹ️ No users found.");
            }
        }
    }

    public void readUserById() throws SQLException {
        System.out.print("Enter user ID to find: ");
        int userId = Integer.parseInt(SCANNER.nextLine());

        if (!existsUserById(userId)) {
            System.out.println("❌ User with ID " + userId + " does not exist.");
            return;
        }

        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("✅ User Found:");
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Gender: " + rs.getString("gender"));
            }
        }
    }

    public void updateUserById() throws SQLException {
        System.out.print("Enter user ID to update: ");
        int userId = Integer.parseInt(SCANNER.nextLine());

        if (!existsUserById(userId)) {
            System.out.println("❌ User with ID " + userId + " does not exist.");
            return;
        }

        System.out.print("Enter new name: ");
        String name = SCANNER.nextLine();

        System.out.print("Enter new email: ");
        String email = SCANNER.nextLine();

        System.out.print("Enter new gender (Male/Female): ");
        String gender = SCANNER.nextLine();

        if (!gender.equalsIgnoreCase("Male") && !gender.equalsIgnoreCase("Female")) {
            System.out.println("❌ Invalid gender. Please enter 'Male' or 'Female'.");
            return;
        }

        String sql = "UPDATE users SET name = ?, email = ?, gender = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, gender);
            ps.setInt(4, userId);

            int rowsAffected = ps.executeUpdate();
            System.out.println(rowsAffected > 0
                    ? "✅ User updated successfully."
                    : "❌ Failed to update user.");
        }
    }

    public void deleteUserById() throws SQLException {
        System.out.print("Enter user ID to delete: ");
        int userId = Integer.parseInt(SCANNER.nextLine());

        if (!existsUserById(userId)) {
            System.out.println("❌ User with ID " + userId + " does not exist.");
            return;
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            int rowsAffected = ps.executeUpdate();

            System.out.println(rowsAffected > 0
                    ? "✅ User deleted successfully."
                    : "❌ Failed to delete user.");
        }
    }

    // New method to check user existence by ID interactively
    public void checkUserExistsById() throws SQLException {
        System.out.print("Enter user ID to check: ");
        int userId = Integer.parseInt(SCANNER.nextLine());

        boolean exists = existsUserById(userId);

        if (exists) {
            System.out.println("✅ User with ID " + userId + " exists.");
        } else {
            System.out.println("❌ User with ID " + userId + " does not exist.");
        }
    }

    public static boolean existsUserById(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public static boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public static void main(String[] args) {
        CrudOperation crud = new CrudOperation();

        while (true) {
            System.out.println("""
                    ---------------------------------------
                    1. Create User
                    2. Read User by ID
                    3. Update User by ID
                    4. Delete User by ID
                    5. Check if User Exists by ID
                    6. Show All Users
                    0. Exit
                    ---------------------------------------
                    """);
            System.out.print("👉 Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(SCANNER.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1 -> crud.createUser();
                    case 2 -> crud.readUserById();
                    case 3 -> crud.updateUserById();
                    case 4 -> crud.deleteUserById();
                    case 5 -> crud.checkUserExistsById();  // Fixed here
                    case 6 -> crud.showAllUsers();
                    case 0 -> {
                        System.out.println("👋 Goodbye!");
                        return;
                    }
                    default -> System.out.println("❌ Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("❌ SQL Error: " + e.getMessage());
            }

            System.out.println(); // space between actions
        }
    }
}
