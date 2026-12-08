package week_05;

import java.awt.*;
import javax.swing.*;

public class frm_SHA extends JFrame {
    private JTextArea txt_plaintext;
    private JButton btn_sha;
    private JTextArea txt_sha1;
    private JTextArea txt_sha256;
    private JTextArea txt_sha512;
    private JLabel lbl_status;

    public frm_SHA() {
        setTitle("SHA Hash");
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

        JLabel lblTitle = new JLabel("HỌ HÀM BĂM SHA (SHA-1, SHA-256, SHA-512)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(lblTitle, g);
        g.gridwidth = 1;

        txt_plaintext = createArea(2, true);
        addRow(p, g, 1, "Plaintext:", new JScrollPane(txt_plaintext));

        btn_sha = new JButton("SHA Hash");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnPanel.add(btn_sha);
        g.gridx = 1; g.gridy = 2;
        p.add(btnPanel, g);

        txt_sha1 = createArea(1, false);
        txt_sha256 = createArea(1, false);
        txt_sha512 = createArea(2, false);

        addRow(p, g, 3, "SHA-1:", new JScrollPane(txt_sha1));
        addRow(p, g, 4, "SHA-256:", new JScrollPane(txt_sha256));
        addRow(p, g, 5, "SHA-512:", new JScrollPane(txt_sha512));

        lbl_status = new JLabel("Nhập văn bản rồi bấm SHA Hash.");
        lbl_status.setPreferredSize(new Dimension(520, 36));
        g.gridx = 1; g.gridy = 6;
        p.add(lbl_status, g);

        btn_sha.addActionListener(e -> {
            String text = txt_plaintext.getText();
            try {
                txt_sha1.setText(SHAUtil.sha1(text));
                txt_sha256.setText(SHAUtil.sha256(text));
                txt_sha512.setText(SHAUtil.sha512(text));
                HistoryDao.tryInsertDigest("SHA-1", "TEXT", null, txt_sha1.getText());
                HistoryDao.tryInsertDigest("SHA-512", "TEXT", null, txt_sha512.getText());
                lbl_status.setText("<html>Độ dài: 40 / 64 / 128 ký tự HEX. "
                        + HistoryDao.tryInsertDigest("SHA-256", "TEXT", null, txt_sha256.getText()) + "</html>");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        setContentPane(p);
    }

    private JTextArea createArea(int rows, boolean editable) {
        JTextArea ta = new JTextArea(rows, 50);
        ta.setLineWrap(true);
        ta.setEditable(editable);
        if (!editable) ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return ta;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(comp, g);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_SHA().setVisible(true));
    }
}