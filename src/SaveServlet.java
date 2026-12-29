import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/saved")
public class SaveServlet extends HttpServlet {

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"not_logged_in\"}");
            return;
        }

        int userId = Integer.parseInt(session.getAttribute("userId").toString());
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        String sqlCourses =
            "SELECT c.id, c.category AS tag, c.title, c.description, c.course_link AS link, 'course' AS item_type " +
            "FROM saved_items s JOIN courses c ON s.item_id = c.id " +
            "WHERE s.user_id = ? AND s.item_type = 'course'";

        String sqlJobs =
            "SELECT j.id, j.job_type AS tag, j.title, j.description, j.apply_link AS link, 'job' AS item_type " +
            "FROM saved_items s JOIN jobs j ON s.item_id = j.id " +
            "WHERE s.user_id = ? AND s.item_type = 'job'";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlCourses)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append("{")
                            .append("\"item_type\":\"course\",")
                            .append("\"id\":").append(rs.getInt("id")).append(",")
                            .append("\"tag\":\"").append(esc(rs.getString("tag"))).append("\",")
                            .append("\"title\":\"").append(esc(rs.getString("title"))).append("\",")
                            .append("\"description\":\"").append(esc(rs.getString("description"))).append("\",")
                            .append("\"link\":\"").append(esc(rs.getString("link"))).append("\"")
                            .append("}");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlJobs)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append("{")
                            .append("\"item_type\":\"job\",")
                            .append("\"id\":").append(rs.getInt("id")).append(",")
                            .append("\"tag\":\"").append(esc(rs.getString("tag"))).append("\",")
                            .append("\"title\":\"").append(esc(rs.getString("title"))).append("\",")
                            .append("\"description\":\"").append(esc(rs.getString("description"))).append("\",")
                            .append("\"link\":\"").append(esc(rs.getString("link"))).append("\"")
                            .append("}");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        json.append("]");
        response.getWriter().write(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"not_logged_in\"}");
            return;
        }

        int userId = Integer.parseInt(session.getAttribute("userId").toString());
        String itemType = request.getParameter("item_type");
        int itemId = Integer.parseInt(request.getParameter("item_id"));
        String action = request.getParameter("action");

        try (Connection conn = DBConnection.getConnection()) {
            if ("remove".equals(action)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM saved_items WHERE user_id = ? AND item_type = ? AND item_id = ?")) {
                    ps.setInt(1, userId);
                    ps.setString(2, itemType);
                    ps.setInt(3, itemId);
                    ps.executeUpdate();
                }
                response.getWriter().write("{\"status\":\"removed\"}");
            } else {
                try (PreparedStatement check = conn.prepareStatement(
                        "SELECT id FROM saved_items WHERE user_id = ? AND item_type = ? AND item_id = ?")) {
                    check.setInt(1, userId);
                    check.setString(2, itemType);
                    check.setInt(3, itemId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            try (PreparedStatement ins = conn.prepareStatement(
                                    "INSERT INTO saved_items (user_id, item_type, item_id) VALUES (?, ?, ?)")) {
                                ins.setInt(1, userId);
                                ins.setString(2, itemType);
                                ins.setInt(3, itemId);
                                ins.executeUpdate();
                            }
                        }
                    }
                }
                response.getWriter().write("{\"status\":\"saved\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"db_error\"}");
        }
    }
}