package dao;

import config.DBConnection;
import interfaces.CrudRepository;
import interfaces.Searchable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

public class PembayaranDAO implements CrudRepository<Pembayaran, String>, Searchable<Pembayaran> {

    @Override
    public int create(Pembayaran p) {
        String sql = "INSERT INTO PEMBAYARAN (IDPembayaran, IDPesanan, JenisPembayaran, JenisDiskon, "
                   + "NominalDiskon, TotalPembayaran) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, p.getIdPembayaran());
            stmt.setString(2, p.getIdPesanan());
            stmt.setString(3, p.getJenisPembayaran());
            stmt.setString(4, p.getJenisDiskon());
            stmt.setBigDecimal(5, p.getNominalDiskon());
            stmt.setBigDecimal(6, p.getTotalPembayaran());
            stmt.executeUpdate();
            return 1;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return -2; // ID duplikat / IDPesanan sudah punya pembayaran (UNIQUE) / FK tidak valid
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    @Override
    public int update(Pembayaran p) {
        String sql = "UPDATE PEMBAYARAN SET IDPesanan=?, JenisPembayaran=?, JenisDiskon=?, "
                   + "NominalDiskon=?, TotalPembayaran=? WHERE IDPembayaran=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, p.getIdPesanan());
            stmt.setString(2, p.getJenisPembayaran());
            stmt.setString(3, p.getJenisDiskon());
            stmt.setBigDecimal(4, p.getNominalDiskon());
            stmt.setBigDecimal(5, p.getTotalPembayaran());
            stmt.setString(6, p.getIdPembayaran());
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
        String sql = "DELETE FROM PEMBAYARAN WHERE IDPembayaran=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
            return 1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public List<Pembayaran> getAll() {
        return query("SELECT * FROM PEMBAYARAN ORDER BY IDPembayaran", null);
    }

    @Override
    public List<Pembayaran> search(String keyword) {
        return query("SELECT * FROM PEMBAYARAN WHERE IDPembayaran LIKE ? OR IDPesanan LIKE ? "
                + "OR JenisPembayaran LIKE ? ORDER BY IDPembayaran", "%" + keyword + "%");
    }

    /** Subtotal pesanan = SUM(Kuantitas * HargaSatuan) dari DETAIL_PESANAN; null jika belum ada detail. */
    public BigDecimal hitungSubtotal(String idPesanan) {
        String sql = "SELECT SUM(Kuantitas * HargaSatuan) FROM DETAIL_PESANAN WHERE IDPesanan=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, idPesanan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    /** Ringkasan agregat: {jumlah transaksi, total pendapatan, rata-rata}. */
    public Object[] getRingkasan() {
        String sql = "SELECT COUNT(*), COALESCE(SUM(TotalPembayaran),0), COALESCE(AVG(TotalPembayaran),0) "
                   + "FROM PEMBAYARAN";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return new Object[]{rs.getInt(1), rs.getBigDecimal(2), rs.getBigDecimal(3)};
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return new Object[]{0, BigDecimal.ZERO, BigDecimal.ZERO};
    }

    private List<Pembayaran> query(String sql, String pattern) {
        List<Pembayaran> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            if (pattern != null) {
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Pembayaran(
                            rs.getString("IDPembayaran"),
                            rs.getString("IDPesanan"),
                            rs.getString("JenisPembayaran"),
                            rs.getString("JenisDiskon"),
                            rs.getBigDecimal("NominalDiskon"),
                            rs.getBigDecimal("TotalPembayaran")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
