package model;

/** Tabel STAFF (IDStaff, NamaStaff). */
public class Staff {
    private final String idStaff;
    private final String namaStaff;

    public Staff(String idStaff, String namaStaff) {
        this.idStaff = idStaff;
        this.namaStaff = namaStaff;
    }

    public String getIdStaff() { return idStaff; }
    public String getNamaStaff() { return namaStaff; }
}
