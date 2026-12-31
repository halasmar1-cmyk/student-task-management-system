package api;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;
import util.DBConnection;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

@WebServlet("/api/tables")
public class TablesServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        JsonArray arr = new JsonArray();

        try (Connection con = DBConnection.getConnection()) {
            con.createStatement().execute(
                "IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME='Tasks' AND COLUMN_NAME='Subject') " +
                "ALTER TABLE Tasks ADD Subject NVARCHAR(100)");

            con.createStatement().execute(
                "IF NOT EXISTS (SELECT * FROM Tasks WHERE Title='Math Homework') " +
                "INSERT INTO Tasks (UserID, Title, Description, DueDate, IsCompleted, Subject) VALUES " +
                "(1, 'Math Homework', 'Chapter 5 exercises', '2027-01-10', 0, 'Math'), " +
                "(1, 'Java Project', 'Finish backend API', '2027-01-05', 0, 'Java'), " +
                "(1, 'English Essay', 'Write essay about technology', '2026-12-20', 1, 'English')");

            PreparedStatement ps = con.prepareStatement(
                "SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS ORDER BY TABLE_NAME, ORDINAL_POSITION");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JsonObject o = new JsonObject();
                o.addProperty("table", rs.getString("TABLE_NAME"));
                o.addProperty("column", rs.getString("COLUMN_NAME"));
                o.addProperty("type", rs.getString("DATA_TYPE"));
                arr.add(o);
            }
        } catch (Exception e) {
            JsonObject o = new JsonObject();
            o.addProperty("error", e.getMessage());
            arr.add(o);
        }
        resp.getWriter().write(arr.toString());
    }
}