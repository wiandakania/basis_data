package view;

import controller.PembayaranController;
import controller.PesananController;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Pembayaran;
import model.Pesanan;
import util.ValidationUtil;

/** Tabel PEMBAYARAN (IDPesanan bersifat UNIQUE: satu pesanan satu pembayaran). */
public class PembayaranView extends CrudView {

    private final PembayaranController ctl = new PembayaranController();
    private final PesananController pesananCtl = new PesananController();

    private final JTextField tfId = new JTextField(14);
    private final JComboBox<String> cbPesanan = new JComboBox<>();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Tunai", "Transfer"});
    private final JTextField tfJenisDiskon = new JTextField("Tidak Ada", 18);
    private final JTextField tfPersen = new JTextField("", 6);
    private final JTextField tfNominal = new JTextField("0", 12);
    private final JTextField tfTotal = new JTextField(12);

    public PembayaranView() {
        super("Data Pembayaran", "Tabel PEMBAYARAN - relasi 1:1 ke PESANAN",
                "ID Pembayaran / ID Pesanan / Jenis",
                "ID Pembayaran", "ID Pesanan", "Jenis Pembayaran", "Jenis Diskon",
                "Nominal Diskon", "Total Pembayaran");

        JButton btnHitung = UI.button("Hitung Total", UI.PURPLE);
        btnHitung.setPreferredSize(new java.awt.Dimension(120, 26));
        btnHitung.addActionListener(e -> hitungTotal());
        JPanel totalRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        totalRow.setOpaque(false);
        UI.styleInput(tfTotal);
        tfTotal.setPreferredSize(new java.awt.Dimension(150, 32));
        btnHitung.setPreferredSize(new java.awt.Dimension(120, 32));
        totalRow.add(tfTotal);
        totalRow.add(btnHitung);

        addField("ID Pembayaran", tfId);
        addField("Pesanan", cbPesanan);
        addField("Jenis Pembayaran", cbJenis);
        addField("Jenis Diskon", tfJenisDiskon);
        addField("Diskon (%) - opsional, isi lalu klik Hitung Total", tfPersen);
        addField("Nominal Diskon (Rp)", tfNominal);
        addField("Total Pembayaran", totalRow);
        loadCombos();
        finish();
    }

    private void loadCombos() {
        List<String> ps = new ArrayList<>();
        for (Pesanan p : pesananCtl.getAll()) ps.add(p.getIdPesanan() + " - " + p.getNamaPelanggan());
        UI.fill(cbPesanan, ps);
    }

    /**
     * Subtotal = SUM(Kuantitas x HargaSatuan). Jika Diskon (%) diisi, Nominal Diskon = subtotal x persen / 100
     * (contoh: 27.000 diskon 10% = 2.700). Total = subtotal - Nominal Diskon.
     */
    private void hitungTotal() {
        BigDecimal subtotal = ctl.hitungSubtotal(UI.idOf(cbPesanan));
        if (subtotal == null || subtotal.signum() == 0) {
            info("Pesanan ini belum memiliki detail pesanan");
            return;
        }
        BigDecimal diskon;
        if (!ValidationUtil.isNullOrEmpty(tfPersen.getText())) {
            BigDecimal persen = ValidationUtil.parseDecimal(tfPersen.getText().replace("%", "").trim());
            if (persen == null || persen.signum() < 0 || persen.compareTo(new BigDecimal(100)) > 0) {
                info("Diskon (%) harus angka antara 0 dan 100");
                return;
            }
            diskon = subtotal.multiply(persen).divide(new BigDecimal(100), 2, java.math.RoundingMode.HALF_UP);
            tfNominal.setText(diskon.toPlainString());
        } else {
            diskon = ValidationUtil.parseDecimal(tfNominal.getText());
            if (diskon == null) diskon = BigDecimal.ZERO;
        }
        if (diskon.compareTo(subtotal) > 0) {
            info("Diskon tidak boleh melebihi total pesanan (" + subtotal.toPlainString() + ")");
            return;
        }
        tfTotal.setText(subtotal.subtract(diskon).toPlainString());
    }

    private List<Object[]> rows(List<Pembayaran> list) {
        List<Object[]> r = new ArrayList<>();
        for (Pembayaran p : list) {
            r.add(new Object[]{p.getIdPembayaran(), p.getIdPesanan(), p.getJenisPembayaran(),
                p.getJenisDiskon(), p.getNominalDiskon().toPlainString(),
                p.getTotalPembayaran().toPlainString()});
        }
        return r;
    }

    @Override protected List<Object[]> fetchAll() { return rows(ctl.getAll()); }

    @Override protected List<Object[]> fetchSearch(String k) { return rows(ctl.search(k)); }

    private Pembayaran read() {
        return new Pembayaran(tfId.getText().trim(), UI.idOf(cbPesanan),
                (String) cbJenis.getSelectedItem(), tfJenisDiskon.getText().trim(),
                ValidationUtil.parseDecimal(tfNominal.getText()),
                ValidationUtil.parseDecimal(tfTotal.getText()));
    }

    @Override protected void onCreate() {
        report(ctl.create(read()), "Data berhasil disimpan",
                "ID Pembayaran, Pesanan, dan Jenis Diskon wajib diisi",
                "Nominal Diskon dan Total Pembayaran harus angka >= 0",
                "ID Pembayaran sudah digunakan atau pesanan ini sudah memiliki pembayaran");
    }

    @Override protected void onUpdate() {
        if (!requireSelection()) return;
        report(ctl.update(read()), "Data berhasil diubah",
                "Pesanan dan Jenis Diskon wajib diisi",
                "Nominal Diskon dan Total Pembayaran harus angka >= 0",
                "Pesanan tersebut sudah memiliki pembayaran lain");
    }

    @Override protected void onDelete() {
        if (!requireSelection() || !confirmDelete("pembayaran " + tfId.getText())) return;
        report(ctl.delete(tfId.getText().trim()), "Data berhasil dihapus", "Pilih data terlebih dahulu",
                "Data tidak valid", "Hapus gagal");
    }

    @Override protected void onRowSelected(int r) {
        tfId.setText(cell(r, 0));
        tfId.setEnabled(false);
        UI.select(cbPesanan, cell(r, 1));
        cbJenis.setSelectedItem(cell(r, 2));
        tfJenisDiskon.setText(cell(r, 3));
        tfPersen.setText("");
        tfNominal.setText(cell(r, 4));
        tfTotal.setText(cell(r, 5));
    }

    @Override protected void resetForm() {
        tfId.setText("");
        tfId.setEnabled(true);
        loadCombos();
        cbJenis.setSelectedIndex(0);
        tfJenisDiskon.setText("Tidak Ada");
        tfPersen.setText("");
        tfNominal.setText("0");
        tfTotal.setText("");
    }
}
