package view;

import controller.StaffController;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import model.Staff;

/** Tabel STAFF. */
public class StaffView extends CrudView {

    private final StaffController ctl = new StaffController();
    private final JTextField tfId = new JTextField(14);
    private final JTextField tfNama = new JTextField(26);

    public StaffView() {
        super("Data Staff", "Tabel STAFF", "ID / Nama", "ID Staff", "Nama Staff");
        addField("ID Staff", tfId);
        addField("Nama Staff", tfNama);
        finish();
    }

    private List<Object[]> rows(List<Staff> list) {
        List<Object[]> r = new ArrayList<>();
        for (Staff s : list) {
            r.add(new Object[]{s.getIdStaff(), s.getNamaStaff()});
        }
        return r;
    }

    @Override protected List<Object[]> fetchAll() { return rows(ctl.getAll()); }

    @Override protected List<Object[]> fetchSearch(String k) { return rows(ctl.search(k)); }

    private Staff read() {
        return new Staff(tfId.getText().trim(), tfNama.getText().trim());
    }

    @Override protected void onCreate() {
        report(ctl.create(read()), "Data berhasil disimpan",
                "ID Staff dan Nama Staff wajib diisi", "Data tidak valid", "ID Staff sudah digunakan");
    }

    @Override protected void onUpdate() {
        if (!requireSelection()) return;
        report(ctl.update(read()), "Data berhasil diubah",
                "Nama Staff wajib diisi", "Data tidak valid", "Update gagal");
    }

    @Override protected void onDelete() {
        if (!requireSelection() || !confirmDelete("staff " + tfId.getText())) return;
        report(ctl.delete(tfId.getText().trim()), "Data berhasil dihapus", "Pilih data terlebih dahulu",
                "Data tidak valid", "Staff tidak dapat dihapus karena sudah menangani pesanan atau memiliki akun login");
    }

    @Override protected void onRowSelected(int r) {
        tfId.setText(cell(r, 0));
        tfId.setEnabled(false);
        tfNama.setText(cell(r, 1));
    }

    @Override protected void resetForm() {
        tfId.setText("");
        tfId.setEnabled(true);
        tfNama.setText("");
    }
}
