package view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Helper tampilan: tema "Fresh Green" (hijau hutan + krem + aksen lime) untuk seluruh form. */
final class UI {

    // ---- palet warna ----
    static final Color FOREST = new Color(0x1F4D36);
    static final Color LEAF = new Color(0x2E7D4F);
    static final Color LIME = new Color(0xB5D334);
    static final Color CREAM = new Color(0xFAF6EA);
    static final Color CARD = Color.WHITE;
    static final Color INK = new Color(0x23302A);
    static final Color MUTED = new Color(0x6B776F);
    static final Color LINE = new Color(0xE3DCC6);
    static final Color TOMATO = new Color(0xD9482B);
    static final Color CARROT = new Color(0xF0932B);

    // nama lama dipertahankan agar View lain tidak perlu diubah
    static final Color HEADER = FOREST;
    static final Color GREEN = LEAF;
    static final Color BLUE = new Color(0x2F7F9E);
    static final Color RED = TOMATO;
    static final Color GRAY = new Color(0x7A857E);
    static final Color ORANGE = CARROT;
    static final Color PURPLE = new Color(0x8E5BA8);

    static final String FONT = "Segoe UI";

    private UI() {}

    static Font font(int style, int size) {
        return new Font(FONT, style, size);
    }

    static void useNimbus() {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            // tampilan default
        }
        UIManager.put("control", CREAM);
        UIManager.put("nimbusBase", new Color(0x9CC3A8));
        UIManager.put("nimbusFocus", LIME);
        UIManager.put("nimbusSelectionBackground", LEAF);
        UIManager.put("nimbusLightBackground", Color.WHITE);
        UIManager.put("text", INK);
        UIManager.put("defaultFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("Panel.background", CREAM);
    }

    // ---- komponen kustom ----

    /** Border bulat untuk kolom input. */
    static final class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int pad;

        RoundBorder(Color color, int pad) {
            this.color = color;
            this.pad = pad;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(pad, pad + 4, pad, pad + 4);
        }
    }

    /** Tombol datar dengan sudut bulat dan efek hover. */
    static final class RoundButton extends JButton {
        private Color base;
        private boolean hover;

        RoundButton(String text, Color base) {
            super(text);
            this.base = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(font(Font.BOLD, 12));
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
            Color fill = !isEnabled() ? GRAY
                    : getModel().isPressed() ? base.darker().darker()
                    : hover ? base.darker() : base;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    /** Panel putih bersudut bulat dengan garis tipis (kartu). */
    static class CardPanel extends JPanel {
        CardPanel(java.awt.LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(LINE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static CardPanel card(java.awt.LayoutManager lm) {
        return new CardPanel(lm);
    }

    /** Memberi gaya kolom input (teks/combobox) agar seragam. */
    static void styleInput(javax.swing.JComponent c) {
        c.setFont(font(Font.PLAIN, 13));
        if (c instanceof javax.swing.text.JTextComponent) {
            c.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(LINE, 5), BorderFactory.createEmptyBorder()));
            c.setBackground(Color.WHITE);
        }
    }

    // ---- elemen halaman ----

    /** Header halaman: pita hijau hutan dengan garis aksen lime. */
    static JPanel header(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(LIME);
                g.fillRect(0, getHeight() - 4, getWidth(), 4);
            }
        };
        p.setBackground(FOREST);
        p.setBorder(BorderFactory.createEmptyBorder(14, 22, 16, 22));

        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 20));
        t.setForeground(CREAM);
        p.add(t, BorderLayout.NORTH);

        JLabel s = new JLabel(subtitle);
        s.setFont(font(Font.PLAIN, 12));
        s.setForeground(new Color(0xB9D4C2));
        p.add(s, BorderLayout.SOUTH);
        return p;
    }

    static JButton button(String text, Color bg) {
        JButton b = new RoundButton(text, bg);
        b.setPreferredSize(new Dimension(100, 32));
        return b;
    }

    static JPanel buttonRow(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        for (JButton b : buttons) p.add(b);
        return p;
    }

    static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setFont(font(Font.PLAIN, 13));

        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 32));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setBackground(LEAF);
                l.setForeground(Color.WHITE);
                l.setFont(font(Font.BOLD, 11));
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) {
                    l.setBackground(LIME);
                    l.setForeground(FOREST);
                } else {
                    l.setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF4F0E1));
                    l.setForeground(INK);
                }
                return l;
            }
        });
        return t;
    }

    // ---- helper ComboBox untuk foreign key: item berbentuk "ID - Keterangan" ----

    /** Mengambil ID (teks sebelum " - ") dari item terpilih. */
    static String idOf(JComboBox<String> cb) {
        Object o = cb.getSelectedItem();
        if (o == null) return "";
        String s = o.toString();
        int i = s.indexOf(" - ");
        return (i < 0 ? s : s.substring(0, i)).trim();
    }

    static void select(JComboBox<String> cb, String id) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            String s = cb.getItemAt(i);
            if (s.equals(id) || s.startsWith(id + " - ")) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }

    static void fill(JComboBox<String> cb, List<String> items) {
        cb.removeAllItems();
        for (String s : items) cb.addItem(s);
    }
}
