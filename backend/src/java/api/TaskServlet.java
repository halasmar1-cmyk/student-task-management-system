package api;

import java.io.IOException;
import java.sql.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import util.DBConnection;

@WebServlet("/api/tasks")
public class TaskServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        JsonObject out = new JsonObject();

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null) {

            out.addProperty("status", "error");
            out.addProperty("message", "Please login first");

            resp.getWriter().write(out.toString());
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String action = req.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {

            // Create Task
            if ("create".equals(action)) {

                String title = req.getParameter("title");
                String description = req.getParameter("description");
                String dueDate = req.getParameter("dueDate");
                String priority = req.getParameter("priority");

                if (title == null || title.isBlank() ||
                        title.length() > 200) {

                    throw new IllegalArgumentException("Invalid title");
                }

                if (priority == null) {
                    priority = "Medium";
                }

                if (!priority.equals("Low") &&
                        !priority.equals("Medium") &&
                        !priority.equals("High")) {

                    throw new IllegalArgumentException("Invalid priority");
                }

                String sql = "INSERT INTO Tasks " +
                        "(UserID, Title, Description, DueDate, Priority, Status) " +
                        "VALUES (?, ?, ?, ?, ?, 'Pending')";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, userId);
                    ps.setString(2, title);
                    ps.setString(3, description);

                    if (dueDate == null || dueDate.isBlank()) {
                        ps.setNull(4, Types.DATE);
                    } else {
                        ps.setDate(4, Date.valueOf(dueDate));
                    }

                    ps.setString(5, priority);
                    ps.executeUpdate();
                }

                out.addProperty("status", "success");
                out.addProperty("message", "Task created");

                // Read Tasks
            } else if ("list".equals(action)) {

                String sql = "SELECT * FROM Tasks " +
                        "WHERE UserID = ? ORDER BY TaskID DESC";

                JsonArray tasks = new JsonArray();

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            JsonObject task = new JsonObject();

                            task.addProperty("taskId", rs.getInt("TaskID"));
                            task.addProperty("title", rs.getString("Title"));
                            task.addProperty("description",
                                    rs.getString("Description"));
                            task.addProperty("dueDate", rs.getString("DueDate"));
                            task.addProperty("priority", rs.getString("Priority"));
                            task.addProperty("status", rs.getString("Status"));

                            tasks.add(task);
                        }
                    }
                }

                out.addProperty("status", "success");
                out.add("tasks", tasks);

                // Update Task
            } else if ("update".equals(action)) {

                int taskId = Integer.parseInt(req.getParameter("taskId"));

                String title = req.getParameter("title");
                String description = req.getParameter("description");
                String dueDate = req.getParameter("dueDate");
                String priority = req.getParameter("priority");
                String status = req.getParameter("status");

                if (title == null || title.isBlank() ||
                        title.length() > 200) {

                    throw new IllegalArgumentException("Invalid title");
                }

                if (!"Low".equals(priority) &&
                        !"Medium".equals(priority) &&
                        !"High".equals(priority)) {

                    throw new IllegalArgumentException("Invalid priority");
                }

                if (!"Pending".equals(status) &&
                        !"In Progress".equals(status) &&
                        !"Completed".equals(status)) {

                    throw new IllegalArgumentException("Invalid status");
                }

                String sql = "UPDATE Tasks SET Title = ?, " +
                        "Description = ?, DueDate = ?, Priority = ?, Status = ? " +
                        "WHERE TaskID = ? AND UserID = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, title);
                    ps.setString(2, description);

                    if (dueDate == null || dueDate.isBlank()) {
                        ps.setNull(3, Types.DATE);
                    } else {
                        ps.setDate(3, Date.valueOf(dueDate));
                    }

                    ps.setString(4, priority);
                    ps.setString(5, status);
                    ps.setInt(6, taskId);
                    ps.setInt(7, userId);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        out.addProperty("status", "success");
                        out.addProperty("message", "Task updated");
                    } else {
                        out.addProperty("status", "error");
                        out.addProperty("message", "Task not found");
                    }
                }

                // Delete Task
            } else if ("delete".equals(action)) {

                int taskId = Integer.parseInt(req.getParameter("taskId"));

                String sql = "DELETE FROM Tasks " +
                        "WHERE TaskID = ? AND UserID = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, taskId);
                    ps.setInt(2, userId);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        out.addProperty("status", "success");
                        out.addProperty("message", "Task deleted");
                    } else {
                        out.addProperty("status", "error");
                        out.addProperty("message", "Task not found");
                    }
                }

            } else {

                out.addProperty("status", "error");
                out.addProperty("message", "Invalid action");
            }

        } catch (IllegalArgumentException e) {

            out.addProperty("status", "error");
            out.addProperty("message", "Invalid task data");

        } catch (Exception e) {

            log("Task API error", e);

            out.addProperty("status", "error");
            out.addProperty("message", "Server error");
        }

        resp.getWriter().write(out.toString());
    }
}