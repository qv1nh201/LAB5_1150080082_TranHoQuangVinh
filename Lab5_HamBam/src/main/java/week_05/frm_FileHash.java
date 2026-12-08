package week_05;

import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;

public class frm_FileHash extends JFrame {
    private JTextField txt_path;
    private JButton btn_choose;
    private JButton btn_hash;
    private JButton btn_save;
    private JButton btn_verify;
    private JTextField txt_hash;
    private JLabel lbl_result;
    private JLabel lbl_status;

    public frm_FileHash() {
        setTitle("File Hash - SHA-256");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
        pack();
        setLocationRelativeTo(null);
    }

    private Path selectedFile() {
        if (txt_path.getText().isBlank()) {
            throw new IllegalStateException("Hãy bấm Choose File để chọn tệp.");
        }
        return Path.of(txt_path.getText().trim());
    }

    private void initComponents() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel lblTitle = new JLabel("KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 3;
        p.add(lblTitle, g);
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 1;
        p.add(new JLabel("Tệp:"), g);

        txt_path = new JTextField(38);
        g.gridx = 1; g.weightx = 1;
        p.add(txt_path, g);

        btn_choose = new JButton("Choose File");
        g.gridx = 2; g.weightx = 0;
        p.add(btn_choose, g);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btn_hash = new JButton("File Hash");
        btn_save = new JButton("Save Hash");
        btn_verify = new JButton("Verify Hash");
        btnPanel.add(btn_hash);
        btnPanel.add(btn_save);
        btnPanel.add(btn_verify);
        g.gridx = 1; g.gridy = 2; g.gridwidth = 2;
        p.add(btnPanel, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 3;
        p.add(new JLabel("SHA-256:"), g);

        txt_hash = new JTextField(50);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.gridx = 1; g.gridwidth = 2;
        p.add(txt_hash, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 4;
        p.add(new JLabel("Kết quả:"), g);

        lbl_result = new JLabel(" ");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.gridx = 1; g.gridwidth = 2;
        p.add(lbl_result, g);

        lbl_status = new JLabel("Bấm Choose File để chọn tệp.");
        lbl_status.setPreferredSize(new Dimension(520, 36));
        g.gridx = 1; g.gridy = 5; g.gridwidth = 2;
        p.add(lbl_status, g);

        btn_choose.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                txt_path.setText(chooser.getSelectedFile().getAbsolutePath());
                txt_hash.setText("");
                lbl_result.setText(" ");
            }
        });

        btn_hash.addActionListener(e -> {
            try {
                Path file = selectedFile();
                String hash = FileHashUtil.sha256(file);
                txt_hash.setText(hash);
                lbl_status.setText("<html>Đã băm tệp " + file.getFileName() + ". "
                        + HistoryDao.tryInsertDigest("SHA-256", "FILE", file.getFileName().toString(), hash) + "</html>");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btn_save.addActionListener(e -> {
            try {
                Path side = FileHashUtil.saveHash(selectedFile());
                lbl_status.setText("<html>Đã lưu " + side + "</html>");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btn_verify.addActionListener(e -> {
            try {
                boolean ok = FileHashUtil.verify(selectedFile());
                lbl_result.setText(ok ? "MATCH" : "MISMATCH");
                lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
                lbl_status.setText(ok ? "Tệp KHÔNG bị thay đổi so với lúc Save Hash."
                        : "Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        setContentPane(p);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_FileHash().setVisible(true));
    }
}