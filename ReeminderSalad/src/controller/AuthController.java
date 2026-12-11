package controller;

import dao.PenggunaDAO;
import java.sql.SQLException;
import util.Session;
import util.ValidationUtil;

public class AuthController {

    public static final int OK = 1;
    public static final int KOSONG = -1;
    public static final int SALAH = -2;
    public static final int ERROR_DB = 0;

    private final PenggunaDAO dao = new PenggunaDAO();

    /** Memeriksa login; jika cocok, sesi pengguna disimpan di {@link Session}. */
    public int login(String username, String password) {
        if (ValidationUtil.isNullOrEmpty(username) || ValidationUtil.isNullOrEmpty(password)) return KOSONG;
        try {
            String[] r = dao.login(username.trim(), password);
            if (r == null) return SALAH;
            Session.start(r[0], r[1], r[2]);
            return OK;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return ERROR_DB;
        }
    }
}
