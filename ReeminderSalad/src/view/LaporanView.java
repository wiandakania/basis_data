package view;

import controller.DetailPesananController;
import controller.PembayaranController;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import util.FormatUtil;

/** Query analitis Tahap 5: menu terlaris (LEFT JOIN + GROUP BY) dan ringkasan pembayaran (agregat). */
public class LaporanView extends JFrame {

    private final DetailPesananController detailCtl = new DetailPesananController();
    private final PembayaranController pembayaranCtl = new PembayaranController();
    private final DefaultTableModel model = UI.readOnlyModel("Peringkat", "Kode Menu", "Nama Menu", "Total Terjual");
    private final JTable table = UI.table(model);
    private final JLabel lblJumlah = new JLabel();
    private final JLabel lblTotal = new JLabel();
    private final JLabel lblRata = new JLabel();

    public LaporanView() {
        setTitle("Laporan Penjualan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        add(UI.header("Laporan Penjualan",
                "Menu terlaris (LEFT JOIN + GROUP BY) dan ringkasan pembayaran (COUNT, SUM, AVG)"),
                BorderLayout.NORTH);

        getContentPane().setBackground(UI.CREAM);
        JPanel ringkasan = UI.card(new GridLayout(1, 3, 10, 0));
        for (JLabel l : new JLabel[]{lblJumlah, lblTotal, lblRata}) {
            l.setFont(UI.font(Font.BOLD, 14));
            l.setForeground(UI.FOREST);
            ringkasan.add(l);
        }

        JButton btnMuat = UI.button("Muat Ulang", UI.GREEN);
        btnMuat.setPreferredSize(new java.awt.Dimension(120, 30));
        btnMuat.addActionListener(e -> load());

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(ringkasan, BorderLayout.CENTER);
        top.add(UI.buttonRow(btnMuat), BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        body.add(top, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        setSize(660, 520);
        setLocationRelativeTo(null);
        load();
    }

    private void load() {
        model.setRowCount(0);
        int no = 1;
        for (Object[] r : detailCtl.getMenuTerlaris()) {
            model.addRow(new Object[]{no++, r[0], r[1], r[2]});
        }
        Object[] s = pembayaranCtl.getRingkasan();
        lblJumlah.setText("Transaksi: " + s[0]);
        lblTotal.setText("Pendapatan: " + FormatUtil.rupiah((BigDecimal) s[1]));
        lblRata.setText("Rata-rata: " + FormatUtil.rupiah((BigDecimal) s[2]));
    }
}
