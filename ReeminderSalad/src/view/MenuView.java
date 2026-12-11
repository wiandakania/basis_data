package view;

import controller.MenuController;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import model.Menu;

/** Tabel MENU. */
public class MenuView extends CrudView {

    private final MenuController ctl = new MenuController();
    private final JTextField tfKode = new JTextField(14);
    private final JTextField tfNama = new JTextField(26);

    public MenuView() {
        super("Data Menu", "Tabel MENU", "Kode / Nama", "Kode Menu", "Nama Menu");
        addField("Kode Menu", tfKode);
        addField("Nama Menu", tfNama);
        finish();
    }

    private List<Object[]> rows(List<Menu> list) {
        List<Object[]> r = new ArrayList<>();
        for (Menu m : list) {
            r.add(new Object[]{m.getKodeMenu(), m.getNamaMenu()});
        }
        return r;
    }

    @Override protected List<Object[]> fetchAll() { return rows(ctl.getAll()); }

    @Override protected List<Object[]> fetchSearch(String k) { return rows(ctl.search(k)); }

    private Menu read() {
        return new Menu(tfKode.getText().trim(), tfNama.getText().trim());
    }

    @Override protected void onCreate() {
        report(ctl.create(read()), "Data berhasil disimpan",
                "Kode Menu dan Nama Menu wajib diisi", "Data tidak valid", "Kode Menu sudah digunakan");
    }

    @Override protected void onUpdate() {
        if (!requireSelection()) return;
        report(ctl.update(read()), "Data berhasil diubah",
                "Nama Menu wajib diisi", "Data tidak valid", "Update gagal");
    }

    @Override protected void onDelete() {
        if (!requireSelection() || !confirmDelete("menu " + tfKode.getText())) return;
        report(ctl.delete(tfKode.getText().trim()), "Data berhasil dihapus", "Pilih data terlebih dahulu",
                "Data tidak valid", "Menu tidak dapat dihapus karena sudah dipakai pada detail pesanan");
    }

    @Override protected void onRowSelected(int r) {
        tfKode.setText(cell(r, 0));
        tfKode.setEnabled(false);
        tfNama.setText(cell(r, 1));
    }

    @Override protected void resetForm() {
        tfKode.setText("");
        tfKode.setEnabled(true);
        tfNama.setText("");
    }
}
