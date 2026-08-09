package com.agenda.dao;

import com.agenda.db.DatabaseManager;
import com.agenda.model.Cita;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {
    public boolean insert(Cita cita) {
        String sql = "INSERT INTO agenda_app.citas (user_id, nombre, fecha, hora, comentarios) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cita.getUserId());
            stmt.setString(2, cita.getNombre());
            stmt.setDate(3, Date.valueOf(cita.getFecha()));
            stmt.setTime(4, Time.valueOf(cita.getHora()));
            stmt.setString(5, cita.getComentarios());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Cita cita) {
        String sql = "UPDATE agenda_app.citas SET nombre = ?, fecha = ?, hora = ?, comentarios = ? WHERE id = ? AND user_id = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cita.getNombre());
            stmt.setDate(2, Date.valueOf(cita.getFecha()));
            stmt.setTime(3, Time.valueOf(cita.getHora()));
            stmt.setString(4, cita.getComentarios());
            stmt.setInt(5, cita.getId());
            stmt.setInt(6, cita.getUserId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int citaId, int userId) {
        String sql = "DELETE FROM agenda_app.citas WHERE id = ? AND user_id = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, citaId);
            stmt.setInt(2, userId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Cita> findByUserId(int userId) {
        List<Cita> citas = new ArrayList<>();
        String sql = "SELECT * FROM agenda_app.citas WHERE user_id = ? ORDER BY fecha, hora";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cita cita = new Cita();
                    cita.setId(rs.getInt("id"));
                    cita.setUserId(rs.getInt("user_id"));
                    cita.setNombre(rs.getString("nombre"));
                    cita.setFecha(LocalDate.parse(rs.getDate("fecha").toString()));
                    cita.setHora(LocalTime.parse(rs.getTime("hora").toString()));
                    cita.setComentarios(rs.getString("comentarios"));
                    citas.add(cita);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return citas;
    }

    public Cita findById(int citaId, int userId) {
        String sql = "SELECT * FROM agenda_app.citas WHERE id = ? AND user_id = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, citaId);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Cita cita = new Cita();
                    cita.setId(rs.getInt("id"));
                    cita.setUserId(rs.getInt("user_id"));
                    cita.setNombre(rs.getString("nombre"));
                    cita.setFecha(LocalDate.parse(rs.getDate("fecha").toString()));
                    cita.setHora(LocalTime.parse(rs.getTime("hora").toString()));
                    cita.setComentarios(rs.getString("comentarios"));
                    return cita;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
