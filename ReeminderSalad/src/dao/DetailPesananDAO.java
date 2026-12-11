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
import model.DetailPesanan;

/** Primary key gabungan (IDPesanan, KodeMenu): ID untuk delete = new String[]{idPesanan, kodeMenu}. */
public class DetailPesananDAO implements CrudRepository<DetailPesanan, String[]>, Searchable<DetailPesanan> {

    private static final String SELECT_JOIN =
            "SELECT d.IDPesanan, d.KodeMenu, m.NamaMenu, d.Kuantitas, d.HargaSatuan "
          + "FROM DETAIL_PESANAN d "
          + "INNER JOIN MENU m ON m.KodeMenu = d.KodeMenu ";

    @Override
    public int create(DetailPesanan d) {
        String sql = "INSERT INTO DETAIL_PESANAN (IDPesanan, KodeMenu, Kuantitas, HargaSatuan) VALUES (?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, d.getIdPesanan());
            stmt.setString(2, d.getKodeMenu());
            stmt.setInt(3, d.getKuantitas());
            stmt.setBigDecimal(4, d.getHargaSatuan());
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
    public int update(DetailPesanan d) {
        String sql = "UPDATE DETAIL_PESANAN SET Kuantitas=?, HargaSatuan=? WHERE IDPesanan=? AND KodeMenu=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setInt(1, d.getKuantitas());
            stmt.setBigDecimal(2, d.getHargaSatuan());
            stmt.setString(3, d.getIdPesanan());
            stmt.setString(4, d.getKodeMenu());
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
    public int delete(String[] id) {
        String sql = "DELETE FROM DETAIL_PESANAN WHERE IDPesanan=? AND KodeMenu=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, id[0]);
            stmt.setString(2, id[1]);
            stmt.executeUpdate();
            return 1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public List<DetailPesanan> getAll() {
        return query(SELECT_JOIN + "ORDER BY d.IDPesanan, d.KodeMenu", null);
    }

    @Override
    public List<DetailPesanan> search(String keyword) {
        return query(SELECT_JOIN
                + "WHERE d.IDPesanan LIKE ? OR d.KodeMenu LIKE ? OR m.NamaMenu LIKE ? "
                + "ORDER BY d.IDPesanan, d.KodeMenu", "%" + keyword + "%");
    }

    /** Query analitis: menu terlaris. Baris: {KodeMenu, NamaMenu, TotalTerjual}. */
    public List<Object[]> getMenuTerlaris() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT m.KodeMenu, m.NamaMenu, COALESCE(SUM(d.Kuantitas), 0) AS TotalTerjual "
                   + "FROM MENU m "
                   + "LEFT JOIN DETAIL_PESANAN d ON d.KodeMenu = m.KodeMenu "
                   + "GROUP BY m.KodeMenu, m.NamaMenu "
                   + "ORDER BY TotalTerjual DESC, m.KodeMenu";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("KodeMenu"), rs.getString("NamaMenu"),
                        rs.getInt("TotalTerjual")});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    private List<DetailPesanan> query(String sql, String pattern) {
        List<DetailPesanan> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            if (pattern != null) {
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new DetailPesanan(
                            rs.getString("IDPesanan"),
                            rs.getString("KodeMenu"),
                            rs.getInt("Kuantitas"),
                            rs.getBigDecimal("HargaSatuan"),
                            rs.getString("NamaMenu")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
