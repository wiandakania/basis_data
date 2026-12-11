package view;

import config.DBConnection;
import controller.AuthController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Halaman login: tampil pertama kali, membuka Dashboard jika username dan password cocok. */
public class LoginView extends JFrame {

    private final AuthController auth = new AuthController();
    private final JTextField tfUser = new JTextField();
    private final JPasswordField pfPass = new JPasswordField();
    private final JLabel lblPesan = new JLabel(" ");
    private final javax.swing.JButton btnMasuk = UI.button("Masuk", UI.LEAF);

    public LoginView() {
        setTitle("Reeminder Healthy Bar - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        add(buildArt(), BorderLayout.WEST);
        add(buildForm(), BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnMasuk);
        setSize(840, 500);
        setLocationRelativeTo(null);
    }

    /** Panel kiri: ilustrasi lingkaran daun + nama brand. */
    private JPanel buildArt() {
        JPanel art = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(UI.FOREST);
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(0x2E7D4F));
                g2.fillOval(-90, h - 230, 330, 330);
                g2.setColor(new Color(0xB5D334, false));
                g2.setColor(new Color(181, 211, 52, 150));
                g2.fillOval(w - 150, -70, 210, 210);
                g2.setColor(new Color(240, 147, 43, 190));
                g2.fillOval(w - 120, h - 150, 90, 90);
                g2.setColor(new Color(250, 246, 234, 40));
                g2.fillOval(40, 120, 150, 150);

                g2.setColor(UI.CREAM);
                g2.setFont(UI.font(Font.BOLD, 34));
                g2.drawString("Reeminder", 38, 190);
                g2.setColor(UI.LIME);
                g2.setFont(UI.font(Font.BOLD, 16));
                g2.drawString("H E A L T H Y   B A R", 40, 218);
                g2.setColor(new Color(0xCFE3D6));
                g2.setFont(UI.font(Font.PLAIN, 13));
                g2.drawString("Segar, sehat, dan tercatat rapi.", 40, 262);
                g2.drawString("Kelola pelanggan, menu, pesanan", 40, 282);
                g2.drawString("dan pembayaran dalam satu aplikasi.", 40, 300);
                g2.dispose();
            }
        };
        art.setPreferredSize(new Dimension(380, 500));
        return art;
    }

    private JPanel buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UI.CREAM);
        p.setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 44));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        JLabel hi = new JLabel("Selamat datang");
        hi.setFont(UI.font(Font.BOLD, 26));
        hi.setForeground(UI.FOREST);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 2, 0);
        p.add(hi, gc);

        JLabel sub = new JLabel("Masuk dengan nama staff untuk melanjutkan");
        sub.setForeground(UI.MUTED);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 26, 0);
        p.add(sub, gc);

        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 4, 0);
        p.add(label("USERNAME"), gc);
        UI.styleInput(tfUser);
        tfUser.setPreferredSize(new Dimension(10, 38));
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 14, 0);
        p.add(tfUser, gc);

        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 4, 0);
        p.add(label("PASSWORD"), gc);
        UI.styleInput(pfPass);
        pfPass.setBorder(BorderFactory.createCompoundBorder(new UI.RoundBorder(UI.LINE, 5), BorderFactory.createEmptyBorder()));
        pfPass.setPreferredSize(new Dimension(10, 38));
        char defaultEcho = pfPass.getEchoChar();
        gc.gridy = 5;
        gc.insets = new Insets(0, 0, 8, 0);
        p.add(pfPass, gc);

        JCheckBox cbLihat = new JCheckBox("Tampilkan password");
        cbLihat.setOpaque(false);
        cbLihat.setForeground(UI.MUTED);
        cbLihat.addActionListener(e -> pfPass.setEchoChar(cbLihat.isSelected() ? (char) 0 : defaultEcho));
        gc.gridy = 6;
        gc.insets = new Insets(0, 0, 14, 0);
        p.add(cbLihat, gc);

        lblPesan.setForeground(UI.TOMATO);
        lblPesan.setFont(UI.font(Font.BOLD, 12));
        gc.gridy = 7;
        gc.insets = new Insets(0, 0, 8, 0);
        p.add(lblPesan, gc);

        btnMasuk.setPreferredSize(new Dimension(10, 40));
        btnMasuk.setFont(UI.font(Font.BOLD, 14));
        btnMasuk.addActionListener(e -> doLogin());
        gc.gridy = 8;
        gc.insets = new Insets(0, 0, 18, 0);
        p.add(btnMasuk, gc);

        JLabel foot = new JLabel("Username: nama / ID staff   |   Password bersama: reeminder123");
        foot.setFont(UI.font(Font.PLAIN, 11));
        foot.setForeground(UI.MUTED);
        gc.gridy = 9;
        gc.insets = new Insets(0, 0, 0, 0);
        p.add(foot, gc);
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UI.font(Font.BOLD, 11));
        l.setForeground(UI.MUTED);
        return l;
    }

    private void doLogin() {
        String pass = new String(pfPass.getPassword());
        int r = auth.login(tfUser.getText(), pass);
        switch (r) {
            case AuthController.OK -> {
                new Dashboard().setVisible(true);
                dispose();
            }
            case AuthController.KOSONG -> lblPesan.setText("Username dan password wajib diisi");
            case AuthController.SALAH -> {
                lblPesan.setText("Username atau password salah");
                pfPass.setText("");
                pfPass.requestFocusInWindow();
            }
            default -> lblPesan.setText(DBConnection.isConnected()
                    ? "Tabel PENGATURAN belum ada - jalankan sql/pengguna.sql"
                    : "Tidak dapat terhubung ke database MySQL");
        }
    }

    public static void main(String[] args) {
        UI.useNimbus();
        java.awt.EventQueue.invokeLater(() -> new LoginView().setVisible(true));
    }
}
