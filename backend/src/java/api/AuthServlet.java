package api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;
import util.DBConnection;
import com.google.gson.JsonObject;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        JsonObject out = new JsonObject();

        String action = req.getParameter("action");
                if ("logout".equals(action)) {

            HttpSession session = req.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            out.addProperty("status", "success");
            out.addProperty("message", "Logged out successfully");

            resp.getWriter().write(out.toString());
            return;
        }
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String name = req.getParameter("name");

        if (email == null || email.isBlank() ||
                password == null || password.isBlank() ||
                password.getBytes(StandardCharsets.UTF_8).length > 72) {

            out.addProperty("status", "error");
            out.addProperty("message", "Invalid email or password");

            resp.getWriter().write(out.toString());
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            if ("register".equals(action)) {

                if (name == null || name.isBlank() ||
                        name.length() > 100 || email.length() > 150 ||
                        password.length() < 8) {

                    out.addProperty("status", "error");
                    out.addProperty("message", "Invalid registration data");

                } else {

                    String passwordHash =
                            BCrypt.hashpw(password, BCrypt.gensalt(12));

                    String sql = "INSERT INTO Users " +
                            "(FullName, Email, PasswordHash) VALUES (?, ?, ?)";

                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setString(1, name);
                        ps.setString(2, email);
                        ps.setString(3, passwordHash);

                        ps.executeUpdate();

                        out.addProperty("status", "success");
                        out.addProperty("message", "Registered");
                    }
                }

            } else if ("login".equals(action)) {

                String sql = "SELECT UserID, FullName, PasswordHash " +
                        "FROM Users WHERE Email = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, email);

                    try (ResultSet rs = ps.executeQuery()) {

                        boolean valid = false;

                        if (rs.next()) {

                            String hash = rs.getString("PasswordHash");

                            try {
                                valid = BCrypt.checkpw(password, hash);
                            } catch (IllegalArgumentException e) {
                                valid = false;
                            }

                            if (valid) {

                                HttpSession oldSession = req.getSession(false);

                                if (oldSession != null) {
                                    oldSession.invalidate();
                                }

                                HttpSession session = req.getSession(true);

                                session.setAttribute("userId", rs.getInt("UserID"));
                                session.setMaxInactiveInterval(3600);

                                out.addProperty("status", "success");
                                out.addProperty("userId", rs.getInt("UserID"));
                                out.addProperty("name", rs.getString("FullName"));
                            }
                        }

                        if (!valid) {
                            out.addProperty("status", "error");
                            out.addProperty("message", "Invalid email or password");
                        }
                    }
                }

            } else {

                out.addProperty("status", "error");
                out.addProperty("message", "Invalid action");
            }

        } catch (Exception e) {

            log("Authentication error", e);

            out.addProperty("status", "error");
            out.addProperty("message", "Server error");
        }

        resp.getWriter().write(out.toString());
    }
}
