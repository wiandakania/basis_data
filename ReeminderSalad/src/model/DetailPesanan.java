package model;

import java.math.BigDecimal;

/** Tabel DETAIL_PESANAN (IDPesanan, KodeMenu, Kuantitas, HargaSatuan). PK gabungan. */
public class DetailPesanan {
    private final String idPesanan;
    private final String kodeMenu;
    private final Integer kuantitas;
    private final BigDecimal hargaSatuan;
    private final String namaMenu; // hanya tampilan (hasil JOIN)

    public DetailPesanan(String idPesanan, String kodeMenu, Integer kuantitas, BigDecimal hargaSatuan) {
        this(idPesanan, kodeMenu, kuantitas, hargaSatuan, null);
    }

    public DetailPesanan(String idPesanan, String kodeMenu, Integer kuantitas,
                         BigDecimal hargaSatuan, String namaMenu) {
        this.idPesanan = idPesanan;
        this.kodeMenu = kodeMenu;
        this.kuantitas = kuantitas;
        this.hargaSatuan = hargaSatuan;
        this.namaMenu = namaMenu;
    }

    public String getIdPesanan() { return idPesanan; }
    public String getKodeMenu() { return kodeMenu; }
    public Integer getKuantitas() { return kuantitas; }
    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public String getNamaMenu() { return namaMenu; }
}
