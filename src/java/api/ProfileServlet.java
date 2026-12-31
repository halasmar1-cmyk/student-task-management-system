package api;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;
import util.DBConnection;
import com.google.gson.JsonObject;

@WebServlet("/api/profile")
public class ProfileServlet extends HttpServlet {

    // عرض بيانات المستخدم
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        JsonObject out = new JsonObject();

        try (Connection con = DBConnection.getConnection()) {
            int userId = Integer.parseInt(req.getParameter("userId"));

            PreparedStatement ps = con.prepareStatement(
                "SELECT UserID, Name, Email FROM Users WHERE UserID = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.addProperty("status", "success");
                out.addProperty("userId", rs.getInt("UserID"));
                out.addProperty("name", rs.getString("Name"));
                out.addProperty("email", rs.getString("Email"));
            } else {
                out.addProperty("status", "error");
                out.addProperty("message", "User not found");
            }
        } catch (Exception e) {
            out.addProperty("status", "error");
            out.addProperty("message", e.getMessage());
        }
        resp.getWriter().write(out.toString());
    }

    // تعديل البيانات + تغيير كلمة المرور
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        JsonObject out = new JsonObject();
        String action = req.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            int userId = Integer.parseInt(req.getParameter("userId"));

            if ("update".equals(action)) {
                String name = req.getParameter("name");
                String email = req.getParameter("email");

                PreparedStatement ps = con.prepareStatement(
                    "UPDATE Users SET Name = ?, Email = ? WHERE UserID = ?");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setInt(3, userId);

                if (ps.executeUpdate() > 0) {
                    out.addProperty("status", "success");
                    out.addProperty("message", "Profile updated");
                } else {
                    out.addProperty("status", "error");
                    out.addProperty("message", "User not found");
                }

            } else if ("changePassword".equals(action)) {
                String oldPassword = req.getParameter("oldPassword");
                String newPassword = req.getParameter("newPassword");

                PreparedStatement ps = con.prepareStatement(
                    "UPDATE Users SET PasswordHash = ? WHERE UserID = ? AND PasswordHash = ?");
                ps.setString(1, newPassword);
                ps.setInt(2, userId);
                ps.setString(3, oldPassword);

                if (ps.executeUpdate() > 0) {
                    out.addProperty("status", "success");
                    out.addProperty("message", "Password changed");
                } else {
                    out.addProperty("status", "error");
                    out.addProperty("message", "Old password is wrong");
                }
            } else {
                out.addProperty("status", "error");
                out.addProperty("message", "Invalid action");
            }
        } catch (Exception e) {
            out.addProperty("status", "error");
            out.addProperty("message", e.getMessage());
        }
        resp.getWriter().write(out.toString());
    }
}
