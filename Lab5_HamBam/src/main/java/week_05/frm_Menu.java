package week_05;

import java.awt.*;
import javax.swing.*;

public class frm_Menu extends JFrame {
    private JButton btn_md5, btn_sha, btn_file, btn_ssl, btn_bcrypt, btn_sql, btn_history;

    public frm_Menu() {
        setTitle("LAB 5 - Hàm băm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel main = new JPanel(new BorderLayout(10, 12));
        main.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        JLabel lblTitle = new JLabel("LAB 5 - HÀM BĂM, CHỨNG CHỈ SỐ, BCRYPT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(lblTitle);
        header.add(new JLabel("Chọn bài để mở form tương ứng:"));
        main.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3, 12, 12));
        btn_md5 = createBtn("5.1 MD5");
        btn_sha = createBtn("5.2 SHA");
        btn_file = createBtn("5.3 File Hash");
        btn_ssl = createBtn("5.4 Chứng chỉ X.509");
        btn_bcrypt = createBtn("5.5 BCrypt");
        btn_sql = createBtn("Kết nối SQL Server");
        btn_history = createBtn("Xem lịch sử băm");

        grid.add(btn_md5);
        grid.add(btn_sha);
        grid.add(btn_file);
        grid.add(btn_ssl);
        grid.add(btn_bcrypt);
        grid.add(btn_sql);
        grid.add(btn_history);
        grid.add(new JLabel());
        grid.add(new JLabel());
        main.add(grid, BorderLayout.CENTER);

        btn_md5.addActionListener(e -> new frm_MD5().setVisible(true));
        btn_sha.addActionListener(e -> new frm_SHA().setVisible(true));
        btn_file.addActionListener(e -> new frm_FileHash().setVisible(true));
        btn_ssl.addActionListener(e -> new frm_SSL().setVisible(true));
        btn_bcrypt.addActionListener(e -> new frm_BCrypt().setVisible(true));
        btn_sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        btn_history.addActionListener(e -> new frm_LichSu().setVisible(true));

        setContentPane(main);
    }

    private JButton createBtn(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(200, 32));
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}