package view;

import controller.PelangganController;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.Pelanggan;

/** Tabel PELANGGAN. */
public class PelangganView extends CrudView {

    private final PelangganController ctl = new PelangganController();
    private final JTextField tfId = new JTextField(14);
    private final JTextField tfNama = new JTextField(26);
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Ada", "Tidak"});

    public PelangganView() {
        super("Data Pelanggan", "Tabel PELANGGAN", "ID / Nama / Status",
                "ID Pelanggan", "Nama Pelanggan", "Status Member");
        addField("ID Pelanggan", tfId);
        addField("Nama Pelanggan", tfNama);
        addField("Status Member", cbStatus);
        finish();
    }

    private List<Object[]> rows(List<Pelanggan> list) {
        List<Object[]> r = new ArrayList<>();
        for (Pelanggan p : list) {
            r.add(new Object[]{p.getIdPelanggan(), p.getNamaPelanggan(), p.getStatusMember()});
        }
        return r;
    }

    @Override protected List<Object[]> fetchAll() { return rows(ctl.getAll()); }

    @Override protected List<Object[]> fetchSearch(String k) { return rows(ctl.search(k)); }

    private Pelanggan read() {
        return new Pelanggan(tfId.getText().trim(), tfNama.getText().trim(),
                (String) cbStatus.getSelectedItem());
    }

    @Override protected void onCreate() {
        report(ctl.create(read()), "Data berhasil disimpan",
                "ID dan Nama Pelanggan wajib diisi", "Data tidak valid",
                "ID Pelanggan sudah digunakan");
    }

    @Override protected void onUpdate() {
        if (!requireSelection()) return;
        report(ctl.update(read()), "Data berhasil diubah",
                "Nama Pelanggan wajib diisi", "Data tidak valid", "Update gagal");
    }

    @Override protected void onDelete() {
        if (!requireSelection() || !confirmDelete("pelanggan " + tfId.getText())) return;
        report(ctl.delete(tfId.getText().trim()), "Data berhasil dihapus", "Pilih data terlebih dahulu",
                "Data tidak valid",
                "Pelanggan tidak dapat dihapus karena sudah memiliki pesanan");
    }

    @Override protected void onRowSelected(int r) {
        tfId.setText(cell(r, 0));
        tfId.setEnabled(false);
        tfNama.setText(cell(r, 1));
        cbStatus.setSelectedItem(cell(r, 2));
    }

    @Override protected void resetForm() {
        tfId.setText("");
        tfId.setEnabled(true);
        tfNama.setText("");
        cbStatus.setSelectedIndex(0);
    }
}
