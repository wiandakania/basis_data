package model;

import java.math.BigDecimal;

/** Tabel PEMBAYARAN (IDPembayaran, IDPesanan, JenisPembayaran, JenisDiskon, NominalDiskon, TotalPembayaran). */
public class Pembayaran {
    private final String idPembayaran;
    private final String idPesanan;
    private final String jenisPembayaran;
    private final String jenisDiskon;
    private final BigDecimal nominalDiskon;
    private final BigDecimal totalPembayaran;

    public Pembayaran(String idPembayaran, String idPesanan, String jenisPembayaran,
                      String jenisDiskon, BigDecimal nominalDiskon, BigDecimal totalPembayaran) {
        this.idPembayaran = idPembayaran;
        this.idPesanan = idPesanan;
        this.jenisPembayaran = jenisPembayaran;
        this.jenisDiskon = jenisDiskon;
        this.nominalDiskon = nominalDiskon;
        this.totalPembayaran = totalPembayaran;
    }

    public String getIdPembayaran() { return idPembayaran; }
    public String getIdPesanan() { return idPesanan; }
    public String getJenisPembayaran() { return jenisPembayaran; }
    public String getJenisDiskon() { return jenisDiskon; }
    public BigDecimal getNominalDiskon() { return nominalDiskon; }
    public BigDecimal getTotalPembayaran() { return totalPembayaran; }
}
