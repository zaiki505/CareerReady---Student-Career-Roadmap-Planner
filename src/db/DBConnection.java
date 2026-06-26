package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/careerready_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static String lastError = null;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void setLastError(String msg) { 
    	lastError = msg; 
    }
    
    public static String getLastError() { 
    	return lastError; 
    }
    
    public static void clearLastError() { 
    	lastError = null; 
    }
}