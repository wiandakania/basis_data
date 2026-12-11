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
import model.Menu;

public class MenuDAO implements CrudRepository<Menu, String>, Searchable<Menu> {

    @Override
    public int create(Menu m) {
        String sql = "INSERT INTO MENU (KodeMenu, NamaMenu) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, m.getKodeMenu());
            stmt.setString(2, m.getNamaMenu());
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
    public int update(Menu m) {
        String sql = "UPDATE MENU SET NamaMenu=? WHERE KodeMenu=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, m.getNamaMenu());
            stmt.setString(2, m.getKodeMenu());
            stmt.executeUpdate();
            return 1;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    @Override
    public int delete(String kode) {
        String sql = "DELETE FROM MENU WHERE KodeMenu=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, kode);
            stmt.executeUpdate();
            return 1;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return -2;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0;
        }
    }

    public List<Menu> getAll() {
        return query("SELECT * FROM MENU ORDER BY KodeMenu", null);
    }

    @Override
    public List<Menu> search(String keyword) {
        return query("SELECT * FROM MENU WHERE KodeMenu LIKE ? OR NamaMenu LIKE ? ORDER BY KodeMenu",
                "%" + keyword + "%");
    }

    private List<Menu> query(String sql, String pattern) {
        List<Menu> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            if (pattern != null) {
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Menu(rs.getString("KodeMenu"), rs.getString("NamaMenu")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }
}
