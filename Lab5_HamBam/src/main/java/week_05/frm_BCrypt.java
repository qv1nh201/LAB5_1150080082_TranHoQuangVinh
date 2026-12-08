package week_05;

import java.awt.*;
import javax.swing.*;

public class frm_BCrypt extends JFrame {
    private JTextField txt_user;
    private JPasswordField txt_password;
    private JButton btn_hash, btn_verify, btn_register, btn_login;
    private JTextArea txt_hash;
    private JLabel lbl_result, lbl_status;

    public frm_BCrypt() {
        setTitle("BCrypt Password");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        JLabel lblTitle = new JLabel("BĂM MẬT KHẨU BẰNG BCRYPT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 3;
        p.add(lblTitle, g);
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 1;
        p.add(new JLabel("Username:"), g);
        txt_user = new JTextField("sinhvien01", 22);
        g.gridx = 1;
        p.add(txt_user, g);

        g.gridx = 0; g.gridy = 2;
        p.add(new JLabel("Password:"), g);
        txt_password = new JPasswordField(22);
        g.gridx = 1;
        p.add(txt_password, g);
        g.gridx = 2;
        p.add(new JLabel("(ít nhất 8 ký tự)"), g);

        JPanel btnPanel1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btn_hash = new JButton("Hash Password");
        btn_verify = new JButton("Verify Password");
        btnPanel1.add(btn_hash);
        btnPanel1.add(btn_verify);
        g.gridx = 1; g.gridy = 3; g.gridwidth = 2;
        p.add(btnPanel1, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 4;
        p.add(new JLabel("BCrypt hash:"), g);
        txt_hash = new JTextArea(2, 48);
        txt_hash.setLineWrap(true);
        txt_hash.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.gridx = 1; g.gridwidth = 2;
        p.add(new JScrollPane(txt_hash), g);

        JPanel btnPanel2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btn_register = new JButton("Register SQL");
        btn_login = new JButton("Login SQL");
        btnPanel2.add(btn_register);
        btnPanel2.add(btn_login);
        g.gridx = 1; g.gridy = 5; g.gridwidth = 2;
        p.add(btnPanel2, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 6;
        p.add(new JLabel("Kết quả:"), g);
        lbl_result = new JLabel(" ");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.gridx = 1; g.gridwidth = 2;
        p.add(lbl_result, g);

        lbl_status = new JLabel("Nhập mật khẩu rồi bấm Hash Password.");
        lbl_status.setPreferredSize(new Dimension(520, 36));
        g.gridx = 1; g.gridy = 7; g.gridwidth = 2;
        p.add(lbl_status, g);

        btn_hash.addActionListener(e -> {
            String password = new String(txt_password.getPassword());
            try {
                long start = System.currentTimeMillis();
                String hash = BCryptUtil.hash(password);
                txt_hash.setText(hash);
                lbl_result.setText(" ");
                lbl_status.setText("Băm mất " + (System.currentTimeMillis() - start) + " ms. Bấm lại: chuỗi khác (salt mới).");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Mật khẩu không hợp lệ", JOptionPane.ERROR_MESSAGE);
            }
        });

        btn_verify.addActionListener(e -> {
            String password = new String(txt_password.getPassword());
            try {
                boolean ok = BCryptUtil.verify(password, txt_hash.getText().trim());
                lbl_result.setText(ok ? "ĐÚNG mật khẩu" : "SAI mật khẩu");
                lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btn_register.addActionListener(e -> {
            String password = new String(txt_password.getPassword());
            try {
                UserDao.register(txt_user.getText(), password);
                lbl_result.setText(" ");
                lbl_status.setText("Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt).");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
                        "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
            }
        });

        btn_login.addActionListener(e -> {
            String password = new String(txt_password.getPassword());
            try {
                boolean ok = UserDao.login(txt_user.getText(), password);
                lbl_result.setText(ok ? "ĐĂNG NHẬP THÀNH CÔNG" : "SAI USERNAME/MẬT KHẨU");
                lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(),
                        "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
            }
        });

        setContentPane(p);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_BCrypt().setVisible(true));
    }
}