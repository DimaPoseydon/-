package dao;

import db.DataBase;
import model.Event;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventDao {

    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY starts_at";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) events.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return events;
    }

    public List<Event> findByFilter(String keyword, String location) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events WHERE title LIKE ? AND location LIKE ? ORDER BY starts_at";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (keyword == null ? "" : keyword) + "%");
            ps.setString(2, "%" + (location == null ? "" : location) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) events.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return events;
    }

    public boolean save(Event event) {
        String sql = "INSERT INTO events(title, description, location, starts_at, capacity, whoAuthor) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, event.title());
            ps.setString(2, event.description());
            ps.setString(3, event.location());
            ps.setString(4, event.startsAt().toString());
            ps.setInt(5, event.capacity());
            ps.setLong(6, event.whoAuthor());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(long id) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection conn = DataBase.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        return new Event(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("location"),
                LocalDateTime.parse(rs.getString("starts_at")),
                rs.getInt("capacity"),
                rs.getLong("whoAuthor")
        );
    }
}