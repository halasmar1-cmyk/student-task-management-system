package api;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;
import java.util.*;
import util.DBConnection;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

@WebServlet({"/api/subjects", "/api/tasks/search", "/api/statistics"})
public class TaskQueryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        try (Connection con = DBConnection.getConnection()) {
            int userId = Integer.parseInt(req.getParameter("userId"));

            if ("/api/subjects".equals(path)) {
                JsonArray arr = new JsonArray();
                PreparedStatement ps = con.prepareStatement(
                    "SELECT DISTINCT Subject FROM Tasks WHERE UserID=? AND Subject IS NOT NULL");
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) arr.add(rs.getString("Subject"));
                resp.getWriter().write(arr.toString());

            } else if ("/api/tasks/search".equals(path)) {
                String keyword = req.getParameter("keyword");
                String subject = req.getParameter("subject");
                String completed = req.getParameter("completed");
                String sort = req.getParameter("sort");

                StringBuilder sql = new StringBuilder("SELECT * FROM Tasks WHERE UserID=?");
                List<Object> params = new ArrayList<>();
                params.add(userId);

                if (keyword != null && !keyword.isEmpty()) {
                    sql.append(" AND (Title LIKE ? OR Description LIKE ?)");
                    params.add("%" + keyword + "%");
                    params.add("%" + keyword + "%");
                }
                if (subject != null && !subject.isEmpty()) {
                    sql.append(" AND Subject=?");
                    params.add(subject);
                }
                if (completed != null && !completed.isEmpty()) {
                    sql.append(" AND IsCompleted=?");
                    params.add(Boolean.parseBoolean(completed) ? 1 : 0);
                }
                if ("title".equals(sort)) sql.append(" ORDER BY Title ASC");
                else if ("subject".equals(sort)) sql.append(" ORDER BY Subject ASC");
                else sql.append(" ORDER BY DueDate ASC");

                PreparedStatement ps = con.prepareStatement(sql.toString());
                for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));

                ResultSet rs = ps.executeQuery();
                JsonArray arr = new JsonArray();
                while (rs.next()) {
                    JsonObject o = new JsonObject();
                    o.addProperty("taskId", rs.getInt("TaskID"));
                    o.addProperty("userId", rs.getInt("UserID"));
                    o.addProperty("title", rs.getString("Title"));
                    o.addProperty("description", rs.getString("Description"));
                    o.addProperty("subject", rs.getString("Subject"));
                    o.addProperty("dueDate", String.valueOf(rs.getDate("DueDate")));
                    o.addProperty("isCompleted", rs.getBoolean("IsCompleted"));
                    arr.add(o);
                }
                resp.getWriter().write(arr.toString());

            } else if ("/api/statistics".equals(path)) {
                JsonObject out = new JsonObject();
                PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) AS total, " +
                    "SUM(CASE WHEN IsCompleted=1 THEN 1 ELSE 0 END) AS completed, " +
                    "SUM(CASE WHEN IsCompleted=0 THEN 1 ELSE 0 END) AS pending, " +
                    "SUM(CASE WHEN IsCompleted=0 AND DueDate < CAST(GETDATE() AS DATE) THEN 1 ELSE 0 END) AS overdue " +
                    "FROM Tasks WHERE UserID=?");
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    out.addProperty("total", rs.getInt("total"));
                    out.addProperty("completed", rs.getInt("completed"));
                    out.addProperty("pending", rs.getInt("pending"));
                    out.addProperty("overdue", rs.getInt("overdue"));
                }

                JsonArray bySubject = new JsonArray();
                PreparedStatement ps2 = con.prepareStatement(
                    "SELECT Subject, COUNT(*) AS c FROM Tasks WHERE UserID=? GROUP BY Subject");
                ps2.setInt(1, userId);
                ResultSet rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    JsonObject o = new JsonObject();
                    o.addProperty("subject", rs2.getString("Subject"));
                    o.addProperty("count", rs2.getInt("c"));
                    bySubject.add(o);
                }
                out.add("bySubject", bySubject);
                resp.getWriter().write(out.toString());
            }
        } catch (Exception e) {
            JsonObject out = new JsonObject();
            out.addProperty("status", "error");
            out.addProperty("message", e.getMessage());
            resp.getWriter().write(out.toString());
        }
    }
}