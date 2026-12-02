package dao;

import db.DataBase;
import model.Event;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDao {

    public boolean register(long userId, long eventId) {
        String sql = "INSERT INTO registrations(users_id, event_id, created_at) VALUES (?,?,?)";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, eventId);
            ps.setString(3, LocalDateTime.now().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean cancel(long userId, long eventId) {
        String sql = "DELETE FROM registrations WHERE users_id = ? AND event_id = ?";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, eventId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public int countByEvent(long eventId) {
        String sql = "SELECT COUNT(*) FROM registrations WHERE event_id = ?";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Event> findEventsByUser(long userId) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT e.* FROM events e JOIN registrations r ON e.id = r.event_id WHERE r.users_id = ?";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(new Event(rs.getLong("id"), rs.getString("title"), rs.getString("description"),
                            rs.getString("location"), LocalDateTime.parse(rs.getString("starts_at")),
                            rs.getInt("capacity"), rs.getLong("whoAuthor")));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return events;
    }

    public boolean isRegistered(long userId, long eventId) {
        String sql = "SELECT COUNT(*) FROM registrations WHERE users_id = ? AND event_id = ?";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}