import java.sql.*;
import java.util.Scanner;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.DriverManager;


public class CrudOperation {


    private static final String URL = "jdbc:postgresql://localhost:5432/test_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "smey12345";

    private static final Scanner SCANNER = new Scanner(System.in);

    public void createUser() throws SQLException {
        Connection conn = DriverManager.getConnection(URL , USER, PASSWORD);


        System.out.println("Please enter your details to insert a new record:");
        System.out.println("Enter user name:");
        String name = SCANNER.nextLine();

        System.out.println("Enter user email:");
        String email = SCANNER.nextLine();

        System.out.println("Enter  gender:");
        String gender = SCANNER.nextLine();


     User user = new User( null, name, email, gender);
     String sql = """
              insert into users (default, name, email, gender)
                values (?,?, ?, ?)
             """;
     PreparedStatement ps = conn.prepareStatement(sql);
        ps.setObject(1, null);
        ps.setString(2, name);
        ps.setString(3, email);
        ps.setString (4, gender);
            int rowsAffected = ps.executeUpdate();

        if (rowsAffected > 0) {
            System.out.println("User created successfully!");
        } else {
            System.out.println("Failed to create user.");
        }
    }

    public  void readUserById() throws SQLException {
        Connection conn = DriverManager.getConnection(URL , USER, PASSWORD);
        System.out.println("Enter user ID to find:");
        int userId = SCANNER.nextInt();
        SCANNER.nextLine(); // Consume the newline character

        String sql = "SELECT * FROM users WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        User user = new User(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("gender")
        );
    }



    public static void main(String[] args) {
        CrudOperation crudOperation = new CrudOperation();
       while (true){
           """(
                  1. Create User
                     2. Read User by ID
                        3. Update User by ID
                        4. Delete User by ID
                        5. Exit
                   """);
              System.out.println("Please select an option:");
              int choice = Integer.parseInt(SCANNER.nextLine());

              if (choice == 0) break;
              try {
                  switch (choice) {
                      case 1 -> crudOperation.createUser();
                      case 2 -> crudOperation.readUserById();

                      case 3 -> {
                          System.out.println("Exiting the application.");
                          return;
                      }
                  }
                } catch (SQLException e) {
                  System.out.println(e.getMessage());
              }
       }
    }
}
