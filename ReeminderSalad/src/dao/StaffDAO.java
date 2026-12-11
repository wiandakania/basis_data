package dao;

import config.DBConnection;
import interfaces.CrudRepository;
import interfaces.Searchable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Staff;

public class StaffDAO implements CrudRepository<Staff, String>, Searchable<Staff> {

    @Override
    public int create(Staff s) {
        String sql = "INSERT INTO STAFF (IDStaff, NamaStaff) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, s.getIdStaff());
            stmt.setString(2, s.getNamaStaff());
            stmt.executeUpdate();
            return 1;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return -2;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    @Override
    public int update(Staff s) {
        String sql = "UPDATE STAFF SET NamaStaff=? WHERE IDStaff=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, s.getNamaStaff());
            stmt.setString(2, s.getIdStaff());
            stmt.executeUpdate();
            return 1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    @Override
    public int delete(String id) {
        String sql = "DELETE FROM STAFF WHERE IDStaff=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
            return 1;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return -2;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public List<Staff> getAll() {
        return query("SELECT * FROM STAFF ORDER BY IDStaff", null);
    }

    @Override
    public List<Staff> search(String keyword) {
        return query("SELECT * FROM STAFF WHERE IDStaff LIKE ? OR NamaStaff LIKE ? ORDER BY IDStaff",
                "%" + keyword + "%");
    }

    private List<Staff> query(String sql, String pattern) {
        List<Staff> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            if (pattern != null) {
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Staff(rs.getString("IDStaff"), rs.getString("NamaStaff")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
