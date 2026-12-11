package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Login staff dengan satu password bersama (tabel PENGATURAN, disimpan sebagai hash SHA-256). */
public class PenggunaDAO {

    /**
     * Login staff: username = nama atau ID staff yang ada di tabel STAFF, password = satu password
     * bersama (hash-nya di tabel PENGATURAN). Staff baru otomatis bisa login tanpa membuat akun.
     *
     * @return {username, idStaff, namaStaff} jika cocok, atau null jika salah.
     * @throws SQLException jika database/tabel tidak dapat diakses.
     */
    public String[] login(String username, String password) throws SQLException {
        String sql = "SELECT s.IDStaff, s.NamaStaff FROM STAFF s "
                + "WHERE (LOWER(s.NamaStaff) = LOWER(?) OR LOWER(s.IDStaff) = LOWER(?)) "
                + "AND EXISTS (SELECT 1 FROM PENGATURAN g "
                + "            WHERE g.Kunci = 'password_staff' AND g.Nilai = SHA2(?, 256)) "
                + "ORDER BY s.IDStaff LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, username);
            stmt.setString(3, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new String[]{username, rs.getString(1), rs.getString(2)};
                }
                return null;
            }
        }
    }
}
