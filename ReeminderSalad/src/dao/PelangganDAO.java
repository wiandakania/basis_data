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
import model.Pelanggan;

/** Return create/update/delete: 1 = berhasil, 0 = gagal, -2 = melanggar constraint (duplikat / FK). */
public class PelangganDAO implements CrudRepository<Pelanggan, String>, Searchable<Pelanggan> {

    @Override
    public int create(Pelanggan p) {
        String sql = "INSERT INTO PELANGGAN (IDPelanggan, NamaPelanggan, StatusMember) VALUES (?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, p.getIdPelanggan());
            stmt.setString(2, p.getNamaPelanggan());
            stmt.setString(3, p.getStatusMember());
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
    public int update(Pelanggan p) {
        String sql = "UPDATE PELANGGAN SET NamaPelanggan=?, StatusMember=? WHERE IDPelanggan=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, p.getNamaPelanggan());
            stmt.setString(2, p.getStatusMember());
            stmt.setString(3, p.getIdPelanggan());
            stmt.executeUpdate();
            return 1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    @Override
    public int delete(String id) {
        String sql = "DELETE FROM PELANGGAN WHERE IDPelanggan=?";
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

    public List<Pelanggan> getAll() {
        return query("SELECT * FROM PELANGGAN ORDER BY IDPelanggan", null);
    }

    @Override
    public List<Pelanggan> search(String keyword) {
        return query("SELECT * FROM PELANGGAN WHERE IDPelanggan LIKE ? OR NamaPelanggan LIKE ? "
                + "OR StatusMember LIKE ? ORDER BY IDPelanggan", "%" + keyword + "%");
    }

    private List<Pelanggan> query(String sql, String pattern) {
        List<Pelanggan> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            if (pattern != null) {
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Pelanggan(rs.getString("IDPelanggan"),
                            rs.getString("NamaPelanggan"), rs.getString("StatusMember")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
