package dao;

import config.DBConnection;
import interfaces.CrudRepository;
import interfaces.Searchable;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Pesanan;

public class PesananDAO implements CrudRepository<Pesanan, String>, Searchable<Pesanan> {

    private static final String SELECT_JOIN =
            "SELECT p.IDPesanan, p.Tanggal, p.IDPelanggan, pl.NamaPelanggan, p.IDStaff, s.NamaStaff "
          + "FROM PESANAN p "
          + "INNER JOIN PELANGGAN pl ON pl.IDPelanggan = p.IDPelanggan "
          + "INNER JOIN STAFF s ON s.IDStaff = p.IDStaff ";

    @Override
    public int create(Pesanan p) {
        String sql = "INSERT INTO PESANAN (IDPesanan, Tanggal, IDPelanggan, IDStaff) VALUES (?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, p.getIdPesanan());
            stmt.setDate(2, Date.valueOf(p.getTanggal()));
            stmt.setString(3, p.getIdPelanggan());
            stmt.setString(4, p.getIdStaff());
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
    public int update(Pesanan p) {
        String sql = "UPDATE PESANAN SET Tanggal=?, IDPelanggan=?, IDStaff=? WHERE IDPesanan=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(p.getTanggal()));
            stmt.setString(2, p.getIdPelanggan());
            stmt.setString(3, p.getIdStaff());
            stmt.setString(4, p.getIdPesanan());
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
    public int delete(String id) {
        String sql = "DELETE FROM PESANAN WHERE IDPesanan=?";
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

    public List<Pesanan> getAll() {
        return query(SELECT_JOIN + "ORDER BY p.IDPesanan", null);
    }

    @Override
    public List<Pesanan> search(String keyword) {
        return query(SELECT_JOIN
                + "WHERE p.IDPesanan LIKE ? OR pl.NamaPelanggan LIKE ? OR s.NamaStaff LIKE ? "
                + "ORDER BY p.IDPesanan", "%" + keyword + "%");
    }

    private List<Pesanan> query(String sql, String pattern) {
        List<Pesanan> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            if (pattern != null) {
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Pesanan(
                            rs.getString("IDPesanan"),
                            rs.getDate("Tanggal").toLocalDate(),
                            rs.getString("IDPelanggan"),
                            rs.getString("IDStaff"),
                            rs.getString("NamaPelanggan"),
                            rs.getString("NamaStaff")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
