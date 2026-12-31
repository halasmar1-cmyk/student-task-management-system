package api;

import java.io.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;
import java.security.MessageDigest;
import java.util.Base64;
import util.DBConnection;
import com.google.gson.*;

@WebServlet({"/api/user/profile", "/api/user/change-password"})
public class UserProfileServlet extends HttpServlet {

    private JsonObject readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = req.getReader()) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        if (sb.length() == 0) return new JsonObject();
        return JsonParser.parseString(sb.toString()).getAsJsonObject();
    }

    private void write(HttpServletResponse resp, JsonObject o) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(o.toString());
    }

    private String sha256Hex(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] h = md.digest(s.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : h) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private String sha256Base64(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return Base64.getEncoder().encodeToString(md.digest(s.getBytes("UTF-8")));
    }

    // عرض بيانات المستخدم
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonObject out = new JsonObject();
        try (Connection con = DBConnection.getConnection()) {
            int userId = Integer.parseInt(req.getParameter("userId"));
            PreparedStatement ps = con.prepareStatement(
                "SELECT UserID, Name, Email FROM Users WHERE UserID=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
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
        write(resp, out);
    }

    // تعديل بيانات المستخدم
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JsonObject out = new JsonObject();
        try (Connection con = DBConnection.getConnection()) {
            JsonObject body = readBody(req);
            int userId = body.get("userId").getAsInt();
            String name = body.get("name").getAsString();
            String email = body.get("email").getAsString();

            PreparedStatement ps = con.prepareStatement(
                "UPDATE Users SET Name=?, Email=? WHERE UserID=?");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, userId);
            int rows = ps.executeUpdate();

            out.addProperty("status", rows > 0 ? "success" : "error");
            out.addProperty("message", rows > 0 ? "Profile updated" : "User not found");
        } catch (Exception e) {
            out.addProperty("status", "error");
            out.addProperty("message", e.getMessage());
        }
        write(resp, out);
    }

    // تغيير كلمة المرور + تعديل البيانات بـ POST للتجربة
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("/api/user/profile".equals(req.getServletPath())) {
            doPut(req, resp);
            return;
        }
        JsonObject out = new JsonObject();
        try (Connection con = DBConnection.getConnection()) {
            JsonObject body = readBody(req);
            int userId = body.get("userId").getAsInt();
            String oldPass = body.get("oldPassword").getAsString();
            String newPass = body.get("newPassword").getAsString();

            PreparedStatement ps = con.prepareStatement(
                "SELECT PasswordHash FROM Users WHERE UserID=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                out.addProperty("status", "error");
                out.addProperty("message", "User not found");
                write(resp, out);
                return;
            }

            String stored = rs.getString("PasswordHash");
            String newStored;
            if (stored.equals(oldPass)) newStored = newPass;
            else if (stored.equalsIgnoreCase(sha256Hex(oldPass))) newStored = sha256Hex(newPass);
            else if (stored.equals(sha256Base64(oldPass))) newStored = sha256Base64(newPass);
            else {
                out.addProperty("status", "error");
                out.addProperty("message", "Old password is incorrect");
                write(resp, out);
                return;
            }

            PreparedStatement up = con.prepareStatement(
                "UPDATE Users SET PasswordHash=? WHERE UserID=?");
            up.setString(1, newStored);
            up.setInt(2, userId);
            up.executeUpdate();

            out.addProperty("status", "success");
            out.addProperty("message", "Password changed");
        } catch (Exception e) {
            out.addProperty("status", "error");
            out.addProperty("message", e.getMessage());
        }
        write(resp, out);
    }
}