package model;

import java.time.LocalDate;

/** Tabel PESANAN (IDPesanan, Tanggal, IDPelanggan, IDStaff). */
public class Pesanan {
    private final String idPesanan;
    private final LocalDate tanggal;
    private final String idPelanggan;
    private final String idStaff;
    // hanya untuk tampilan (hasil JOIN), tidak disimpan ke tabel PESANAN
    private final String namaPelanggan;
    private final String namaStaff;

    public Pesanan(String idPesanan, LocalDate tanggal, String idPelanggan, String idStaff) {
        this(idPesanan, tanggal, idPelanggan, idStaff, null, null);
    }

    public Pesanan(String idPesanan, LocalDate tanggal, String idPelanggan, String idStaff,
                   String namaPelanggan, String namaStaff) {
        this.idPesanan = idPesanan;
        this.tanggal = tanggal;
        this.idPelanggan = idPelanggan;
        this.idStaff = idStaff;
        this.namaPelanggan = namaPelanggan;
        this.namaStaff = namaStaff;
    }

    public String getIdPesanan() { return idPesanan; }
    public LocalDate getTanggal() { return tanggal; }
    public String getIdPelanggan() { return idPelanggan; }
    public String getIdStaff() { return idStaff; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getNamaStaff() { return namaStaff; }
}
