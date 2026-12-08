package week_05;

import java.awt.*;
import javax.swing.*;

public class frm_MD5 extends JFrame {
    private JTextArea txt_plaintext;
    private JButton btn_md5;
    private JTextField txt_hash;
    private JLabel lbl_status;

    public frm_MD5() {
        setTitle("MD5 Hash");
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

        JLabel lblTitle = new JLabel("HÀM BĂM MD5");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(lblTitle, g);
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 1;
        p.add(new JLabel("Plaintext:"), g);

        txt_plaintext = new JTextArea(3, 45);
        txt_plaintext.setLineWrap(true);
        g.gridx = 1; g.weightx = 1;
        p.add(new JScrollPane(txt_plaintext), g);

        JPanel midPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btn_md5 = new JButton("MD5 Hash");
        midPanel.add(btn_md5);
        midPanel.add(new JLabel("(kết quả: 128 bit = 32 ký tự HEX)"));
        g.gridx = 1; g.gridy = 2;
        p.add(midPanel, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0;
        p.add(new JLabel("MD5:"), g);

        txt_hash = new JTextField(45);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.gridx = 1; g.weightx = 1;
        p.add(txt_hash, g);

        lbl_status = new JLabel("Nhập văn bản rồi bấm MD5 Hash.");
        lbl_status.setPreferredSize(new Dimension(500, 36));
        g.gridx = 1; g.gridy = 4;
        p.add(lbl_status, g);

        btn_md5.addActionListener(e -> {
            String text = txt_plaintext.getText();
            try {
                String hash = MD5Util.md5(text);
                txt_hash.setText(hash);
                lbl_status.setText("<html>Độ dài " + hash.length() + " ký tự HEX. "
                        + HistoryDao.tryInsertDigest("MD5", "TEXT", null, hash) + "</html>");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        setContentPane(p);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_MD5().setVisible(true));
    }
}