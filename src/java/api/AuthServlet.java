package api;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;
import util.DBConnection;
import com.google.gson.JsonObject;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        JsonObject out = new JsonObject();
        String action = req.getParameter("action");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String name = req.getParameter("name");

        try (Connection con = DBConnection.getConnection()) {
            if ("register".equals(action)) {
                PreparedStatement ps = con.prepareStatement("INSERT INTO Users (Name, Email, PasswordHash) VALUES (?, ?, ?)");
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.executeUpdate();
                out.addProperty("status", "success");
                out.addProperty("message", "Registered");
            } else if ("login".equals(action)) {
                PreparedStatement ps = con.prepareStatement("SELECT UserID, Name FROM Users WHERE Email=? AND PasswordHash=?");
                ps.setString(1, email);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    out.addProperty("status", "success");
                    out.addProperty("userId", rs.getInt("UserID"));
                    out.addProperty("name", rs.getString("Name"));
                } else {
                    out.addProperty("status", "error");
                    out.addProperty("message", "Invalid email or password");
                }
            }
        } catch (Exception e) {
            out.addProperty("status", "error");
            out.addProperty("message", e.getMessage());
        }
        resp.getWriter().write(out.toString());
    }
}