package view;

import controller.DetailPesananController;
import controller.MenuController;
import controller.PesananController;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.DetailPesanan;
import model.Menu;
import model.Pesanan;
import util.FormatUtil;
import util.ValidationUtil;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Tabel DETAIL_PESANAN (primary key gabungan IDPesanan + KodeMenu). */
public class DetailPesananView extends CrudView {

    private final DetailPesananController ctl = new DetailPesananController();
    private final PesananController pesananCtl = new PesananController();
    private final MenuController menuCtl = new MenuController();

    private final JComboBox<String> cbPesanan = new JComboBox<>();
    private final JComboBox<String> cbMenu = new JComboBox<>();
    private final JTextField tfKuantitas = new JTextField(8);
    private final JTextField tfHarga = new JTextField(12);
    private final JTextField tfTotal = new JTextField(12);
    

    public DetailPesananView() {
       super("Data Detail Pesanan", "Tabel DETAIL_PESANAN - relasi ke PESANAN dan MENU",
            "ID Pesanan / Kode / Nama Menu",
            "ID Pesanan", "Kode Menu", "Nama Menu", "Kuantitas", "Harga Satuan", "Subtotal");

    addField("Pesanan", cbPesanan);
    addField("Menu", cbMenu);
    addField("Kuantitas", tfKuantitas);
    addField("Harga Satuan", tfHarga);
    addField("Total Harga", tfTotal);

    aktifkanHitungOtomatis();
    loadCombos();
    finish();
    }

    private void loadCombos() {
        List<String> ps = new ArrayList<>();
        for (Pesanan p : pesananCtl.getAll()) ps.add(p.getIdPesanan() + " - " + p.getNamaPelanggan());
        UI.fill(cbPesanan, ps);

        List<String> mn = new ArrayList<>();
        for (Menu m : menuCtl.getAll()) mn.add(m.getKodeMenu() + " - " + m.getNamaMenu());
        UI.fill(cbMenu, mn);
    }

    private List<Object[]> rows(List<DetailPesanan> list) {
        List<Object[]> r = new ArrayList<>();
        for (DetailPesanan d : list) {
            BigDecimal subtotal = d.getHargaSatuan().multiply(BigDecimal.valueOf(d.getKuantitas()));
            r.add(new Object[]{d.getIdPesanan(), d.getKodeMenu(), d.getNamaMenu(),
                d.getKuantitas(), d.getHargaSatuan().toPlainString(), FormatUtil.rupiah(subtotal)});
        }
        return r;
    }
    
    private void hitungTotal() {
    try {
        int qty = Integer.parseInt(tfKuantitas.getText().trim());

        BigDecimal harga = new BigDecimal(tfHarga.getText().trim());

        BigDecimal total = harga.multiply(BigDecimal.valueOf(qty));

        tfTotal.setText(FormatUtil.rupiah(total));

    } catch (NumberFormatException e) {
        tfTotal.setText("");
    }
}

    @Override protected List<Object[]> fetchAll() { return rows(ctl.getAll()); }

    @Override protected List<Object[]> fetchSearch(String k) { return rows(ctl.search(k)); }

    private DetailPesanan read() {
        return new DetailPesanan(UI.idOf(cbPesanan), UI.idOf(cbMenu),
                ValidationUtil.parseInt(tfKuantitas.getText()),
                ValidationUtil.parseDecimal(tfHarga.getText()));
    }

    @Override protected void onCreate() {
        report(ctl.create(read()), "Data berhasil disimpan",
                "Pesanan dan Menu wajib dipilih",
                "Kuantitas harus bilangan bulat > 0 dan Harga Satuan harus angka >= 0",
                "Menu tersebut sudah ada pada pesanan ini");
    }

    @Override protected void onUpdate() {
        if (!requireSelection()) return;
        report(ctl.update(read()), "Data berhasil diubah", "Pesanan dan Menu wajib dipilih",
                "Kuantitas harus bilangan bulat > 0 dan Harga Satuan harus angka >= 0", "Update gagal");
    }

    @Override protected void onDelete() {
        if (!requireSelection()
                || !confirmDelete("menu " + UI.idOf(cbMenu) + " dari pesanan " + UI.idOf(cbPesanan))) return;
        report(ctl.delete(UI.idOf(cbPesanan), UI.idOf(cbMenu)), "Data berhasil dihapus",
                "Pilih data terlebih dahulu", "Data tidak valid", "Hapus gagal");
    }

    @Override protected void onRowSelected(int r) {
        UI.select(cbPesanan, cell(r, 0));
        UI.select(cbMenu, cell(r, 1));
        cbPesanan.setEnabled(false); // primary key gabungan tidak boleh diubah
        cbMenu.setEnabled(false);
        tfKuantitas.setText(cell(r, 3));
        tfHarga.setText(cell(r, 4));
    }

    @Override protected void resetForm() {
        cbPesanan.setEnabled(true);
        cbMenu.setEnabled(true);
        loadCombos();
        tfKuantitas.setText("");
        tfHarga.setText("");
    }
    private void aktifkanHitungOtomatis() {

    DocumentListener listener = new DocumentListener() {

        @Override
        public void insertUpdate(DocumentEvent e) {
            hitungTotal();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            hitungTotal();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            hitungTotal();
        }
    };

    tfKuantitas.getDocument().addDocumentListener(listener);
    tfHarga.getDocument().addDocumentListener(listener);
}
}