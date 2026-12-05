package code;

import javax.swing.*;
import java.awt.*;

//XU LY MÀN HÌNH ĐĂNG NHẬP HỆ THỐNG
public class LoginFrame extends JFrame {
    private static final Color NEN_CHINH = new Color(17, 20, 22);
    private static final Color NEN_INPUT = new Color(34, 39, 43);
    private static final Color CHU_CHINH = new Color(236, 235, 227);
    private static final Color CHU_PHU = new Color(152, 162, 168);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_DO = new Color(239, 68, 68);

    private final AccountDAO accountDAO = new AccountDAO();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblThongBao = new JLabel(" ");

    public LoginFrame() {
        super("Đăng nhập - Parking Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(NEN_CHINH);
        root.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setPreferredSize(new Dimension(380, 400));
        card.setBorder(BorderFactory.createEmptyBorder(28, 30, 26, 30));
        card.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        //1.Header Logo + Tiêu đề
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel logo = new JLabel("P", SwingConstants.CENTER);
        logo.setFont(AppFonts.display(30f));
        logo.setForeground(new Color(28, 22, 0));
        logo.setBackground(MAU_VANG);
        logo.setOpaque(true);
        logo.setPreferredSize(new Dimension(44, 44));
        logo.setMaximumSize(new Dimension(44, 44));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createLineBorder(new Color(28, 22, 0), 2));

        JLabel tieuDe = new JLabel("PARKING MANAGER");
        tieuDe.setFont(AppFonts.display(26f));
        tieuDe.setForeground(CHU_CHINH);
        tieuDe.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel moTa = new JLabel("Vui lòng đăng nhập để bắt đầu");
        moTa.setFont(AppFonts.body(13f));
        moTa.setForeground(CHU_PHU);
        moTa.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(10));
        header.add(tieuDe);
        header.add(Box.createVerticalStrut(2));
        header.add(moTa);

        // 2. Form nhập tài khoản & mật khẩu
        JPanel form = new JPanel(new GridLayout(2, 1, 0, 14));
        form.setOpaque(false);

        cauHinhInput(txtUsername, "Nhập tên đăng nhập ");
        cauHinhInput(txtPassword, "Nhập mật khẩu");
        txtPassword.putClientProperty("FlatLaf.style", "arc: 12; showRevealButton: true");

        form.add(taoNhomInput("TÊN ĐĂNG NHẬP", txtUsername));
        form.add(taoNhomInput("MẬT KHẨU", txtPassword));

        // 3. Nhãn báo lỗi + Nút đăng nhập
        lblThongBao.setFont(AppFonts.bodyBold(12f));
        lblThongBao.setForeground(MAU_DO);
        lblThongBao.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnDangNhap = new JButton("ĐĂNG NHẬP");
        btnDangNhap.setPreferredSize(new Dimension(0, 46));
        btnDangNhap.setBackground(MAU_VANG);
        btnDangNhap.setForeground(new Color(28, 22, 0));
        btnDangNhap.setFont(AppFonts.bodyBold(15f));
        btnDangNhap.setFocusPainted(false);
        btnDangNhap.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDangNhap.putClientProperty("JButton.buttonType", "roundRect");
        btnDangNhap.addActionListener(e -> xuLyDangNhap());

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.add(lblThongBao, BorderLayout.NORTH);
        footer.add(btnDangNhap, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        root.add(card);
        setContentPane(root);
        getRootPane().setDefaultButton(btnDangNhap); //Bấm enter ở ô nhập tự đăng nhập
        pack();
        setLocationRelativeTo(null);
    }

    private void cauHinhInput(JTextField tf, String placeholder) {
        tf.setPreferredSize(new Dimension(0, 44));
        tf.setBackground(NEN_INPUT);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(AppFonts.body(15f));
        tf.putClientProperty("FlatLaf.style", "arc: 12");
        tf.putClientProperty("JTextField.placeholderText", placeholder);
    }

    private JPanel taoNhomInput(String nhan, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(nhan);
        lbl.setFont(AppFonts.bodyBold(12f));
        lbl.setForeground(CHU_PHU);
        p.add(lbl, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private void xuLyDangNhap() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblThongBao.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }

        try {
            UserAccount taiKhoan = accountDAO.dangNhap(user, pass);
            dispose();
            ParkingFrame.createWindow(taiKhoan);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            lblThongBao.setText(ex.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }
}