package week_05;

import java.awt.*;
import java.security.cert.X509Certificate;
import javax.swing.*;

public class frm_SSL extends JFrame {
    private X509Certificate certificate;
    private JTextField txt_cn, txt_o, txt_ou, txt_l, txt_st, txt_c;
    private JButton btn_generate, btn_save;
    private JTextArea txt_info, txt_certificate;
    private JLabel lbl_status;

    public frm_SSL() {
        setTitle("X.509 Certificate");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        JLabel lblTitle = new JLabel("CHỨNG CHỈ X.509 TỰ KÝ (RSA 2048 + SHA256withRSA)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 4;
        p.add(lblTitle, g);
        g.gridwidth = 1;

        txt_cn = new JTextField("lab5.local", 18);
        txt_o = new JTextField("Truong Dai hoc", 18);
        txt_ou = new JTextField("Khoa CNTT", 18);
        txt_l = new JTextField("Ho Chi Minh", 18);
        txt_st = new JTextField("Ho Chi Minh", 18);
        txt_c = new JTextField("VN", 5);

        addPair(p, g, 1, "CN (tên miền):", txt_cn, "O (tổ chức):", txt_o);
        addPair(p, g, 2, "OU (đơn vị):", txt_ou, "L (thành phố):", txt_l);
        addPair(p, g, 3, "ST (tỉnh):", txt_st, "C (quốc gia):", txt_c);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btn_generate = new JButton("Generate Certificate");
        btn_save = new JButton("Save Certificate");
        btnPanel.add(btn_generate);
        btnPanel.add(btn_save);
        g.gridx = 1; g.gridy = 4; g.gridwidth = 3;
        p.add(btnPanel, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 5;
        p.add(new JLabel("Thông tin:"), g);
        txt_info = new JTextArea(6, 50);
        txt_info.setLineWrap(true);
        txt_info.setEditable(false);
        g.gridx = 1; g.gridwidth = 3;
        p.add(new JScrollPane(txt_info), g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 6;
        p.add(new JLabel("PEM:"), g);
        txt_certificate = new JTextArea(8, 50);
        txt_certificate.setLineWrap(false);
        txt_certificate.setEditable(false);
        txt_certificate.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.gridx = 1; g.gridwidth = 3;
        p.add(new JScrollPane(txt_certificate), g);

        lbl_status = new JLabel("Nhập thông tin rồi bấm Generate Certificate.");
        lbl_status.setPreferredSize(new Dimension(540, 36));
        g.gridx = 1; g.gridy = 7; g.gridwidth = 3;
        p.add(lbl_status, g);

        btn_generate.addActionListener(e -> {
            try {
                certificate = SSLUtil.generate(txt_cn.getText(), txt_o.getText(), txt_ou.getText(),
                        txt_l.getText(), txt_st.getText(), txt_c.getText());
                txt_info.setText(SSLUtil.describe(certificate));
                txt_info.setCaretPosition(0);
                txt_certificate.setText(SSLUtil.toPem(certificate));
                txt_certificate.setCaretPosition(0);
                lbl_status.setText("<html>Đã tạo chứng chỉ. " + HistoryDao.tryInsertCertificate(certificate) + "</html>");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Không tạo được chứng chỉ: " + ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btn_save.addActionListener(e -> {
            if (certificate == null) {
                JOptionPane.showMessageDialog(this, "Hãy Generate Certificate trước.");
                return;
            }
            String path = FileTextIO.saveString(this, txt_certificate.getText(), "lab5_certificate.pem.txt");
            if (path != null) {
                lbl_status.setText("<html>Đã lưu chứng chỉ PEM: " + path + "</html>");
            }
        });

        setContentPane(p);
    }

    private void addPair(JPanel p, GridBagConstraints g, int row, String l1, JComponent c1, String l2, JComponent c2) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0; p.add(new JLabel(l1), g);
        g.gridx = 1; g.weightx = 1; p.add(c1, g);
        g.gridx = 2; g.weightx = 0; p.add(new JLabel(l2), g);
        g.gridx = 3; g.weightx = 1; p.add(c2, g);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_SSL().setVisible(true));
    }
}