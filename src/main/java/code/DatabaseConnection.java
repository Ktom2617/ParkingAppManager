package code;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//QUẢN LÝ KẾT NỐI JDBC TỚI MYSQL
public class DatabaseConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/parking_manager_db"
                    + "?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8";

   //tk va mk database
    private static final String USER = "root";
    private static final String PASSWORD = "2617";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    //check connection
    public static String kiemTraKetNoi() {
        try (Connection conn = getConnection()) {
            return null;
        } catch (SQLException ex) {
            return ex.getMessage();
        }
    }
}