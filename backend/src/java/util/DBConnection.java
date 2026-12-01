package util;

import java.sql.*;

public class DBConnection {

    public static Connection getConnection() throws Exception {

        String url = "jdbc:sqlserver://127.0.0.1:1433;"
                + "databaseName=StudentTaskManagementDB;"
                + "encrypt=true;"
                + "trustServerCertificate=true;";

        String username = "student_task_api";
        String password = System.getenv("DB_PASSWORD");

        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

        return DriverManager.getConnection(url, username, password);
    }
}