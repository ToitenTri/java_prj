package config;
import java.sql.*;
public class DBconnection{
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hau?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER_NAME = "root";
    private static final String PASSWORD = "";
    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(DB_URL, USER_NAME, PASSWORD);
    }
}