package view;

import config.DBConnection;
import controller.DetailPesananController;
import controller.MenuController;
import controller.PelangganController;
import controller.PembayaranController;
import controller.PesananController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import util.FormatUtil;
import util.Session;

/** Halaman utama setelah login: sidebar navigasi + ringkasan data. */
public class Dashboard extends JFrame {

    private final JLabel lblStatus = new JLabel();
    private JPanel content;

    public Dashboard() {
        setTitle("Reeminder Healthy Bar - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        content = new JPanel(new BorderLayout());
        content.setBackground(UI.CREAM);
        add(content, BorderLayout.CENTER);
        refresh();
        setSize(1060, 660);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    // ---------- sidebar ----------

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UI.FOREST);
        side.setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));
        side.setPreferredSize(new Dimension(236, 10));

        JLabel brand = new JLabel("Reeminder");
        brand.setFont(UI.font(Font.BOLD, 24));
        brand.setForeground(UI.CREAM);
        JLabel brand2 = new JLabel("HEALTHY BAR");
        brand2.setFont(UI.font(Font.BOLD, 11));
        brand2.setForeground(UI.LIME);
        side.add(left(brand));
        side.add(left(brand2));
        side.add(Box.createVerticalStrut(20));
        side.add(userChip());
        side.add(Box.createVerticalStrut(18));

        side.add(left(small("DATA MASTER")));
        side.add(nav("Pelanggan", () -> new PelangganView().setVisible(true)));
        side.add(nav("Staff", () -> new StaffView().setVisible(true)));
        side.add(nav("Menu", () -> new MenuView().setVisible(true)));
        side.add(Box.createVerticalStrut(12));
        side.add(left(small("TRANSAKSI")));
        side.add(nav("Pesanan", () -> new PesananView().setVisible(true)));
        side.add(nav("Detail Pesanan", () -> new DetailPesananView().setVisible(true)));
        side.add(nav("Pembayaran", () -> new PembayaranView().setVisible(true)));
        side.add(Box.createVerticalStrut(12));
        side.add(left(small("ANALISIS")));
        side.add(nav("Laporan Penjualan", () -> new LaporanView().setVisible(true)));

        side.add(Box.createVerticalGlue());
        lblStatus.setFont(UI.font(Font.PLAIN, 11));
        lblStatus.setForeground(new Color(0xCFE3D6));
        side.add(left(lblStatus));
        side.add(Box.createVerticalStrut(10));
        JButton keluar = UI.button("Keluar", UI.TOMATO);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        keluar.setAlignmentX(LEFT_ALIGNMENT);
        keluar.addActionListener(e -> logout());
        side.add(keluar);
        return side;
    }

    private JPanel userChip() {
        String nama = Session.getNamaStaff().isEmpty() ? "-" : Session.getNamaStaff();
        final String inisial = nama.substring(0, 1).toUpperCase();
        JPanel chip = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 28));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(UI.LIME);
                g2.fillOval(10, 10, 36, 36);
                g2.setColor(UI.FOREST);
                g2.setFont(UI.font(Font.BOLD, 17));
                int w = g2.getFontMetrics().stringWidth(inisial);
                g2.drawString(inisial, 28 - w / 2, 34);
                g2.dispose();
            }
        };
        chip.setOpaque(false);
        chip.setBorder(BorderFactory.createEmptyBorder(8, 58, 8, 8));
        JPanel txt = new JPanel(new GridLayout(2, 1));
        txt.setOpaque(false);
        JLabel n = new JLabel(nama);
        n.setFont(UI.font(Font.BOLD, 13));
        n.setForeground(Color.WHITE);
        JLabel u = new JLabel("ID staff: " + Session.getIdStaff());
        u.setFont(UI.font(Font.PLAIN, 11));
        u.setForeground(new Color(0xCFE3D6));
        txt.add(n);
        txt.add(u);
        chip.add(txt, BorderLayout.CENTER);
        chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        chip.setAlignmentX(LEFT_ALIGNMENT);
        return chip;
    }

    private JLabel small(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UI.font(Font.BOLD, 10));
        l.setForeground(new Color(0x8DB59C));
        l.setBorder(BorderFactory.createEmptyBorder(0, 6, 4, 0));
        return l;
    }

    private JComponentWrap left(javax.swing.JComponent c) {
        return new JComponentWrap(c);
    }

    /** Pembungkus agar komponen rata kiri di BoxLayout. */
    private static final class JComponentWrap extends JPanel {
        JComponentWrap(javax.swing.JComponent c) {
            super(new BorderLayout());
            setOpaque(false);
            add(c, BorderLayout.WEST);
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 8));
        }
    }

    private JButton nav(String text, Runnable action) {
        JButton b = new JButton(text) {
            private boolean hover;
            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setHorizontalAlignment(LEFT);
                setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                if (hover) {
                    g2.setColor(new Color(255, 255, 255, 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(UI.LIME);
                    g2.fillRoundRect(0, 6, 4, getHeight() - 12, 4, 4);
                }
                g2.setColor(hover ? Color.WHITE : new Color(0xDCEBE1));
                g2.setFont(UI.font(Font.PLAIN, 14));
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), 18, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(200, 34));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.addActionListener(e -> action.run());
        return b;
    }

    // ---------- konten utama ----------

    private void refresh() {
        content.removeAll();
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 28));

        page.add(greeting(), BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout(0, 18));
        mid.setOpaque(false);
        mid.add(statRow(), BorderLayout.NORTH);
        mid.add(topMenuCard(), BorderLayout.CENTER);
        page.add(mid, BorderLayout.CENTER);

        content.add(page, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
        cekKoneksi();
    }

    private JPanel greeting() {
        int h = LocalTime.now().getHour();
        String sapa = h < 11 ? "Selamat pagi" : h < 15 ? "Selamat siang" : h < 18 ? "Selamat sore" : "Selamat malam";
        String nama = Session.getNamaStaff().isEmpty() ? "" : ", " + Session.getNamaStaff();
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel t = new JLabel(sapa + nama);
        t.setFont(UI.font(Font.BOLD, 28));
        t.setForeground(UI.FOREST);
        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", new Locale("id", "ID")));
        JLabel s = new JLabel(tgl + "  -  ringkasan penjualan Reeminder Healthy Bar");
        s.setForeground(UI.MUTED);
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.SOUTH);

        JButton muat = UI.button("Muat Ulang", UI.LEAF);
        muat.addActionListener(e -> refresh());
        JPanel east = new JPanel(new BorderLayout());
        east.setOpaque(false);
        east.add(muat, BorderLayout.NORTH);
        p.add(east, BorderLayout.EAST);
        return p;
    }

    private JPanel statRow() {
        int nPel = new PelangganController().getAll().size();
        int nMenu = new MenuController().getAll().size();
        int nPes = new PesananController().getAll().size();
        Object[] ring = new PembayaranController().getRingkasan();
        BigDecimal total = ring != null && ring[1] instanceof BigDecimal b ? b : BigDecimal.ZERO;

        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);
        row.add(stat("Pelanggan", String.valueOf(nPel), UI.LEAF));
        row.add(stat("Menu", String.valueOf(nMenu), UI.CARROT));
        row.add(stat("Pesanan", String.valueOf(nPes), UI.BLUE));
        row.add(stat("Pendapatan", FormatUtil.rupiah(total), UI.TOMATO));
        return row;
    }

    private JPanel stat(String label, String value, Color accent) {
        UI.CardPanel c = new UI.CardPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(accent);
                g2.fillRoundRect(0, 16, 5, getHeight() - 32, 5, 5);
                g2.dispose();
            }
        };
        c.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 12));
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(UI.font(Font.BOLD, 11));
        l.setForeground(UI.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(UI.font(Font.BOLD, 24));
        v.setForeground(UI.INK);
        c.add(l, BorderLayout.NORTH);
        c.add(v, BorderLayout.CENTER);
        return c;
    }

    /** Kartu 5 menu terlaris dengan batang horizontal. */
    private JPanel topMenuCard() {
        List<Object[]> data = new DetailPesananController().getMenuTerlaris();
        UI.CardPanel card = UI.card(new BorderLayout(0, 10));
        JLabel title = new JLabel("Menu Terlaris");
        title.setFont(UI.font(Font.BOLD, 16));
        title.setForeground(UI.FOREST);
        card.add(title, BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 0, 8));
        list.setOpaque(false);
        int max = 1;
        for (Object[] r : data) max = Math.max(max, toInt(r[2]));
        int shown = 0;
        for (Object[] r : data) {
            if (shown++ == 5) break;
            final int val = toInt(r[2]);
            final int mx = max;
            final String nama = String.valueOf(r[1]);
            final Color warna = shown == 1 ? UI.TOMATO : shown == 2 ? UI.CARROT : UI.LEAF;
            JPanel bar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0xF4F0E1));
                    g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
                    int w = (int) ((getWidth() - 8) * (val / (double) mx));
                    g2.setColor(warna);
                    g2.fillRoundRect(0, 2, Math.max(w, 24), getHeight() - 4, 12, 12);
                    g2.setFont(UI.font(Font.BOLD, 12));
                    g2.setColor(Color.WHITE);
                    g2.drawString(nama, 12, getHeight() / 2 + 5);
                    g2.setColor(UI.INK);
                    String s = val + " porsi";
                    g2.drawString(s, getWidth() - g2.getFontMetrics().stringWidth(s) - 12, getHeight() / 2 + 5);
                    g2.dispose();
                }
            };
            bar.setOpaque(false);
            list.add(bar);
        }
        if (data.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada data penjualan.");
            kosong.setForeground(UI.MUTED);
            list.add(kosong);
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private int toInt(Object o) {
        return o instanceof Number n ? n.intValue() : 0;
    }

    private void cekKoneksi() {
        if (DBConnection.isConnected()) {
            lblStatus.setText("● Terhubung ke " + DBConnection.DB_NAME);
        } else {
            lblStatus.setText("● Koneksi database GAGAL");
        }
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Session.clear();
        new LoginView().setVisible(true);
        dispose();
    }

    /** Titik masuk aplikasi: selalu diawali halaman login. */
    public static void main(String[] args) {
        UI.useNimbus();
        java.awt.EventQueue.invokeLater(() -> new LoginView().setVisible(true));
    }
}
