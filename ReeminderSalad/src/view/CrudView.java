package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Kerangka form CRUD (tabel + form + tombol Create/Update/Delete/Clear + pencarian).
 * Setiap tabel database punya satu View turunan yang hanya mengisi field dan aksinya.
 */
abstract class CrudView extends JFrame {

    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JTextField tfCari = new JTextField(18);
    protected final JPanel form = new JPanel(new GridBagLayout());
    /** true jika sebuah baris tabel sedang dipilih (mode ubah/hapus). */
    protected boolean selected = false;

    private final GridBagConstraints gc = new GridBagConstraints();
    private final String searchHint;
    private int row = 0;

    protected CrudView(String title, String subtitle, String searchHint, String... columns) {
        this.searchHint = searchHint;
        model = UI.readOnlyModel(columns);
        table = UI.table(model);

        setTitle(title);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(UI.header(title, subtitle), BorderLayout.NORTH);

        getContentPane().setBackground(UI.CREAM);
        form.setOpaque(false);
        gc.insets = new Insets(2, 0, 2, 0);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        tfCari.setColumns(16);
        UI.styleInput(tfCari);
    }

    // ---- diisi oleh View turunan ----
    protected abstract List<Object[]> fetchAll();
    protected abstract List<Object[]> fetchSearch(String keyword);
    protected abstract void onCreate();
    protected abstract void onUpdate();
    protected abstract void onDelete();
    protected abstract void onRowSelected(int row);
    protected abstract void resetForm();

    protected void addField(String label, Component field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row++;
        gc.insets = new Insets(8, 0, 2, 0);
        JLabel l = new JLabel(label);
        l.setFont(UI.font(Font.BOLD, 11));
        l.setForeground(UI.MUTED);
        form.add(l, gc);
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 2, 0);
        if (field instanceof javax.swing.JComponent jc) UI.styleInput(jc);
        if (field instanceof JComboBox<?> || field instanceof javax.swing.text.JTextComponent) {
            ((javax.swing.JComponent) field).setPreferredSize(new Dimension(10, 32));
        }
        form.add(field, gc);
    }

    /** Dipanggil View turunan di akhir constructor, setelah semua field ditambahkan. */
    protected void finish() {
        JButton btnCreate = UI.button("Simpan", UI.GREEN);
        JButton btnUpdate = UI.button("Ubah", UI.BLUE);
        JButton btnDelete = UI.button("Hapus", UI.RED);
        JButton btnClear = UI.button("Bersihkan", UI.GRAY);
        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(btnCreate);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 1;
        gc.insets = new Insets(18, 0, 0, 0);
        form.add(buttons, gc);

        JLabel formTitle = new JLabel("Formulir");
        formTitle.setFont(UI.font(Font.BOLD, 15));
        formTitle.setForeground(UI.FOREST);
        UI.CardPanel formCard = UI.card(new BorderLayout(0, 4));
        formCard.add(formTitle, BorderLayout.NORTH);
        JPanel formTop = new JPanel(new BorderLayout());
        formTop.setOpaque(false);
        formTop.add(form, BorderLayout.NORTH);
        formCard.add(formTop, BorderLayout.CENTER);
        formCard.setPreferredSize(new Dimension(320, 10));

        JButton btnCari = UI.button("Cari", UI.ORANGE);
        btnCari.setPreferredSize(new Dimension(70, 32));
        JLabel lblCari = new JLabel("Cari " + searchHint);
        lblCari.setFont(UI.font(Font.PLAIN, 12));
        lblCari.setForeground(UI.MUTED);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cari.setOpaque(false);
        cari.setBorder(new EmptyBorder(0, 0, 10, 0));
        cari.add(tfCari);
        cari.add(btnCari);
        cari.add(lblCari);

        UI.CardPanel tableCard = UI.card(new BorderLayout());
        tableCard.add(cari, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(UI.LINE));
        sp.getViewport().setBackground(Color.WHITE);
        tableCard.add(sp, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        body.add(formCard, BorderLayout.WEST);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        btnCreate.addActionListener(e -> onCreate());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearAll());
        btnCari.addActionListener(e -> fillTable(fetchSearch(tfCari.getText())));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    selected = true;
                    onRowSelected(r);
                }
            }
        });

        setSize(1120, 690);
        setLocationRelativeTo(null);
        fillTable(fetchAll());
    }

    protected void fillTable(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) model.addRow(r);
    }

    protected String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    protected void clearAll() {
        selected = false;
        tfCari.setText("");
        table.clearSelection();
        resetForm();
        fillTable(fetchAll());
    }

    protected void info(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    protected boolean requireSelection() {
        if (!selected) {
            info("Pilih data pada tabel terlebih dahulu");
        }
        return selected;
    }

    protected boolean confirmDelete(String what) {
        return JOptionPane.showConfirmDialog(this, "Hapus " + what + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Menampilkan pesan sesuai kode hasil controller; jika berhasil, form dan tabel di-refresh. */
    protected void report(int r, String ok, String empty, String invalid, String conflict) {
        switch (r) {
            case 1 -> {
                info(ok);
                clearAll();
            }
            case -1 -> info(empty);
            case -3 -> info(invalid);
            case -2 -> info(conflict);
            default -> info("Operasi gagal, periksa koneksi database");
        }
    }
}
