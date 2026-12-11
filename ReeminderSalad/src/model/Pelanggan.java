package model;

/** Tabel PELANGGAN (IDPelanggan, NamaPelanggan, StatusMember). */
public class Pelanggan {
    private final String idPelanggan;
    private final String namaPelanggan;
    private final String statusMember;

    public Pelanggan(String idPelanggan, String namaPelanggan, String statusMember) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.statusMember = statusMember;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getStatusMember() { return statusMember; }
}
