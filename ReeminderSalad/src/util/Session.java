package util;

/** Menyimpan pengguna yang sedang login selama aplikasi berjalan. */
public final class Session {

    private static String username = "";
    private static String idStaff = "";
    private static String namaStaff = "";

    private Session() {}

    public static void start(String user, String id, String nama) {
        username = user;
        idStaff = id;
        namaStaff = nama;
    }

    public static void clear() {
        start("", "", "");
    }

    public static String getUsername() { return username; }
    public static String getIdStaff() { return idStaff; }
    public static String getNamaStaff() { return namaStaff; }
}
