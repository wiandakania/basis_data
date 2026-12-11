package view;

import controller.PelangganController;
import controller.PesananController;
import controller.StaffController;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.Pelanggan;
import model.Pesanan;
import model.Staff;
import util.ValidationUtil;

/** Tabel PESANAN (foreign key ke PELANGGAN dan STAFF dipilih lewat ComboBox). */
public class PesananView extends CrudView {

    private final PesananController ctl = new PesananController();
    private final PelangganController pelangganCtl = new PelangganController();
    private final StaffController staffCtl = new StaffController();

    private final JTextField tfId = new JTextField(14);
    private final JTextField tfTanggal = new JTextField(14);
    private final JComboBox<String> cbPelanggan = new JComboBox<>();
    private final JComboBox<String> cbStaff = new JComboBox<>();

    public PesananView() {
        super("Data Pesanan", "Tabel PESANAN - relasi ke PELANGGAN dan STAFF",
                "ID / Pelanggan / Staff",
                "ID Pesanan", "Tanggal", "ID Pelanggan", "Nama Pelanggan", "ID Staff", "Nama Staff");
        addField("ID Pesanan", tfId);
        addField("Tanggal (yyyy-MM-dd)", tfTanggal);
        addField("Pelanggan", cbPelanggan);
        addField("Staff", cbStaff);
        loadCombos();
        finish();
    }

    private void loadCombos() {
        List<String> pel = new ArrayList<>();
        for (Pelanggan p : pelangganCtl.getAll()) pel.add(p.getIdPelanggan() + " - " + p.getNamaPelanggan());
        UI.fill(cbPelanggan, pel);

        List<String> stf = new ArrayList<>();
        for (Staff s : staffCtl.getAll()) stf.add(s.getIdStaff() + " - " + s.getNamaStaff());
        UI.fill(cbStaff, stf);
    }

    private List<Object[]> rows(List<Pesanan> list) {
        List<Object[]> r = new ArrayList<>();
        for (Pesanan p : list) {
            r.add(new Object[]{p.getIdPesanan(), p.getTanggal().toString(), p.getIdPelanggan(),
                p.getNamaPelanggan(), p.getIdStaff(), p.getNamaStaff()});
        }
        return r;
    }

    @Override protected List<Object[]> fetchAll() { return rows(ctl.getAll()); }

    @Override protected List<Object[]> fetchSearch(String k) { return rows(ctl.search(k)); }

    private Pesanan read() {
        LocalDate tgl = ValidationUtil.parseDate(tfTanggal.getText());
        return new Pesanan(tfId.getText().trim(), tgl, UI.idOf(cbPelanggan), UI.idOf(cbStaff));
    }

    @Override protected void onCreate() {
        report(ctl.create(read()), "Data berhasil disimpan",
                "ID Pesanan, Pelanggan, dan Staff wajib diisi",
                "Tanggal harus diisi dengan format yyyy-MM-dd (contoh 2026-10-28)",
                "ID Pesanan sudah digunakan");
    }

    @Override protected void onUpdate() {
        if (!requireSelection()) return;
        report(ctl.update(read()), "Data berhasil diubah",
                "Pelanggan dan Staff wajib diisi",
                "Tanggal harus diisi dengan format yyyy-MM-dd", "Update gagal");
    }

    @Override protected void onDelete() {
        if (!requireSelection() || !confirmDelete("pesanan " + tfId.getText())) return;
        report(ctl.delete(tfId.getText().trim()), "Data berhasil dihapus", "Pilih data terlebih dahulu",
                "Data tidak valid",
                "Pesanan tidak dapat dihapus karena masih memiliki detail pesanan atau pembayaran");
    }

    @Override protected void onRowSelected(int r) {
        tfId.setText(cell(r, 0));
        tfId.setEnabled(false);
        tfTanggal.setText(cell(r, 1));
        UI.select(cbPelanggan, cell(r, 2));
        UI.select(cbStaff, cell(r, 4));
    }

    @Override protected void resetForm() {
        tfId.setText("");
        tfId.setEnabled(true);
        tfTanggal.setText("");
        loadCombos();
    }
}
